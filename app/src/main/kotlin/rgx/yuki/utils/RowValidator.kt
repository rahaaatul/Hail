package rgx.yuki.utils

import rgx.yuki.YukiAppInfo

/**
 * Pure, read-only validation of persisted metadata so a corrupt row can be surfaced instead of
 * silently reinterpreted.
 *
 * Nothing here writes, deletes, or repairs data; callers decide what to do with a result. All
 * functions return a result rather than throwing so a single bad row cannot break loading or a
 * save cycle.
 */
internal object RowValidator {
    /** A single unusable value in a row. */
    data class InvalidField(
        val field: String,
        val reason: String,
    )

    sealed interface Result {
        data object Valid : Result

        data class InvalidValue(
            val field: String,
            val reason: String,
        ) : Result
    }

    data class AppValidationResult(
        val packageName: String,
        val isValid: Boolean,
        val quarantinedFields: List<InvalidField>,
        /** Parsed ids; empty when the row is quarantined. */
        val tagIds: List<Int>,
    )

    private const val VALID_TAG_ID_MIN = 0

    /** True when [frozen] is a valid index into [YukiAppInfo.State]. Pure and side-effect free. */
    internal fun validateStoredState(frozen: Int): Result {
        if (frozen !in YukiAppInfo.State.entries.indices) {
            return Result.InvalidValue(
                field = "frozen",
                reason = "stored value $frozen is not a valid YukiAppInfo.State index (0..${YukiAppInfo.State.entries.lastIndex})",
            )
        }
        return Result.Valid
    }

    /** The state for a valid [frozen] value, or null when the stored ordinal is out of range. */
    internal fun stateOrNull(frozen: Int): YukiAppInfo.State? = if (validateStoredState(frozen) is Result.Valid) YukiAppInfo.State.entries[frozen] else null

    /**
     * Validates a checked-app row. Tag ids are parsed as decimal integers with no dropping:
     * any token that is not a non-negative Int id quarantines the row while the raw
     * [CheckedAppEntity.tagIds] string is left untouched.
     *
     * When [validTagIds] is non-empty it is used as the authoritative set; when empty (tags may
     * be added later, or callers do not have them) only well-formed ids are required.
     */
    internal fun validateCheckedApp(
        entity: CheckedAppEntity,
        validTagIds: Set<Int> = emptySet(),
    ): AppValidationResult {
        val fields = mutableListOf<InvalidField>()
        val ids = mutableListOf<Int>()
        entity.packageName
            .takeIf { it.isBlank() }
            ?.let { fields += InvalidField("packageName", "blank package name") }

        entity.tagIds.split(",").forEachIndexed { index, token ->
            when {
                token.isEmpty() -> {
                    fields += InvalidField("tagIds[$index]", "empty tag id token")
                }

                token.toIntOrNull() == null -> {
                    fields += InvalidField("tagIds[$index]", "'$token' is not an integer tag id")
                }

                token.toInt() < VALID_TAG_ID_MIN -> {
                    fields += InvalidField("tagIds[$index]", "negative tag id ${token.toInt()}")
                }

                validTagIds.isNotEmpty() && token.toInt() !in validTagIds -> {
                    fields += InvalidField("tagIds[$index]", "tag id ${token.toInt()} does not exist in tags")
                }

                else -> {
                    ids += token.toInt()
                }
            }
        }

        return AppValidationResult(
            packageName = entity.packageName,
            isValid = fields.isEmpty(),
            quarantinedFields = fields,
            tagIds = ids,
        )
    }

    /** The parsed ids for a valid row, empty for a quarantined row. Total, never throws. */
    internal fun tagIdsOf(entity: CheckedAppEntity): List<Int> = validateCheckedApp(entity).tagIds
}

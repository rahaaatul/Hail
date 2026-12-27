package rgx.yuki.utils

import android.database.sqlite.SQLiteDatabaseCorruptException
import android.database.sqlite.SQLiteException
import androidx.room3.RoomDatabase
import kotlinx.coroutines.runBlocking
import rgx.yuki.YukiApp
import java.io.File

/**
 * Result of a lightweight integrity check on a Room database file.
 */
internal sealed interface IntegrityResult {
    data object Healthy : IntegrityResult

    data class Corrupt(
        val cause: Throwable? = null,
    ) : IntegrityResult
}

/**
 * Lightweight, side-effect-free check whether a database file is physically corrupt.
 *
 * Only treats [SQLiteDatabaseCorruptException], [SQLiteException] messages mentioning
 * "malformed"/"corrupt", or a non-"ok" [PRAGMA quick_check] result as corruption.
 * Transient errors (disk I/O, busy, locked) are re-thrown so callers can retry.
 */
internal object DatabaseIntegrity {
    fun check(db: RoomDatabase): IntegrityResult =
        runBlocking {
            try {
                val result =
                    db.useConnection(true) { conn ->
                        conn.usePrepared("PRAGMA quick_check") { stmt ->
                            if (stmt.step()) stmt.getText(0) else "error"
                        }
                    }
                if (result != "ok") {
                    IntegrityResult.Corrupt(cause = null)
                } else {
                    IntegrityResult.Healthy
                }
            } catch (e: SQLiteDatabaseCorruptException) {
                IntegrityResult.Corrupt(cause = e)
            } catch (e: SQLiteException) {
                val message = e.message ?: e.toString()
                if (message.contains("malformed", ignoreCase = true) ||
                    message.contains("corrupt", ignoreCase = true)
                ) {
                    IntegrityResult.Corrupt(cause = e)
                } else {
                    throw e
                }
            }
        }

    /**
     * Quarantines the database file and its WAL/SHM siblings by renaming them to a
     * timestamped suffix. Returns the quarantined file path and timestamp, or null if
     * no files existed.
     *
     * Closes [db] before renaming. Checks rename results and falls back to
     * copy-then-delete if rename fails.
     */
    fun quarantine(
        db: RoomDatabase,
        dbName: String,
    ): Pair<String, Long>? {
        try {
            db.close()
        } catch (_: Exception) {
            // Best-effort close; ignore failures during quarantine.
        }

        val dbFile = YukiApp.app.getDatabasePath(dbName)
        val timestamp = System.currentTimeMillis()
        val suffix = ".corrupt-$timestamp"
        var quarantinedPath: String? = null

        listOf(dbFile, File(dbFile.path + "-wal"), File(dbFile.path + "-shm")).forEach { file ->
            if (!file.exists()) return@forEach
            val quarantined = File(file.parentFile, file.name + suffix)
            val renamed = file.renameTo(quarantined)
            if (!renamed) {
                // Fallback: copy then delete
                try {
                    file.copyTo(quarantined, overwrite = true)
                    file.delete()
                } catch (e: java.io.IOException) {
                    android.util.Log.e("DatabaseIntegrity", "Failed to quarantine ${file.path}", e)
                } catch (e: SecurityException) {
                    android.util.Log.e("DatabaseIntegrity", "Failed to quarantine ${file.path}", e)
                }
            }
            if (quarantinedPath == null && file == dbFile) {
                quarantinedPath = quarantined.absolutePath
            }
        }

        return quarantinedPath?.let { it to timestamp }
    }
}

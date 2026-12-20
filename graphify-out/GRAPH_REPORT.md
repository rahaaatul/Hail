# Graph Report - hail  (2026-12-21)

## Corpus Check
- 273 files · ~103,969 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 109 file(s) not represented in the graph (top: .xml 82, (none) 11, .ttf 4)
- WARNING: 109 of 411 files seen (27%) have no supported extractor and are missing from this graph entirely. It may look complete while representing only part of the codebase.

## Summary
- 3321 nodes · 7806 edges · 230 communities (158 shown, 72 thin omitted)
- Extraction: 97% EXTRACTED · 3% INFERRED · 0% AMBIGUOUS · INFERRED: 210 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `9608b66f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- SettingsRoute.kt
- AboutScreen.kt
- ActionEntity
- AppIconCache.kt
- AppRow.kt
- MainActivity.kt
- app
- Backup.kt
- SettingsDataStoreTest.kt
- with
- exceptions
- steps
- YukiAppInfo
- YukiData
- BiometricGateTest
- .search
- HomeHostUi
- app
- package.json
- updates
- FilterBottomSheetContent.kt
- LaunchAction
- BackupRestoreViewModel.kt
- .get
- AppMetadataEntity
- MenuActionItem.kt
- ActionsUiState
- HomeViewModel
- ActionsUiState.kt
- empty-blocks
- with
- AppsRoute.kt
- .setAppFrozen
- Changelog
- HomeAppSheet
- AppMetaCache
- comments
- steps
- BackupSuspendTest.kt
- MainActivity
- dispatchers
- download-release-apks/action.yml
- BackupSuspendTest.kt
- AppIconCacheTest.kt
- AppMetadataDatabase
- YukiDataTest
- env
- AppPickerContent.kt
- SettingsDialogs.kt
- ShellPolicy
- AutoFreezeWorker.kt
- matchesStatusFilter
- HomeSnack.kt
- LaunchAppHook.kt
- style
- SettingsWorkingMode.kt
- YukiSettings
- QSTileService.kt
- ApiActivity
- Shortcuts.kt
- YukiDataStore.kt
- with
- ActionsDismissLogicTest
- padding
- YukiAppManager
- BackupCategory
- FuzzySearchTest
- .e
- performance
- coroutines
- with
- TagEntity
- YukiAppManagerTest
- potential-bugs
- find-release-apks/action.yml
- HomeRoute
- AppsViewModel.kt
- .compare
- Files
- AppMetadataMigrationTest.kt
- BackupRestoreScreenTest
- BackupTest
- YukiAppManager
- AppMetadataDatabase
- StateFlagEntity
- detekt.yml
- AppAction
- DevicePolicy
- BroadcastReceiver
- CheckedAppDao
- complexity
- steps
- naming
- inputs
- Packages
- TooManyFunctions
- assemble
- message
- outputs
- release
- CastNullableToNonNullableType
- HomeSegmentedList
- BackupPreview.kt
- gradle-args
- steps
- env
- DontDowncastCollectionTypes
- EqualsAlwaysReturnsTrueOrFalse
- steps
- release.yml
- build_pull_request.yml
- unit-tests
- steps
- EqualsWithHashCodeExist
- pmSuspendCommand
- CyclomaticComplexMethod
- LongParameterList
- StringLiteralDuplication
- IgnoredReturnValue
- build-apk/action.yml
- steps
- env
- runs
- with
- Code Check Action
- ForbiddenComment
- ComplexInterface
- DoubleNegativeLambda
- FunctionNaming
- AutoFreezeService.kt
- annotations
- feature.md
- AppTheme
- ConstructorParameterNaming
- methods
- FunctionOnlyReturningConstant
- IslandPolicy
- TopLevelPropertyNaming
- VariableNaming
- on
- LicensesScreen.kt
- BracesOnIfStatements
- BracesOnWhenStatements
- NamedArguments
- NestedScopeFunctions
- DataClassContainsFunctions
- ForbiddenImport
- ForbiddenVoid
- ExitOutsideMain
- InvalidPackageDeclaration
- LateinitUsage
- ratchet-base
- run-kover
- run-spotless
- inputs
- distribution
- gradle-build-cache
- gradle-cache
- java-version
- key-alias
- key-password
- keystore-file
- keystore-password
- persist-credentials
- checks
- HasPlatformType
- AvoidReferentialEquality
- IteratorHasNextCallsNextMethod
- CascadingCallWrapping
- ClassNaming
- CognitiveComplexMethod
- LabeledExpression
- LargeClass
- MethodOverloading
- DestructuringDeclarationWithTooManyEntries
- DoubleMutabilityForCollection
- ElseCaseInsteadOfExhaustiveWhen
- AppActionsSheet.kt
- bugfix.md
- EnumNaming
- ExpressionBodySyntax
- ForbiddenClassName
- ForbiddenSuppress
- NullableToStringCall
- ImplicitUnitReturnType
- LambdaParameterNaming
- LoopWithTooManyJumpStatements
- BooleanPropertyNaming
- MissingPackageDeclaration
- PackageNaming
- VariableMaxLength
- NullCheckOnMutableProperty
- UnsafeCallOnNullableType
- UnnecessaryNotNullCheck
- UnnecessaryNotNullOperator
- UnreachableCatchBlock
- WrongEqualsTypeParameter
- .shouldSkip
- LaunchActionTest.kt
- ImplicitDefaultLocale
- InvalidRange
- Test
- MapGetWithNotNullAssertionOperator
- PropertyUsedBeforeDeclaration
- UnconditionalJumpStatementInLoop
- UnreachableCode
- UnusedUnaryOperator
- download-release-apks.sh
- find-release-apks.sh
- upload-release-attestations.sh
- prepare-release.sh
- build-universal-apks.sh
- GitHub Reusable Actions
- hotfix.md
- AGENTS.md
- Commitlint Action
- Task motion fix round 1
- pull_request_template.md
- README.md

## God Nodes (most connected - your core abstractions)
1. `YukiAppInfo` - 76 edges
2. `AppMetaCache` - 53 edges
3. `YukiData` - 48 edges
4. `YukiApp` - 45 edges
5. `potential-bugs` - 37 edges
6. `Packages` - 34 edges
7. `HomeViewModel` - 33 edges
8. `SettingsData` - 32 edges
9. `YukiSettings` - 31 edges
10. `LaunchAction` - 29 edges

## Surprising Connections (you probably didn't know these)
- `Non-obvious` --references--> `AppMetadataDatabase`  [INFERRED]
  AGENTS.md → app/src/main/kotlin/rgx/yuki/utils/AppMetadataDatabase.kt
- `editorContentActions()` --calls--> `EditorContentActions`  [INFERRED]
  app/src/main/kotlin/rgx/yuki/ui/actions/ActionEditorSheet.kt → app/src/main/kotlin/rgx/yuki/ui/actions/ActionEditorContent.kt
- `ActionsRoute()` --calls--> `ActionsCallbacks`  [INFERRED]
  app/src/main/kotlin/rgx/yuki/ui/actions/ActionsRoute.kt → app/src/main/kotlin/rgx/yuki/ui/actions/ActionsCallbacks.kt
- `ActionsViewModel` --calls--> `ActionsUiState`  [INFERRED]
  app/src/main/kotlin/rgx/yuki/ui/actions/ActionsViewModel.kt → app/src/main/kotlin/rgx/yuki/ui/actions/ActionsUiState.kt
- `AppPickerSheet()` --calls--> `PickerActions`  [INFERRED]
  app/src/main/kotlin/rgx/yuki/ui/actions/AppPickerSheet.kt → app/src/main/kotlin/rgx/yuki/ui/actions/AppPickerContent.kt

## Import Cycles
- None detected.

## Communities (230 total, 72 thin omitted)

### Community 0 - "SettingsRoute.kt"
Cohesion: 0.08
Nodes (37): appearanceSettings(), autoFreezeSettings(), cacheSettings(), generalSettings(), horizontalDivider(), iconPackName(), ListEntries, listPreference() (+29 more)

### Community 1 - "AboutScreen.kt"
Cohesion: 0.12
Nodes (12): AboutRoute(), DonateDialog(), WechatDonateDialog(), AboutCommunityCard(), AboutHeader(), AboutLinksCard(), AboutScreen(), AboutVersionCard() (+4 more)

### Community 2 - "ActionEntity"
Cohesion: 0.08
Nodes (6): ActionDaoTest, ActionsRepositoryTest, ActionDao, ActionDependencyEntity, ActionEntity, ActionsRepository

### Community 5 - "AppRow.kt"
Cohesion: 0.08
Nodes (14): AppItem(), AppItemPreview(), AppsGrid(), AppIcon(), AppIconFallback(), AppTexts(), AppTextsAppearance, AppTextsConfig (+6 more)

### Community 8 - "Backup.kt"
Cohesion: 0.11
Nodes (24): RestoreOptions, RestorePlan, applyActions(), applyApps(), applyPlan(), applySettings(), applyTags(), backup() (+16 more)

### Community 9 - "SettingsDataStoreTest.kt"
Cohesion: 0.08
Nodes (7): SettingsDataStore, settingsFile(), SettingsSerializer, toSettingsBackup(), toSettingsData(), valueOrDefault(), SettingsDataStoreTest

### Community 10 - "with"
Cohesion: 0.05
Nodes (44): name, permissions, runs-on, steps, timeout-minutes, concurrency, cancel-in-progress, group (+36 more)

### Community 11 - "exceptions"
Cohesion: 0.05
Nodes (41): active, methodNames, exceptions, active, ExceptionRaisedInUnexpectedLocation, InstanceOfCheckForException, NotImplementedDeclaration, ObjectExtendsThrowable (+33 more)

### Community 12 - "steps"
Cohesion: 0.05
Nodes (40): concurrency, cancel-in-progress, group, env, MESSAGE, message, jobs, pull-request (+32 more)

### Community 13 - "YukiAppInfo"
Cohesion: 0.13
Nodes (9): HomeImportExport, exportToClipboard(), HomeSectionBuilder, HomeUiState, Section, Item, SettingsData, YukiAppInfo (+1 more)

### Community 15 - "BiometricGateTest"
Cohesion: 0.12
Nodes (3): BiometricGate, PromptInfoSpec, BiometricGateTest

### Community 16 - ".search"
Cohesion: 0.10
Nodes (4): NineKeySearch, PinyinSearch, NineKeySearchTest, PinyinSearchTest

### Community 17 - "HomeHostUi"
Cohesion: 0.20
Nodes (12): AppTagDialog(), HomeContentList(), HomeDialogs(), HomeHostActions, HomeHostBody(), HomeHostContent(), HomeHostScreen(), HomeHostSearchActions() (+4 more)

### Community 19 - "package.json"
Cohesion: 0.08
Nodes (29): devDependencies, @commitlint/cli@^21.3.0, @commitlint/config-conventional@^21.2.4, conventional-changelog-conventionalcommits@^9.1.0, conventional-changelog-writer@^9.3.0, husky@^9.1.7, semantic-release@^26.0.1, @semantic-release/changelog@^7.0.0 (+21 more)

### Community 20 - "updates"
Cohesion: 0.06
Nodes (31): include, prefix, prefix-development, patterns, update-types, patterns, update-types, patterns (+23 more)

### Community 21 - "FilterBottomSheetContent.kt"
Cohesion: 0.11
Nodes (10): FilterBottomSheetContent(), SectionDivider(), SectionTitle(), SortItem(), SortSection(), StatusChip(), StatusSection(), toggleFilter() (+2 more)

### Community 22 - "LaunchAction"
Cohesion: 0.16
Nodes (6): ActionExecutorTest, EditorTarget, Edit, New, LaunchAction, ActionExecutorTest

### Community 23 - "BackupRestoreViewModel.kt"
Cohesion: 0.10
Nodes (15): BackupEntry, backupCategoryList(), BackupDialog(), confirmRestoreDialog(), restoreCategoryItem(), restoreCategoryList(), RestoreDialog(), BackupRestoreViewModel (+7 more)

### Community 25 - "AppMetadataEntity"
Cohesion: 0.16
Nodes (3): AppMetadataDaoTest, AppMetadataDao, AppMetadataEntity

### Community 26 - "MenuActionItem.kt"
Cohesion: 0.11
Nodes (8): ActionEditorContent(), ActionEditorHeader(), EditorContentActions, EditorPickerRow(), CountBadge(), MenuActionItem(), segmentedColors(), segmentedPadding()

### Community 27 - "ActionsUiState"
Cohesion: 0.09
Nodes (22): ActionEditorSheet(), editorContentActions(), ActionMenuItems(), ActionMenuSheet(), MenuEntry, ActionsCallbacks, editorDraftValid(), resetEditor() (+14 more)

### Community 28 - "HomeViewModel"
Cohesion: 0.12
Nodes (7): appShortcuts(), overflowShortcuts(), HomeTagChips(), TagChip(), HomeViewModel, Inputs, SheetShortcut

### Community 29 - "ActionsUiState.kt"
Cohesion: 0.19
Nodes (6): ActionRow, PickerTarget, Multi, Single, ResolvedApp, ActionsViewModel

### Community 30 - "empty-blocks"
Cohesion: 0.06
Nodes (34): empty-blocks, active, EmptyCatchBlock, EmptyClassBlock, EmptyDefaultConstructor, EmptyDoWhileBlock, EmptyElseBlock, EmptyFinallyBlock (+26 more)

### Community 31 - "with"
Cohesion: 0.07
Nodes (27): name, runs-on, steps, release-tag, jobs, attest, name, on (+19 more)

### Community 32 - "AppsRoute.kt"
Cohesion: 0.17
Nodes (16): ApkExportState, AppsActionEnv, AppsAppBar(), AppsDialogs(), AppsHostScreen(), AppsModelObserver(), AppsRoute(), exportApkToUri() (+8 more)

### Community 34 - "Changelog"
Cohesion: 0.05
Nodes (42): [1.10.0] - 2026-07-15, [1.10.1] - 2026-08-18, [1.10.2] - 2026-08-18, [1.10.3] - 2026-08-18, [1.10.4] - 2026-08-21, [1.11.0] - 2026-08-26, [1.11.1] - 2026-08-27, [1.11.2] - 2026-08-27 (+34 more)

### Community 35 - "HomeAppSheet"
Cohesion: 0.13
Nodes (14): exportRows(), HomeAppSheet(), HomeAppSheetCallbacks, HomeOverflowCallbacks, exportRows(), HomeOverflowSheet(), importRows(), overflowTargets() (+6 more)

### Community 36 - "AppMetaCache"
Cohesion: 0.06
Nodes (7): commitPickerDraft(), filterPickerApps(), sortPickerApps(), ActionExecutor, AppMetaCache, Entry, AppMetaCacheStateTest

### Community 37 - "comments"
Cohesion: 0.05
Nodes (39): active, licenseTemplateFile, licenseTemplateIsRegex, active, active, comments, AbsentOrWrongFileLicense, active (+31 more)

### Community 38 - "steps"
Cohesion: 0.08
Nodes (25): default, description, required, description, CONFIG_FILE, default, description, required (+17 more)

### Community 39 - "BackupSuspendTest.kt"
Cohesion: 0.14
Nodes (3): BackupOptions, canStartBackup(), BackupSuspendTest

### Community 40 - "MainActivity"
Cohesion: 0.18
Nodes (5): BiometricUnavailableDialog(), MainActivity, OwnerRemoveDialog(), UpdateSystemBarAppearance(), MainViewModel

### Community 42 - "download-release-apks/action.yml"
Cohesion: 0.08
Nodes (23): description, value, description, GH_TOKEN, GITHUB_REPOSITORY, RELEASE_TAG, inputs, release-tag (+15 more)

### Community 43 - "BackupSuspendTest.kt"
Cohesion: 0.24
Nodes (5): canStartRestore(), categoryOf(), entriesOf(), fileNameOf(), BackupPreviewTest

### Community 46 - "YukiDataTest"
Cohesion: 0.11
Nodes (4): toggleSelectAll(), applyTagSelection(), YukiData, YukiDataTest

### Community 47 - "env"
Cohesion: 0.09
Nodes (22): description, required, description, DEBUG_BUNDLE, GH_TOKEN, RELEASE_BUNDLE, RELEASE_TAG, inputs (+14 more)

### Community 48 - "AppPickerContent.kt"
Cohesion: 0.12
Nodes (9): ActionsList(), ActionsScreen(), AppPickerContent(), PickerActions, PickerAppList(), PickerConfirmButton(), PickerSearchField(), PickerSearchState (+1 more)

### Community 49 - "SettingsDialogs.kt"
Cohesion: 0.23
Nodes (13): addPinShortcut(), addTagShortcut(), DeviceOwnerDialog(), onPinShortcutSelected(), PinShortcutDialog(), PinShortcutDialogs(), PinTagDialog(), RebuildCacheDialog() (+5 more)

### Community 51 - "AutoFreezeWorker.kt"
Cohesion: 0.20
Nodes (3): YukiSystem, AutoFreezeDecision, AutoFreezeWorker

### Community 52 - "matchesStatusFilter"
Cohesion: 0.30
Nodes (4): matchesKnownState(), matchesStatusFilter(), StatusFilter, AppStatusFilterTest

### Community 53 - "HomeSnack.kt"
Cohesion: 0.13
Nodes (12): HomeSnack, HomeSnackAction, FilterPin, SelectSettings, UnfreezeDirect, HomeSnackHost(), HomeSnackSpec, showHomeSnack() (+4 more)

### Community 54 - "LaunchAppHook.kt"
Cohesion: 0.14
Nodes (3): createPinShortcut(), LaunchAppHook, YukiApi

### Community 55 - "style"
Cohesion: 0.10
Nodes (20): active, active, active, active, active, active, active, active (+12 more)

### Community 56 - "SettingsWorkingMode.kt"
Cohesion: 0.16
Nodes (11): workingModeChangeHandler(), MutableState, handleDhizukuMode(), DhizukuRequestPermissionListener, handleJailbreakMode(), handleOwnerMode(), handlePrivAppMode(), handleShizukuMode() (+3 more)

### Community 58 - "YukiSettings"
Cohesion: 0.18
Nodes (3): applyFilterToSettings(), persistFilter(), YukiSettings

### Community 59 - "QSTileService.kt"
Cohesion: 0.16
Nodes (3): QSTileService, Target, TargetTest

### Community 62 - "YukiDataStore.kt"
Cohesion: 0.14
Nodes (6): StateFlagEntity, toCheckedAppEntity(), toEntity(), toYukiAppInfo(), YukiDataStore, Snapshot

### Community 63 - "with"
Cohesion: 0.11
Nodes (18): with, cache, config-file, debug-bundle, distribution, fetch-depth, gradle-cache, java-version (+10 more)

### Community 64 - "ActionsDismissLogicTest"
Cohesion: 0.26
Nodes (4): seedDraftForPicker(), shouldClearOnDismiss(), shouldCommitDraftOnDismiss(), ActionsDismissLogicTest

### Community 66 - "YukiAppManager"
Cohesion: 0.15
Nodes (3): AppActions, BatchResult, AppActionsTest

### Community 67 - "BackupCategory"
Cohesion: 0.11
Nodes (8): BackupCategory, ACTIONS, APPS, SETTINGS, TAGS, WHITELIST, checked(), BackupRestoreViewModelTest

### Community 70 - "performance"
Cohesion: 0.12
Nodes (17): active, active, threshold, active, excludes, performance, active, ArrayPrimitive (+9 more)

### Community 71 - "coroutines"
Cohesion: 0.12
Nodes (17): coroutines, active, GlobalCoroutineUsage, InjectDispatcher, RedundantSuspendModifier, SleepInsteadOfDelay, SuspendFunSwallowedCancellation, SuspendFunWithCoroutineScopeReceiver (+9 more)

### Community 72 - "with"
Cohesion: 0.12
Nodes (17): with, config-file, distribution, fetch-depth, gradle-cache, java-version, key-alias, key-password (+9 more)

### Community 75 - "potential-bugs"
Cohesion: 0.12
Nodes (16): active, active, active, active, potential-bugs, active, CastToNullableType, Deprecation (+8 more)

### Community 76 - "find-release-apks/action.yml"
Cohesion: 0.12
Nodes (15): description, value, description, name, outputs, debugApkPath, releaseApkPath, description (+7 more)

### Community 77 - "HomeRoute"
Cohesion: 0.21
Nodes (9): exportApkTo(), homeHostActions(), HomeHostEnv, HomeRoute(), importFromClipboard(), importFrozenApps(), launchApp(), selectedTagId() (+1 more)

### Community 78 - "AppsViewModel.kt"
Cohesion: 0.13
Nodes (3): AppsActions, AppsScreen(), AppsViewModel

### Community 83 - "BackupTest"
Cohesion: 0.31
Nodes (4): isMagnitudeTooWide(), isTooWideInteger(), toExactLongOrNull(), BackupTest

### Community 88 - "detekt.yml"
Cohesion: 0.11
Nodes (18): build, excludeCorrectable, maxIssues, weights, config, checkExhaustiveness, excludes, validation (+10 more)

### Community 89 - "AppAction"
Cohesion: 0.33
Nodes (5): AppAction, DETAILS, FORCE_STOP, REINSTALL, UNINSTALL

### Community 91 - "BroadcastReceiver"
Cohesion: 0.20
Nodes (4): ScreenOffReceiver, UnsuspendedReceiver, BroadcastReceiver, Work

### Community 93 - "complexity"
Cohesion: 0.15
Nodes (13): active, threshold, complexity, active, ComplexCondition, LongMethod, NestedBlockDepth, ReplaceSafeCallChainWithRun (+5 more)

### Community 94 - "steps"
Cohesion: 0.15
Nodes (13): runs, steps, using, id, if, name, run, shell (+5 more)

### Community 95 - "naming"
Cohesion: 0.07
Nodes (30): active, maximumFunctionNameLength, active, minimumFunctionNameLength, active, excludeClassPattern, parameterPattern, active (+22 more)

### Community 96 - "inputs"
Cohesion: 0.17
Nodes (11): description, default, description, required, inputs, gradle-args, run-detekt, name (+3 more)

### Community 98 - "TooManyFunctions"
Cohesion: 0.18
Nodes (11): TooManyFunctions, active, excludes, ignoreDeprecated, ignoreOverridden, ignorePrivate, thresholdInClasses, thresholdInEnums (+3 more)

### Community 99 - "assemble"
Cohesion: 0.18
Nodes (11): name, needs, runs-on, strategy, timeout-minutes, task, variant, assemble (+3 more)

### Community 100 - "message"
Cohesion: 0.18
Nodes (11): message, default, description, required, on, pull_request, push, workflow_dispatch (+3 more)

### Community 101 - "outputs"
Cohesion: 0.20
Nodes (10): description, value, outputs, debugApkPath, releaseApkPath, releaseMappingPath, description, value (+2 more)

### Community 102 - "release"
Cohesion: 0.20
Nodes (10): release, attestations, contents, id-token, packages, environment, if, name (+2 more)

### Community 104 - "HomeSegmentedList"
Cohesion: 0.29
Nodes (3): AppRowCallbacks, HomeListCallbacks, HomeSegmentedList()

### Community 105 - "BackupPreview.kt"
Cohesion: 0.11
Nodes (12): countItems(), countItemsIn(), countSettingsItems(), Manifest, Phase, Done, Failed, Idle (+4 more)

### Community 106 - "gradle-args"
Cohesion: 0.22
Nodes (9): default, description, required, inputs, gradle-args, variants, default, description (+1 more)

### Community 107 - "steps"
Cohesion: 0.33
Nodes (9): steps, steps, id, if, name, run, shell, uses (+1 more)

### Community 108 - "env"
Cohesion: 0.22
Nodes (9): BRANCH, DEBUG_APK, GH_TOKEN, GITHUB_TOKEN, MAPPING_TXT, REF_NAME, RELEASE_APK, RELEASE_TAG (+1 more)

### Community 112 - "steps"
Cohesion: 0.25
Nodes (8): runs, steps, using, if, name, run, shell, uses

### Community 113 - "release.yml"
Cohesion: 0.25
Nodes (6): backmerge.sh script, concurrency, cancel-in-progress, group, jobs, name

### Community 114 - "build_pull_request.yml"
Cohesion: 0.25
Nodes (7): concurrency, cancel-in-progress, group, env, MESSAGE, jobs, name

### Community 115 - "unit-tests"
Cohesion: 0.25
Nodes (8): permissions, permissions, unit-tests, contents, name, permissions, runs-on, timeout-minutes

### Community 116 - "steps"
Cohesion: 0.25
Nodes (8): steps, continue-on-error, id, if, name, run, shell, uses

### Community 119 - "CyclomaticComplexMethod"
Cohesion: 0.29
Nodes (7): CyclomaticComplexMethod, active, ignoreNestingFunctions, ignoreSimpleWhenEntries, ignoreSingleWhenExpression, nestingFunctions, threshold

### Community 120 - "LongParameterList"
Cohesion: 0.29
Nodes (7): LongParameterList, active, constructorThreshold, functionThreshold, ignoreAnnotatedParameter, ignoreDataClasses, ignoreDefaultParameters

### Community 121 - "StringLiteralDuplication"
Cohesion: 0.29
Nodes (7): StringLiteralDuplication, active, excludes, excludeStringsWithLessThan5Characters, ignoreAnnotation, ignoreStringsRegex, threshold

### Community 122 - "IgnoredReturnValue"
Cohesion: 0.29
Nodes (7): active, ignoreFunctionCall, ignoreReturnValueAnnotations, restrictToConfig, returnValueAnnotations, returnValueTypes, IgnoredReturnValue

### Community 124 - "steps"
Cohesion: 0.29
Nodes (7): runs, steps, using, id, name, run, shell

### Community 125 - "env"
Cohesion: 0.29
Nodes (7): GRADLE_ARGS, PR_BASE_REF, RATCHET_FROM, REQUESTED_BASE, RUN_DETEKT, RUN_SPOTLESS, env

### Community 126 - "runs"
Cohesion: 0.29
Nodes (6): description, name, runs, args, image, using

### Community 127 - "with"
Cohesion: 0.29
Nodes (7): with, distribution, fetch-depth, java-version, persist-credentials, remote-build-cache-proxy-enabled, save-local-build-cache

### Community 128 - "Code Check Action"
Cohesion: 0.12
Nodes (15): Build APK Action, Example workflow, Features, How it works, Outputs, Required metadata, Usage, Code Check Action (+7 more)

### Community 129 - "ForbiddenComment"
Cohesion: 0.33
Nodes (6): reason, value, active, allowedPatterns, comments, ForbiddenComment

### Community 130 - "ComplexInterface"
Cohesion: 0.33
Nodes (6): active, ignoreOverloaded, includePrivateDeclarations, includeStaticDeclarations, threshold, ComplexInterface

### Community 131 - "DoubleNegativeLambda"
Cohesion: 0.33
Nodes (6): active, negativeFunctionNameParts, negativeFunctions, reason, value, DoubleNegativeLambda

### Community 132 - "FunctionNaming"
Cohesion: 0.33
Nodes (6): active, excludeClassPattern, excludes, functionPattern, ignoreAnnotated, FunctionNaming

### Community 134 - "annotations"
Cohesion: 0.40
Nodes (5): reason, value, active, annotations, ForbiddenAnnotation

### Community 135 - "feature.md"
Cohesion: 0.13
Nodes (14): API Changes, Architecture, Checklist, Database Changes, Deployment Notes, Description, Edge Cases Considered, Feature Flag (+6 more)

### Community 137 - "ConstructorParameterNaming"
Cohesion: 0.40
Nodes (5): active, excludeClassPattern, parameterPattern, privateParameterPattern, ConstructorParameterNaming

### Community 138 - "methods"
Cohesion: 0.40
Nodes (5): active, methods, reason, value, ForbiddenMethodCall

### Community 139 - "FunctionOnlyReturningConstant"
Cohesion: 0.40
Nodes (5): active, excludedFunctions, ignoreActualFunction, ignoreOverridableFunction, FunctionOnlyReturningConstant

### Community 141 - "TopLevelPropertyNaming"
Cohesion: 0.40
Nodes (5): TopLevelPropertyNaming, active, constantPattern, privatePropertyPattern, propertyPattern

### Community 142 - "VariableNaming"
Cohesion: 0.40
Nodes (5): VariableNaming, active, excludeClassPattern, privateVariablePattern, variablePattern

### Community 143 - "on"
Cohesion: 0.40
Nodes (5): on, push, workflow_dispatch, branches, paths

### Community 144 - "LicensesScreen.kt"
Cohesion: 0.07
Nodes (6): AppBar(), SearchAppBar(), SearchLeadingIcon(), LicenseEntry, LicenseRow(), LicensesScreen()

### Community 145 - "BracesOnIfStatements"
Cohesion: 0.50
Nodes (4): active, multiLine, singleLine, BracesOnIfStatements

### Community 146 - "BracesOnWhenStatements"
Cohesion: 0.50
Nodes (4): active, multiLine, singleLine, BracesOnWhenStatements

### Community 147 - "NamedArguments"
Cohesion: 0.50
Nodes (4): NamedArguments, active, ignoreArgumentsMatchingNames, threshold

### Community 148 - "NestedScopeFunctions"
Cohesion: 0.50
Nodes (4): NestedScopeFunctions, active, functions, threshold

### Community 149 - "DataClassContainsFunctions"
Cohesion: 0.50
Nodes (4): active, allowOperators, conversionFunctionPrefix, DataClassContainsFunctions

### Community 150 - "ForbiddenImport"
Cohesion: 0.50
Nodes (4): active, forbiddenPatterns, imports, ForbiddenImport

### Community 151 - "ForbiddenVoid"
Cohesion: 0.50
Nodes (4): active, ignoreOverridden, ignoreUsageInGenerics, ForbiddenVoid

### Community 153 - "InvalidPackageDeclaration"
Cohesion: 0.50
Nodes (4): active, requireRootInDeclaration, rootPackage, InvalidPackageDeclaration

### Community 154 - "LateinitUsage"
Cohesion: 0.50
Nodes (4): active, excludes, ignoreOnClassesPattern, LateinitUsage

### Community 155 - "ratchet-base"
Cohesion: 0.50
Nodes (4): ratchet-base, default, description, required

### Community 156 - "run-kover"
Cohesion: 0.50
Nodes (4): run-kover, default, description, required

### Community 157 - "run-spotless"
Cohesion: 0.50
Nodes (4): run-spotless, default, description, required

### Community 158 - "inputs"
Cohesion: 0.50
Nodes (3): description, inputs, name

### Community 159 - "distribution"
Cohesion: 0.50
Nodes (4): default, description, required, distribution

### Community 160 - "gradle-build-cache"
Cohesion: 0.50
Nodes (4): default, description, required, gradle-build-cache

### Community 161 - "gradle-cache"
Cohesion: 0.50
Nodes (4): default, description, required, gradle-cache

### Community 162 - "java-version"
Cohesion: 0.50
Nodes (4): java-version, default, description, required

### Community 163 - "key-alias"
Cohesion: 0.50
Nodes (4): key-alias, default, description, required

### Community 164 - "key-password"
Cohesion: 0.50
Nodes (4): key-password, default, description, required

### Community 165 - "keystore-file"
Cohesion: 0.50
Nodes (4): keystore-file, default, description, required

### Community 166 - "keystore-password"
Cohesion: 0.50
Nodes (4): keystore-password, default, description, required

### Community 167 - "persist-credentials"
Cohesion: 0.50
Nodes (4): persist-credentials, default, description, required

### Community 168 - "checks"
Cohesion: 0.50
Nodes (4): name, runs-on, timeout-minutes, checks

### Community 170 - "AvoidReferentialEquality"
Cohesion: 0.67
Nodes (3): active, forbiddenTypePatterns, AvoidReferentialEquality

### Community 172 - "CascadingCallWrapping"
Cohesion: 0.67
Nodes (3): active, includeElvis, CascadingCallWrapping

### Community 173 - "ClassNaming"
Cohesion: 0.67
Nodes (3): active, classPattern, ClassNaming

### Community 174 - "CognitiveComplexMethod"
Cohesion: 0.67
Nodes (3): active, threshold, CognitiveComplexMethod

### Community 175 - "LabeledExpression"
Cohesion: 0.67
Nodes (3): LabeledExpression, active, ignoredLabels

### Community 176 - "LargeClass"
Cohesion: 0.67
Nodes (3): LargeClass, active, threshold

### Community 177 - "MethodOverloading"
Cohesion: 0.67
Nodes (3): MethodOverloading, active, threshold

### Community 178 - "DestructuringDeclarationWithTooManyEntries"
Cohesion: 0.67
Nodes (3): active, maxDestructuringEntries, DestructuringDeclarationWithTooManyEntries

### Community 179 - "DoubleMutabilityForCollection"
Cohesion: 0.67
Nodes (3): active, mutableTypes, DoubleMutabilityForCollection

### Community 180 - "ElseCaseInsteadOfExhaustiveWhen"
Cohesion: 0.67
Nodes (3): active, ignoredSubjectTypes, ElseCaseInsteadOfExhaustiveWhen

### Community 181 - "AppActionsSheet.kt"
Cohesion: 0.27
Nodes (4): AppActionItem, AppActionsHeader(), AppActionsList(), AppActionsSheet()

### Community 182 - "bugfix.md"
Cohesion: 0.15
Nodes (12): Actual, Checklist, Description, Expected, Fix Description, How to Reproduce (Before Fix), How to Verify (After Fix), Impact Assessment (+4 more)

### Community 183 - "EnumNaming"
Cohesion: 0.67
Nodes (3): active, enumEntryPattern, EnumNaming

### Community 184 - "ExpressionBodySyntax"
Cohesion: 0.67
Nodes (3): active, includeLineWrapping, ExpressionBodySyntax

### Community 185 - "ForbiddenClassName"
Cohesion: 0.67
Nodes (3): active, forbiddenName, ForbiddenClassName

### Community 186 - "ForbiddenSuppress"
Cohesion: 0.67
Nodes (3): active, rules, ForbiddenSuppress

### Community 188 - "ImplicitUnitReturnType"
Cohesion: 0.67
Nodes (3): active, allowExplicitReturnType, ImplicitUnitReturnType

### Community 189 - "LambdaParameterNaming"
Cohesion: 0.67
Nodes (3): active, parameterPattern, LambdaParameterNaming

### Community 190 - "LoopWithTooManyJumpStatements"
Cohesion: 0.67
Nodes (3): active, maxJumpCount, LoopWithTooManyJumpStatements

### Community 191 - "BooleanPropertyNaming"
Cohesion: 0.67
Nodes (3): active, allowedPattern, BooleanPropertyNaming

### Community 192 - "MissingPackageDeclaration"
Cohesion: 0.67
Nodes (3): active, excludes, MissingPackageDeclaration

### Community 193 - "PackageNaming"
Cohesion: 0.67
Nodes (3): PackageNaming, active, packagePattern

### Community 194 - "VariableMaxLength"
Cohesion: 0.67
Nodes (3): VariableMaxLength, active, maximumVariableNameLength

### Community 196 - "UnsafeCallOnNullableType"
Cohesion: 0.67
Nodes (3): UnsafeCallOnNullableType, active, excludes

### Community 229 - "GitHub Reusable Actions"
Cohesion: 0.18
Nodes (10): 1. Code Check (`code-check`), 2. Build APK (`build-apk`), 3. Setup Java and Gradle (`setup-java-gradle`), Action Design Principles, Available Actions, Best Practices, Example Workflow Usage, GitHub Reusable Actions (+2 more)

### Community 230 - "hotfix.md"
Cohesion: 0.20
Nodes (9): Checklist, Fix, Hotfix Summary, Incident, Related Issues, Rollback Plan, Root Cause, Severity (+1 more)

### Community 231 - "AGENTS.md"
Cohesion: 0.22
Nodes (7): Commits, graphify, Non-obvious, Patterns, Pull requests, Style, Tooling

### Community 232 - "Commitlint Action"
Cohesion: 0.22
Nodes (8): Commitlint Action, Example commitlint.config.js, Example workflow placement, Features, How it works, Inputs, Required setup, Usage

### Community 233 - "Task motion fix round 1"
Cohesion: 0.22
Nodes (8): Actions list marquee fix, Actions list marquee regression fix, Bottom sheet squashed fix + app icon shape + action rows segmented, Button size reduction, Checks, Imports/opt-ins added, Missing entrance animation fix, Task motion fix round 1

### Community 236 - "pull_request_template.md"
Cohesion: 0.25
Nodes (7): Changes Made, Checklist, Description, How to Test, PR Category, Related Issues, Screenshots

### Community 239 - "README.md"
Cohesion: 0.33
Nodes (5): Credits, Download, Features, License, Preview

## Knowledge Gaps
- **31 isolated node(s):** `Multi`, `Single`, `Empty`, `New`, `DISABLED` (+26 more)
  These have ≤1 connection - possible missing edges or undocumented components. (Counts symbols only; 1084 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **72 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `YukiData` connect `YukiDataTest` to `SettingsRoute.kt`, `AboutScreen.kt`, `AppIconCache.kt`, `AppRow.kt`, `app`, `Backup.kt`, `SettingsDataStoreTest.kt`, `YukiAppInfo`, `YukiData`, `FilterBottomSheetContent.kt`, `ActionsUiState`, `HomeViewModel`, `AppsRoute.kt`, `BackupSuspendTest.kt`, `SettingsDialogs.kt`, `AutoFreezeWorker.kt`, `SettingsWorkingMode.kt`, `YukiSettings`, `QSTileService.kt`, `Shortcuts.kt`, `YukiDataStore.kt`, `YukiAppManager`, `AppsViewModel.kt`, `.compare`, `BackupRoundtripTest.kt`, `DevicePolicy`, `Work.kt`, `AutoFreezeService.kt`, `AppTheme`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **What connects `Multi`, `Single`, `Empty` to the rest of the system?**
  _31 weakly-connected nodes found - possible documentation gaps or missing edges._
- **Should `SettingsRoute.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.08223972003499562 - nodes in this community are weakly interconnected._
- **Why does `YukiAppInfo` connect `YukiAppInfo` to `SettingsRoute.kt`, `AboutScreen.kt`, `AppRow.kt`, `Backup.kt`, `YukiData`, `HomeHostUi`, `.get`, `ActionsUiState`, `HomeViewModel`, `HomeAppSheet`, `AppMetaCache`, `dispatchers`, `YukiDataTest`, `AutoFreezeWorker.kt`, `matchesStatusFilter`, `LaunchAppHook.kt`, `ApiActivity`, `Shortcuts.kt`, `YukiDataStore.kt`, `HomeRoute`, `.compare`, `YukiAppManager`, `BackupRoundtripTest.kt`, `HomeSegmentedList`?**
  _High betweenness centrality (0.046) - this node is a cross-community bridge._
- **Should `AboutScreen.kt` be split into smaller, more focused modules?**
  _Cohesion score 0.11561561561561562 - nodes in this community are weakly interconnected._
- **Why does `YukiApp` connect `YukiData` to `MainActivity.kt`, `app`, `Backup.kt`, `SettingsDataStoreTest.kt`, `.get`, `.setAppFrozen`, `AppMetaCache`, `BackupSuspendTest.kt`, `AppIconCacheTest.kt`, `AppMetadataDatabase`, `YukiDataTest`, `ShellPolicy`, `YukiSettings`, `YukiAppManager`, `BackupCategory`, `FuzzySearchTest`, `YukiAppManagerTest`, `AppsViewModel.kt`, `AppMetadataMigrationTest.kt`, `BackupRestoreScreenTest`, `AppMetadataDatabase`, `BackupRoundtripTest.kt`?**
  _High betweenness centrality (0.038) - this node is a cross-community bridge._
- **Should `ActionEntity` be split into smaller, more focused modules?**
  _Cohesion score 0.07836538461538461 - nodes in this community are weakly interconnected._
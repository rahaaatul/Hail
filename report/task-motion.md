# Task motion fix round 1

Status: DONE

## Imports/opt-ins added
- ActionEditorContent.kt: +import androidx.compose.material3.ExperimentalMaterial3Api
- ActionEditorSheet.kt: +import kotlinx.coroutines.launch
- ActionMenuSheet.kt: +import kotlinx.coroutines.launch
- AppPickerSheet.kt: +import kotlinx.coroutines.launch
- DeleteActionSheet.kt: +import kotlinx.coroutines.launch
- (opt-ins already present where required)

## Checks
- spotlessApply/spotlessCheck --no-daemon: BUILD SUCCESSFUL
- detekt --no-daemon: BUILD SUCCESSFUL
- Verified imports for AnimatedVisibility, animateContentSize, Crossfade (unused), animateItem (context receiver), motionScheme present/valid.
- No suppressions added.

## Actions list marquee fix

Status: DONE

- File: app/src/main/kotlin/com/aistra/hail/ui/actions/ActionsScreen.kt (ActionsList)
- Title Text: maxLines = 1, modifier = Modifier.weight(1f).basicMarquee()
- Subtitle Text: maxLines = 1, modifier = Modifier.weight(1f).basicMarquee()
- Removed: none present (no softWrap=false/TextOverflow.Ellipsis); style/weight/color retained.
- basicMarquee: androidx.compose.foundation.basicMarquee (foundation 1.13.0 via compose BOM 2026.11.01); no width/wrapContentWidth on either Text.
- Checks: spotlessApply --no-daemon BUILD SUCCESSFUL; spotlessCheck --no-daemon BUILD SUCCESSFUL; detekt --no-daemon BUILD SUCCESSFUL; no suppressions.

## Missing entrance animation fix

Status: DONE

- HailBottomSheet.kt: initialValue SheetValue.Hidden; LaunchedEffect(Unit){ state.show() } (local state only); uses passed state.
- ActionEditorSheet.kt: initialValue SheetValue.Hidden; LaunchedEffect(Unit){ sheetState.show() }.
- ActionMenuSheet.kt: initialValue SheetValue.Hidden; LaunchedEffect(Unit){ sheetState.show() }.
- DeleteActionSheet.kt: initialValue SheetValue.Hidden; LaunchedEffect(Unit){ sheetState.show() }.
- AppPickerSheet.kt: initialValue SheetValue.Hidden; LaunchedEffect(Unit){ pickerSheetState.show() }; expand() on search focus retained.
- animateHide unchanged; no content/layout changes; no suppressions.
- Checks: spotlessApply/spotlessCheck/detekt --no-daemon BUILD SUCCESSFUL.

## Button size reduction

- Current size: 40dp (default FilledIconButton), new size: 32dp (space400).
- Files: ActionEditorContent.kt (save+delete), DeleteActionSheet.kt (delete).
- Icon glyph kept 24dp (space300); contentDescription retained.
- Checks: spotlessApply/spotlessCheck/detekt --no-daemon BUILD SUCCESSFUL; no suppressions.

## Actions list marquee regression fix

- Root cause: `Modifier.weight(1f)` applied to Text inside ColumnScope (vertical weight) with unbounded height, collapsing both title/subtitle to zero height; texts rendered empty.
- Fix: wrap each Text in a Row so weight is RowScope (horizontal); outer Column fillMaxWidth; Row fillMaxWidth; Text uses Modifier.weight(1f).basicMarquee(); values info.name and unfreezeNames.joinToString(", ") retained.
- Checks: spotlessApply/spotlessCheck/detekt --no-daemon BUILD SUCCESSFUL; no suppressions.

## Bottom sheet squashed fix + app icon shape + action rows segmented

Status: DONE

- HailBottomSheet.kt: replaced `Box(Modifier.animateContentSize(...))` wrapper with `Column(Modifier.animateContentSize(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()))`, calling `content()` in ColumnScope.
- AppsScreen.kt AppIcon: when `style.shape == null`, `val polygon = rememberAppIconShape(info.packageName)` and clip to `polygon.toShape()`; otherwise keep passed shape. ContentScale.Crop and dimmed colorFilter retained. rememberAppIconShape now returns RoundedPolygon (AppIconShapes) and callers updated (.toShape()).
- AppActionsSheet.kt: action rows converted to SegmentedListItem (one per action, segmentedShapes(index=i,count=actions.size), segmentedColors(containerColor=surfaceContainer), contentPadding=PaddingValues(horizontal=16.dp,vertical=10.dp)); header retained.
- Checks: spotlessApply/spotlessCheck/detekt --no-daemon BUILD SUCCESSFUL; no suppressions.

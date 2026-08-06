# Adaptive Grid for App Library

Make the `AppLibraryPage` UI adaptive to different screen sizes by using an adaptive grid layout. This ensures that the number of columns increases on larger screens (tablets, foldables) instead of having a fixed 2-column layout that leads to awkwardly large cards.

## Proposed Changes

### UI Components

#### [MODIFY] [AppLibraryPage.kt](file:///Users/vvr3ddy/AndroidStudioProjects/WolfLauncher/app/src/main/java/me/vvr3ddy/wolflauncher/ui/launcher/AppLibraryPage.kt)
- Update `LazyVerticalGrid` to use `GridCells.Adaptive(minSize = 180.dp)` instead of `GridCells.Fixed(2)`.
- This will allow the grid to automatically calculate the number of columns based on the available width, maintaining a consistent card size across devices.

## Verification Plan

### Manual Verification
- Deploy the app to a phone emulator and verify it still shows 2 columns in portrait.
- Deploy the app to a tablet or foldable emulator (unfolded) and verify it shows 3 or more columns depending on the width.
- Rotate the device and observe the grid adjusting the column count dynamically.

# High-D for Android (Kotlin)

High-D for Android (Jetpack Compose) in Kotlin: the application of [kotlin/compose](../../kotlin/compose) in an activity. The 2000
largest public companies of the world (Forbes Global 2000, 2021) in a scatter plot (`DefaultScatterPlot` on a
`DefaultScatterPlotModel`) above parallel coordinates (`DefaultParallelCoordinates` on a `DefaultParallelCoordinatesModel`),
built on the same molap `DataFrame` (`DataFrame.readJson`) and the same visual,
`SimpleVisual(SimpleVisualObjects(dataFrame), SimpleColorMapping(ColorMapFactory.instance, dataFrame))`, so that the views
are linked: the row touched, the selection, the ranges of the axes and the colors show in both. The menus set the color
column and the X and Y columns of the scatter plot. `createViews()` in `MainActivity.kt` shows the API calls step by
step; `App()` is the composable around the views (`component.nativeComponent()`). A touch acts as the primary button of
a mouse (probing, selecting, dragging the ends of an axis).

Requirements: a JDK 17 or later and the Android SDK (`sdk.dir` in `local.properties`, or `ANDROID_HOME`), a device or
emulator with Android 12L (API 32) or later. The libraries come from https://maven.macrofocus.com/releases.

Run it on its own, with an emulator running or a device connected:

    ./gradlew installDebug

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

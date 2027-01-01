# High-D for Swing (Kotlin)

High-D for Swing in Kotlin, the counterpart of [java/swing](../../java/swing): the 2000 largest public companies of the world
(Forbes Global 2000, 2021) in a scatter plot (`DefaultScatterPlot` on a `DefaultScatterPlotModel`) above parallel
coordinates (`DefaultParallelCoordinates` on a `DefaultParallelCoordinatesModel`). Both models are built on the same
molap `DataFrame` (`DataFrame.readJson`) and the same visual,
`SimpleVisual(SimpleVisualObjects(dataFrame), SimpleColorMapping(ColorMapFactory.instance, dataFrame))`, so that the
views are linked: the row under the mouse, the selection, the rows filtered out by dragging the ends of an axis and the
colors show in both. A `SubsetDataFrame(dataFrame, visual.filter, visual.selection)` applies the filter of the visual
(without it, the views keep showing the rows filtered out). The combo boxes set the color column
(`visual.colorMapping.colorSelection`) and the X and Y columns of the scatter plot (`model.getX()`/`getY()`).
`createViews()` in `src/main/kotlin/Demo.kt` shows the API calls step by step; `createFrame()` puts the views
(`component.nativeComponent`) in a window.

Requirements: a JDK 17 or later. The libraries come from https://maven.macrofocus.com/releases (the `-swing` artifacts,
e.g. `io.highd:highd-swing`, picked by the `mkui` attribute of `build.gradle.kts`).

Run it on its own:

    ./gradlew run

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

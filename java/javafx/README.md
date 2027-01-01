# High-D for JavaFX (Java)

High-D for JavaFX in Java: the 2000 largest public companies of the world (Forbes Global 2000, 2021) in a scatter plot
(`DefaultScatterPlot` on a `DefaultScatterPlotModel`) above parallel coordinates (a `DefaultParallelCoordinatesView` on
a `DefaultParallelCoordinatesModel`, with a `DefaultParallelCoordinatesController`). Both models are built on the same
molap `DataFrame` (`JsonDataFrame.fromInputStream`) and the same visual,
`new SimpleVisual<>(new SimpleVisualObjects<>(dataFrame), new SimpleColorMapping<>(colorMapFactory, dataFrame))`, so
that the views are linked: the row under the mouse, the selection, the rows filtered out by dragging the ends of an axis
and the colors show in both. A `new SubsetDataFrame<>(dataFrame, visual.getFilter(), visual.getSelection())` applies the
filter of the visual (without it, the views keep showing the rows filtered out). The combo boxes set the color column
(`visual.getColorMapping().getColorSelection()`) and the X and Y columns of the scatter plot (`getX()`/`getY()` of its
model). `start()` in `src/main/java/Demo.java` shows the API calls step by step.

Requirements: a JDK 23 or later (the JavaFX 25 modules are fetched by the `org.openjfx.javafxplugin` plugin). The
libraries come from https://maven.macrofocus.com/releases (the `-javafx` artifacts, e.g. `io.highd:highd-javafx`, picked
by the `mkui` attribute of `build.gradle.kts`).

Run it on its own:

    ./gradlew run

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

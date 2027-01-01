# High-D for React (Kotlin/JS)

High-D in a React application written in Kotlin (Kotlin/JS and the Kotlin wrappers of React): the 2000 largest public
companies of the world (Forbes Global 2000, 2021) in a scatter plot above parallel coordinates, the React components
`ScatterPlot` and `ParallelCoordinates` of High-D, each given a model: a `DefaultScatterPlotModel` and a
`DefaultParallelCoordinatesModel`. Both models are built on the same molap `DataFrame` (`DataFrame.readJson` of the JSON
served next to the page) and the same visual,
`SimpleVisual(SimpleVisualObjects(dataFrame), SimpleColorMapping(ColorMapFactory.instance, dataFrame))`, so that the
views are linked: the row under the mouse, the selection, the rows filtered out by dragging the ends of an axis and the
colors show in both. A `SubsetDataFrame(dataFrame, visual.filter, visual.selection)` applies the filter of the visual
(without it, the views keep showing the rows filtered out). The menus set the color column
(`visual.colorMapping.colorSelection`) and the X and Y columns of the scatter plot (`model.getX()`/`getY()`).
`createModels()` in `src/jsMain/kotlin/Demo.kt` shows the API calls step by step.

Requirements: a JDK 17 or later (Gradle downloads Node.js and the npm packages). The libraries come from
https://maven.macrofocus.com/releases.

Run it on its own (opens the browser):

    ./gradlew jsBrowserDevelopmentRun

or build it into `build/dist/js/productionExecutable` and serve that directory:

    ./gradlew jsBrowserDistribution
    python3 -m http.server -d build/dist/js/productionExecutable 8080

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

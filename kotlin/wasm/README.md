# High-D for Compose for Web (Kotlin/Wasm)

High-D for Compose for Web (Kotlin/Wasm): the same scatter plot and parallel coordinates as [kotlin/compose](../../kotlin/compose),
linked by one `SimpleVisual` (probing, selection, filter and colors), in a browser. The data, the Forbes Global 2000
(2021) as JSON, is fetched next to the page and read with `DataFrame.readJson`; `createViews()` builds the
`DefaultScatterPlotModel` and the `DefaultParallelCoordinatesModel` on it, with a
`SubsetDataFrame(dataFrame, visual.filter, visual.selection)` that applies the filter of the visual (without it, the
views keep showing the rows filtered out). `App()` is the same composable as on the desktop, shown with
`ComposeViewport`. `index.html` and `build.gradle.kts` carry two workarounds for Safari 27.2 (proper tail calls into
WebAssembly): keep them.

Requirements: a JDK 17 or later and a browser with WebAssembly GC (Chrome 119, Firefox 120, Safari 18.2 or later). The
libraries come from https://maven.macrofocus.com/releases.

Run it on its own (opens the browser):

    ./gradlew wasmJsBrowserDevelopmentRun

or build the page into `build/dist/wasmJs/productionExecutable` and serve that directory:

    ./gradlew wasmJsBrowserDistribution
    python3 -m http.server -d build/dist/wasmJs/productionExecutable 8080

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

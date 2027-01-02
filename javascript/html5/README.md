# High-D for JavaScript (HTML page)

The JavaScript library of High-D in a plain HTML page (an ES module, no build step): the 2000 largest public companies
of the world (Forbes Global 2000, 2021) in a scatter plot above parallel coordinates, linked by one visual, under menus
for the color column, the X and Y columns of the scatter plot and the shape of the lines. The API calls are in the script
of `index.html`:

```js
const dataFrame = highd.JsonDataFrame.fromString(json);
const visual = new highd.JsVisual(dataFrame);                  // probing, selection, filter and colors, shared
visual.colorColumn = "Sector";
const scatterPlotModel = new highd.JsScatterPlotModel(visual);
scatterPlotModel.setXColumn("Revenue");
scatterPlotModel.setYColumn("Profits");
new highd.JsScatterPlot("scatterPlot", scatterPlotModel);      // rendered into <div id="scatterPlot">
const parallelCoordinates = new highd.JsParallelCoordinates("parallelCoordinates", new highd.JsParallelCoordinatesModel(visual));
parallelCoordinates.geometry = "Polycurves";
```

The other views of the library are made the same way, each from a model of the same visual, so that they are linked to
the views above:

| View | Model | Rendered into an element |
|------|-------|--------------------------|
| Scatter plot matrix: a scatter plot per pair of numerical columns, their names on the diagonal | `JsScatterPlotMatrixModel(visual)` | `new JsScatterPlotMatrix(elementId, model)` |
| Table lens: a row per row of the data, a bar per value | `JsTableLensModel(visual)` | `new JsTableLens(elementId, model)` |

```js
// <div id="scatterPlotMatrix"></div>, given a size (the view fills it)
const scatterPlotMatrix = new highd.JsScatterPlotMatrix("scatterPlotMatrix", new highd.JsScatterPlotMatrixModel(visual));
// ...
scatterPlotMatrix.unmount();                                   // removes the view from its element
```

The library is the ES module of the npm package `@macrofocus/highd`, which the import map of `index.html` takes from
jsDelivr. It uses React,
Material UI (with its data grid) and Emotion, which the import map takes from esm.sh. The page needs them all, even for
the views that do not use them.

Requirements: a browser, and any static web server (the page fetches the JSON next to it).

Run it on its own: serve this directory and open the page, e.g.

    python3 -m http.server 8080

then http://localhost:8080/index.html

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

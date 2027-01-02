# High-D for React (JavaScript)

The JavaScript library of High-D in a React application built with Vite: the 2000 largest public companies of the
world (Forbes Global 2000, 2021) in a scatter plot above parallel coordinates, linked by one visual, under menus for the
color column and the X and Y columns of the scatter plot. `highd.getScatterPlotComponent()` and
`highd.getParallelCoordinatesComponent()` are the React components of the views, given a model:
`<ScatterPlot model={scatterPlot}/>`. The API calls are in `createModels` of `src/Demo.jsx`:

```js
const dataFrame = highd.JsonDataFrame.fromString(json);
const visual = new highd.JsVisual(dataFrame);                  // probing, selection, filter and colors, shared
visual.colorColumn = 'Sector';
const scatterPlot = new highd.JsScatterPlotModel(visual);
scatterPlot.setXColumn('Revenue');
scatterPlot.setYColumn('Profits');
const parallelCoordinates = new highd.JsParallelCoordinatesModel(visual);
```

The other views of the library are React components too, each given a model of the same visual, so that they are
linked to the views above:

| View | Component | Model |
|------|-----------|-------|
| Scatter plot matrix: a scatter plot per pair of numerical columns, their names on the diagonal | `getScatterPlotMatrixComponent()` | `JsScatterPlotMatrixModel(visual)` |
| Table lens: a row per row of the data, a bar per value | `getTableLensComponent()` | `JsTableLensModel(visual)` |
| Distributions: a histogram per column | `getDistributionsComponent()` | `JsDistributionsModel(visual)` |

```jsx
const ScatterPlotMatrix = highd.getScatterPlotMatrixComponent();
const scatterPlotMatrix = new highd.JsScatterPlotMatrixModel(visual);  // made once, as the models above
// ...
<div className="view">
    <ScatterPlotMatrix model={scatterPlotMatrix}/>
</div>
```

The library is the npm package `@macrofocus/highd`. It uses React, Material UI and its data grid, hence `@mui/material`,
`@mui/x-data-grid` and the `@emotion` packages in `package.json`.

Requirements: Node.js 22.12 or later.

Run it on its own:

    npm install
    npm run dev

`npm run build` writes the application to `dist`.

## The library and its licence

The [developer guide](https://www.high-d.com/documentation/libraries/) explains the API that this example uses.

The code of the example is under the [Apache License 2.0](../../LICENSE). The High-D library itself is a commercial
product: without a licence it works for evaluation, and its views show a mark. See
[the licence of the library](../../README.md#the-licence-of-the-library).

import {useEffect, useState} from 'react';
import * as highd from '@macrofocus/highd';

// The React components of the views, which take a model
const ScatterPlot = highd.getScatterPlotComponent();
const ParallelCoordinates = highd.getParallelCoordinatesComponent();

const colors = ['Sector', 'Continent', 'Market Value', 'Revenue', 'Profits', 'Assets'];

/** Creates the models of a scatter plot and of parallel coordinates of JSON rows, linked by one visual */
function createModels(json) {
    // The licence of the library, from an environment variable of the build (an app key from the App keys section of
    // the account on high-d.com, or the developer key on localhost); without one, the views are marked
    highd.setHighDLicense(import.meta.env.VITE_MACROFOCUS_LICENCE);
    const dataFrame = highd.JsonDataFrame.fromString(json);

    // The visual: the state of the rows that the views share (probing, selection, filter and colors)
    const visual = new highd.JsVisual(dataFrame);

    // Color: the rows colored by their sector
    visual.colorColumn = 'Sector';

    // Scatter plot: the revenue (x) against the profits (y), the size of the markers by the assets
    const scatterPlot = new highd.JsScatterPlotModel(visual);
    scatterPlot.setXColumn('Revenue');
    scatterPlot.setYColumn('Profits');
    scatterPlot.setSizeColumn('Assets');

    // Parallel coordinates: an axis per column, a line per row; dragging the ends of an axis filters the rows
    const parallelCoordinates = new highd.JsParallelCoordinatesModel(visual);

    return {visual, scatterPlot, parallelCoordinates};
}

// The menus are not controlled by the state of React: the views follow their models by themselves, with no need to
// render them again
function Menu({label, options, initial, onChange}) {
    return (
        <label>{label}{' '}
            <select defaultValue={initial} onChange={e => onChange(e.target.value)}>
                {options.map(option => <option key={option}>{option}</option>)}
            </select>
        </label>
    );
}

export default function Demo() {
    const [models, setModels] = useState(null);

    // The data: one row per company of the Forbes Global 2000 (2021), served next to the page
    useEffect(() => {
        fetch('Forbes Global 2000 - 2021.json')
            .then(response => response.text())
            .then(json => setModels(createModels(json)));
    }, []);

    if (models == null) return <p>Loading…</p>;

    // The menus change the visual and the model of the scatter plot, which the views follow
    const {visual, scatterPlot, parallelCoordinates} = models;
    const columns = scatterPlot.numericalColumns;
    return (
        <div className="demo">
            <header>
                <Menu label="Color" options={colors} initial="Sector" onChange={value => visual.colorColumn = value}/>
                <Menu label="X" options={columns} initial="Revenue" onChange={value => scatterPlot.setXColumn(value)}/>
                <Menu label="Y" options={columns} initial="Profits" onChange={value => scatterPlot.setYColumn(value)}/>
            </header>
            <div className="view">
                <ScatterPlot model={scatterPlot}/>
            </div>
            <div className="view">
                <ParallelCoordinates model={parallelCoordinates}/>
            </div>
        </div>
    );
}

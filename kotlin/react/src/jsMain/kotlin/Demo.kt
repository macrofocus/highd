import io.highd.ParallelCoordinates
import io.highd.ScatterPlot
import io.highd.parallelcoordinates.DefaultParallelCoordinatesModel
import io.highd.parallelcoordinates.ParallelCoordinatesModel
import io.highd.scatterplot.DefaultScatterPlotModel
import io.highd.scatterplot.ScatterPlotModel
import com.macrofocus.colormapping.implementation.SimpleColorMapping
import com.macrofocus.visual.SimpleVisual
import com.macrofocus.visual.SimpleVisualObjects
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.launch
import org.mkui.colormap.ColorMapFactory
import org.mkui.visual.Visual
import org.molap.dataframe.DataFrame
import org.molap.json.readJson
import org.molap.subset.SubsetDataFrame
import react.FC
import react.Props
import react.create
import react.dom.client.createRoot
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.header
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.option
import react.dom.html.ReactHTML.select
import react.useEffectOnce
import react.useState
import web.cssom.ClassName
import web.dom.ElementId
import web.dom.document

/** The data of the views: one row per company of the Forbes Global 2000 (2021), served next to the page */
suspend fun loadData(url: String): DataFrame<Int, String, Any?> {
    val json = window.fetch(url).await().text().await()
    return DataFrame.readJson(json)
}

/** The models of the views and the visual they share */
class HighDModels(
    val visual: Visual<Int, String>,
    val scatterPlot: ScatterPlotModel<Int, String>,
    val parallelCoordinates: ParallelCoordinatesModel<Int, String>,
)

/** Creates the models of a scatter plot and of parallel coordinates of a data frame, linked by one visual */
fun createModels(dataFrame: DataFrame<Int, String, Any?>): HighDModels {
    // The visual: the state of the rows that the views share (probing, selection, filter and colors)
    val colorMapFactory = ColorMapFactory.instance
    val visual = SimpleVisual(SimpleVisualObjects(dataFrame), SimpleColorMapping(colorMapFactory, dataFrame))

    // The rows left by the filter: a SubsetDataFrame on the filter of the visual tells the views of the rows that the
    // ranges of the axes filter out (without it, they keep showing them)
    SubsetDataFrame(dataFrame, visual.filter, visual.selection)

    // Color: the rows colored by their sector
    visual.colorMapping.colorSelection?.selected = "Sector"

    // Scatter plot: the revenue (x) against the profits (y), the size of the markers by the assets
    val scatterPlot = DefaultScatterPlotModel(dataFrame, visual)
    val axes = scatterPlot.getAxisGroupModel()
    scatterPlot.getX().selected = axes.getAxisModel("Revenue")
    scatterPlot.getY().selected = axes.getAxisModel("Profits")
    scatterPlot.getSize().selected = axes.getAxisModel("Assets")

    // Parallel coordinates: an axis per column, a line per row; dragging the ends of an axis filters the rows
    val parallelCoordinates = DefaultParallelCoordinatesModel(dataFrame, visual)

    return HighDModels(visual, scatterPlot, parallelCoordinates)
}

private external interface MenuProps : Props {
    var label: String
    var options: List<String>
    var initial: String
    var onChange: (String) -> Unit
}

/** A drop-down menu of options */
private val Menu = FC<MenuProps> { props ->
    label {
        +"${props.label} "
        select {
            defaultValue = props.initial
            onChange = { event -> props.onChange(event.target.value) }
            props.options.forEach { option { +it } }
        }
    }
}

/** The scatter plot and the parallel coordinates under the menus that change them */
private val Demo = FC<Props> {
    val (models, setModels) = useState<HighDModels?>(null)

    useEffectOnce {
        MainScope().launch {
            // The licence of the library (an app key from the App keys section of the account on high-d.com); without
            // one, the views are marked
            // com.macrofocus.licensing.MacrofocusLicensing.register("MFL1.eyJ...")
            setModels(createModels(loadData("Forbes Global 2000 - 2021.json")))
        }
    }

    if (models == null) {
        +"Loading…"
        return@FC
    }
    val scatterPlot = models.scatterPlot
    val axes = scatterPlot.getAxisGroupModel()
    val numericalColumns = axes.axisModels.filter { it.isNumerical }.map { it.column }

    div {
        className = ClassName("demo")
        header {
            // The color of the rows, in both views
            Menu {
                label = "Color"; options = listOf("Sector", "Continent") + numericalColumns; initial = "Sector"
                onChange = { models.visual.colorMapping.colorSelection?.selected = it }
            }
            // The columns of the scatter plot
            Menu {
                label = "X"; options = numericalColumns; initial = "Revenue"
                onChange = { scatterPlot.getX().selected = axes.getAxisModel(it) }
            }
            Menu {
                label = "Y"; options = numericalColumns; initial = "Profits"
                onChange = { scatterPlot.getY().selected = axes.getAxisModel(it) }
            }
        }
        // The views, React components of High-D, each filling the element it is rendered into
        div {
            className = ClassName("view")
            ScatterPlot { model = scatterPlot }
        }
        div {
            className = ClassName("view")
            ParallelCoordinates { model = models.parallelCoordinates }
        }
    }
}

fun main() {
    createRoot(document.getElementById(ElementId("root"))!!).render(Demo.create())
}

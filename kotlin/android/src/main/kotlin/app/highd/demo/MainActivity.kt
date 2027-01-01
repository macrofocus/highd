package app.highd.demo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.highd.parallelcoordinates.DefaultParallelCoordinates
import io.highd.parallelcoordinates.DefaultParallelCoordinatesModel
import io.highd.parallelcoordinates.geometry.Geometry
import io.highd.scatterplot.DefaultScatterPlot
import io.highd.scatterplot.DefaultScatterPlotModel
import com.macrofocus.colormapping.implementation.SimpleColorMapping
import com.macrofocus.visual.SimpleVisual
import com.macrofocus.visual.SimpleVisualObjects
import org.mkui.colormap.ColorMapFactory
import org.mkui.visual.Visual
import org.molap.dataframe.DataFrame
import org.molap.json.readJson
import org.molap.subset.SubsetDataFrame

/**
 * High-D for Android (Jetpack Compose): the application of kotlin/compose in an activity, a scatter plot above
 * parallel coordinates of the Forbes Global 2000, sharing one visual (probing, selection, filters and colors).
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val views = createViews(loadData())
        setContent {
            App(views)
        }
    }
}

/** The data of the views: one row per company, read from a JSON file of the resources */
fun loadData(): DataFrame<Int, String, Any?> {
    val json = MainActivity::class.java.getResource("/Forbes Global 2000 - 2021.json")!!.readText()
    return DataFrame.readJson(json)
}

/** The views of the example and the visual they share */
class HighDViews(
    val visual: Visual<Int, String>,
    val scatterPlot: DefaultScatterPlot<Int, String>,
    val parallelCoordinates: DefaultParallelCoordinates<Int, String>,
)

/** Creates a scatter plot and parallel coordinates of a data frame, linked by one visual */
fun createViews(dataFrame: DataFrame<Int, String, Any?>): HighDViews {
    // The licence of the library (an app key from the App keys section of the account on high-d.com); without one, the
    // views are marked
    // com.macrofocus.licensing.MacrofocusLicensing.register("MFL1.eyJ...")

    // The visual: the state of the rows that the views share (probing, selection, filter and colors)
    val colorMapFactory = ColorMapFactory.instance
    val visual = SimpleVisual(SimpleVisualObjects(dataFrame), SimpleColorMapping(colorMapFactory, dataFrame))

    // The rows left by the filter: a SubsetDataFrame on the filter of the visual tells the views of the rows that the
    // ranges of the axes filter out (without it, they keep showing them)
    SubsetDataFrame(dataFrame, visual.filter, visual.selection)

    // Color: the rows colored by their sector
    visual.colorMapping.colorSelection?.selected = "Sector"

    // Scatter plot: the revenue (x) against the profits (y), the size of the markers by the assets
    val scatterPlotModel = DefaultScatterPlotModel(dataFrame, visual)
    val axes = scatterPlotModel.getAxisGroupModel()
    scatterPlotModel.getX().selected = axes.getAxisModel("Revenue")
    scatterPlotModel.getY().selected = axes.getAxisModel("Profits")
    scatterPlotModel.getSize().selected = axes.getAxisModel("Assets")
    val scatterPlot = DefaultScatterPlot<Int, String>()
    scatterPlot.model = scatterPlotModel

    // Parallel coordinates: an axis per column, a curve per row; dragging the ends of an axis filters the rows
    val parallelCoordinates = DefaultParallelCoordinates<Int, String>()
    parallelCoordinates.model = DefaultParallelCoordinatesModel(dataFrame, visual)
    parallelCoordinates.view!!.getGeometry().value = Geometry.Polycurves

    return HighDViews(visual, scatterPlot, parallelCoordinates)
}

/** The scatter plot and the parallel coordinates next to the menus that change them */
@Composable
fun App(views: HighDViews) {
    val scatterPlotModel = views.scatterPlot.model!!
    val axes = scatterPlotModel.getAxisGroupModel()
    val numericalColumns = axes.axisModels.filter { it.isNumerical }.map { it.column }
    val colorColumns = listOf("Sector", "Continent") + numericalColumns

    MaterialTheme {
        Surface {
            // Clear of the status bar and of the navigation bar, as the activity draws edge to edge
            Row(Modifier.fillMaxSize().safeDrawingPadding()) {
                Column(Modifier.width(220.dp).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // The color of the rows, in both views
                    Choice("Color", colorColumns, "Sector") {
                        views.visual.colorMapping.colorSelection?.selected = it
                    }
                    // The columns of the scatter plot
                    Choice("X", numericalColumns, "Revenue") {
                        scatterPlotModel.getX().selected = axes.getAxisModel(it)
                    }
                    Choice("Y", numericalColumns, "Profits") {
                        scatterPlotModel.getY().selected = axes.getAxisModel(it)
                    }
                }
                // The views, as composables
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        views.scatterPlot.component.nativeComponent()
                    }
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        views.parallelCoordinates.component.nativeComponent()
                    }
                }
            }
        }
    }
}

/** A drop-down menu of options */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun Choice(label: String, options: List<String>, initial: String, onSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(initial) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        selected = option
                        expanded = false
                        onSelected(option)
                    },
                )
            }
        }
    }
}

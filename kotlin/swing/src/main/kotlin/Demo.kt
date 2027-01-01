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
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.BorderFactory
import javax.swing.BoxLayout
import javax.swing.JComboBox
import javax.swing.JFrame
import javax.swing.JPanel
import javax.swing.JSplitPane
import javax.swing.SwingUtilities
import javax.swing.WindowConstants

/**
 * High-D for Swing in Kotlin: the 2000 largest public companies of the world (Forbes Global 2000, 2021) in a scatter
 * plot and in parallel coordinates. Both views share one visual, so that the rows probed (mouse over), selected,
 * filtered (the ranges of the axes) or colored in one view are so in the other.
 */
fun main() {
    val dataFrame = loadData()
    SwingUtilities.invokeLater {
        createFrame(createViews(dataFrame)).isVisible = true
    }
}

/** The data of the views: one row per company, read from a JSON file of the resources */
fun loadData(): DataFrame<Int, String, Any?> {
    val json = DataFrame::class.java.getResource("/Forbes Global 2000 - 2021.json")!!.readText()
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

/** The scatter plot and the parallel coordinates next to the combo boxes that change them */
fun createFrame(views: HighDViews): JFrame {
    val scatterPlotModel = views.scatterPlot.model!!
    val axes = scatterPlotModel.getAxisGroupModel()
    val numericalColumns = axes.axisModels.filter { it.isNumerical }.map { it.column }
    val colorColumns = listOf("Sector", "Continent") + numericalColumns

    val settings = JPanel().apply {
        layout = BoxLayout(this, BoxLayout.Y_AXIS)
        // The color of the rows, in both views
        add(choice("Color", colorColumns, "Sector") { views.visual.colorMapping.colorSelection?.selected = it })
        // The columns of the scatter plot
        add(choice("X", numericalColumns, "Revenue") { scatterPlotModel.getX().selected = axes.getAxisModel(it) })
        add(choice("Y", numericalColumns, "Profits") { scatterPlotModel.getY().selected = axes.getAxisModel(it) })
    }
    val west = JPanel(BorderLayout()).apply {
        preferredSize = Dimension(200, 0)
        add(settings, BorderLayout.NORTH)
    }

    // The views, as Swing components
    val split = JSplitPane(
        JSplitPane.VERTICAL_SPLIT,
        views.scatterPlot.component.nativeComponent,
        views.parallelCoordinates.component.nativeComponent,
    ).apply { resizeWeight = 0.5 }

    return JFrame("High-D for Swing").apply {
        contentPane.add(west, BorderLayout.WEST)
        contentPane.add(split, BorderLayout.CENTER)
        setSize(1200, 800)
        defaultCloseOperation = WindowConstants.EXIT_ON_CLOSE
        setLocationRelativeTo(null)
        SwingUtilities.invokeLater { split.setDividerLocation(0.5) }
    }
}

/**
 * A combo box of options under a title. The title is on a panel around the combo box: the macOS look and feel ignores
 * a border set on the combo box itself.
 */
private fun choice(title: String, options: List<String>, initial: String, onSelected: (String) -> Unit): JPanel {
    val comboBox = JComboBox(options.toTypedArray())
    comboBox.selectedItem = initial
    comboBox.addActionListener { onSelected(comboBox.selectedItem as String) }
    return JPanel(BorderLayout()).apply {
        border = BorderFactory.createTitledBorder(title)
        add(comboBox, BorderLayout.CENTER)
        maximumSize = Dimension(Int.MAX_VALUE, preferredSize.height)
    }
}

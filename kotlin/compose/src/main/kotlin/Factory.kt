import io.highd.HighDFactory
import org.mkui.component.CPComponentProvider
import org.mkui.visual.Visual
import org.molap.dataframe.DataFrame

/**
 * The views that only [HighDFactory] makes (the heat map, the matrices, the multidimensional scaling, the clustering,
 * the self-organizing map, the regressions, the control chart), and the others made by it on the same axes.
 */
fun createFactoryViews(dataFrame: DataFrame<Int, String, Any?>): List<CPComponentProvider> {
    // The factory of the views of a data frame: they share its visual (probing, selection, filter and colors) and
    // its axes (their order, groups, ranges and scales). The axes shown and the coloring are chosen by what the columns
    // stand for, as the application chooses them
    val factory = HighDFactory.create(dataFrame)

    // The views made only by the factory
    val heatMap = factory.createHeatMap()
    val scatterPlotMatrix = factory.createScatterPlotMatrix()
    val parallelCoordinatesMatrix = factory.createParallelCoordinatesMatrix()
    val clustering = factory.createClustering()
    val mds = factory.createMDS()
    mds.start() // computes the projection in the background

    // The views also made alone, here on the axes of the others: an axis moved or filtered in one is so in all
    val parallelCoordinates = factory.createParallelCoordinates()
    val scatterPlot = factory.createScatterPlot()

    return listOf(parallelCoordinates, scatterPlot, heatMap, scatterPlotMatrix, parallelCoordinatesMatrix, clustering, mds)
}

/** The views of a factory on a visual made before, colored by the caller, so that they follow it as well. */
fun createFactory(dataFrame: DataFrame<Int, String, Any?>, visual: Visual<Int, String>): HighDFactory<Int, String, Any?> =
    // defaults = false: the coloring of the visual is left as the caller chose it
    HighDFactory.create(dataFrame, visual = visual, defaults = false)

/**
 * The settings of the views of [factory] (the display settings, the axes and the coloring) kept as XML, and applied to
 * another factory of the same columns, as the settings files of the application.
 */
fun copySettings(factory: HighDFactory<Int, String, Any?>, other: HighDFactory<Int, String, Any?>) {
    // The places of the axes moved in the parallel coordinates too, when given their model
    val xml = factory.saveSettings()
    // What could not be applied, such as a column the other data frame does not have; the rest is applied
    val problems = other.loadSettings(xml)
    problems.forEach { println(it) }
}

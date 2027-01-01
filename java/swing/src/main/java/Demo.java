import io.highd.parallelcoordinates.DefaultParallelCoordinates;
import io.highd.parallelcoordinates.DefaultParallelCoordinatesModel;
import io.highd.parallelcoordinates.geometry.Geometry;
import io.highd.scatterplot.DefaultScatterPlot;
import io.highd.scatterplot.DefaultScatterPlotModel;
import com.macrofocus.colormapping.implementation.SimpleColorMapping;
import org.mkui.filter.axis.AxisModel;
import org.mkui.filter.axis.group.AxisGroupModel;
import com.macrofocus.visual.SimpleVisual;
import com.macrofocus.visual.SimpleVisualObjects;
import org.mkui.colormap.ColorMapFactory;
import org.molap.dataframe.DataFrame;
import org.molap.dataframe.JsonDataFrame;
import org.molap.subset.SubsetDataFrame;

import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * High-D for Swing: the 2000 largest public companies of the world (Forbes Global 2000, 2021) in a scatter plot and in
 * parallel coordinates. Both views share one visual, so that the rows probed (mouse over), selected, filtered (the
 * ranges of the axes) or colored in one view are so in the other.
 */
public class Demo {
    public static void main(String[] args) throws IOException {
        // The licence of the library (an app key from the App keys section of the account on high-d.com); without one,
        // the views are marked
        // com.macrofocus.licensing.MacrofocusLicensing.INSTANCE.register("MFL1.eyJ...");
        DataFrame<Integer, String, Object> dataFrame = loadData();
        SwingUtilities.invokeLater(() -> createFrame(dataFrame).setVisible(true));
    }

    /** The data of the views: one row per company, read from a JSON file of the resources */
    static DataFrame<Integer, String, Object> loadData() throws IOException {
        try (InputStream inputStream = Demo.class.getResourceAsStream("/Forbes Global 2000 - 2021.json")) {
            return JsonDataFrame.fromInputStream(inputStream);
        }
    }

    /** Creates a scatter plot and parallel coordinates of a data frame, linked by one visual, next to their settings */
    static JFrame createFrame(DataFrame<Integer, String, Object> dataFrame) {
        // The visual: the state of the rows that the views share (probing, selection, filter and colors)
        ColorMapFactory colorMapFactory = ColorMapFactory.Companion.getInstance();
        SimpleVisual<Integer, String> visual = new SimpleVisual<>(new SimpleVisualObjects<>(dataFrame), new SimpleColorMapping<>(colorMapFactory, dataFrame));

        // The rows left by the filter: a SubsetDataFrame on the filter of the visual tells the views of the rows that
        // the ranges of the axes filter out (without it, they keep showing them)
        new SubsetDataFrame<>(dataFrame, visual.getFilter(), visual.getSelection());

        // Color: the rows colored by their sector
        visual.getColorMapping().getColorSelection().setSelected("Sector");

        // Scatter plot: the revenue (x) against the profits (y), the size of the markers by the assets
        DefaultScatterPlotModel<Integer, String> scatterPlotModel = new DefaultScatterPlotModel<>(colorMapFactory, dataFrame, visual);
        AxisGroupModel<Integer, String> axes = scatterPlotModel.getAxisGroupModel();
        scatterPlotModel.getX().setSelected(axes.getAxisModel("Revenue"));
        scatterPlotModel.getY().setSelected(axes.getAxisModel("Profits"));
        scatterPlotModel.getSize().setSelected(axes.getAxisModel("Assets"));
        DefaultScatterPlot<Integer, String> scatterPlot = new DefaultScatterPlot<>();
        scatterPlot.setModel(scatterPlotModel);

        // Parallel coordinates: an axis per column, a curve per row; dragging the ends of an axis filters the rows
        DefaultParallelCoordinates<Integer, String> parallelCoordinates = new DefaultParallelCoordinates<>();
        parallelCoordinates.setModel(new DefaultParallelCoordinatesModel<>(dataFrame, visual));
        parallelCoordinates.getView().getGeometry().setValue(Geometry.Polycurves);

        // The settings: the color of the rows in both views, the columns of the scatter plot
        List<String> numericalColumns = new ArrayList<>();
        for (AxisModel<Integer, String> axis : axes.getAxisModels()) {
            if (axis.isNumerical()) {
                numericalColumns.add(axis.getColumn());
            }
        }
        List<String> colorColumns = new ArrayList<>(List.of("Sector", "Continent"));
        colorColumns.addAll(numericalColumns);

        JPanel settings = new JPanel();
        settings.setLayout(new BoxLayout(settings, BoxLayout.Y_AXIS));
        settings.add(choice("Color", colorColumns, "Sector", column -> visual.getColorMapping().getColorSelection().setSelected(column)));
        settings.add(choice("X", numericalColumns, "Revenue", column -> scatterPlotModel.getX().setSelected(axes.getAxisModel(column))));
        settings.add(choice("Y", numericalColumns, "Profits", column -> scatterPlotModel.getY().setSelected(axes.getAxisModel(column))));
        JPanel west = new JPanel(new BorderLayout());
        west.setPreferredSize(new Dimension(200, 0));
        west.add(settings, BorderLayout.NORTH);

        // The views, as Swing components
        JSplitPane views = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
                scatterPlot.getComponent().getNativeComponent(),
                parallelCoordinates.getComponent().getNativeComponent());
        views.setResizeWeight(0.5);

        JFrame frame = new JFrame("High-D for Swing");
        frame.getContentPane().add(west, BorderLayout.WEST);
        frame.getContentPane().add(views, BorderLayout.CENTER);
        frame.setSize(1200, 800);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        SwingUtilities.invokeLater(() -> views.setDividerLocation(0.5));
        return frame;
    }

    /**
     * A combo box of options under a title. The title is on a panel around the combo box: the macOS look and feel
     * ignores a border set on the combo box itself.
     */
    static JPanel choice(String title, List<String> options, String initial, Consumer<String> onSelected) {
        JComboBox<String> comboBox = new JComboBox<>(options.toArray(new String[0]));
        comboBox.setSelectedItem(initial);
        comboBox.addActionListener(e -> onSelected.accept((String) comboBox.getSelectedItem()));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(comboBox, BorderLayout.CENTER);
        panel.setMaximumSize(new Dimension(Integer.MAX_VALUE, panel.getPreferredSize().height));
        return panel;
    }
}

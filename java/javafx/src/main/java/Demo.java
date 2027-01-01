import io.highd.parallelcoordinates.DefaultParallelCoordinatesController;
import io.highd.parallelcoordinates.DefaultParallelCoordinatesModel;
import io.highd.parallelcoordinates.DefaultParallelCoordinatesView;
import io.highd.parallelcoordinates.geometry.Geometry;
import io.highd.scatterplot.DefaultScatterPlot;
import io.highd.scatterplot.DefaultScatterPlotModel;
import com.macrofocus.colormapping.implementation.SimpleColorMapping;
import org.mkui.filter.axis.AxisModel;
import org.mkui.filter.axis.group.AxisGroupModel;
import com.macrofocus.visual.SimpleVisual;
import com.macrofocus.visual.SimpleVisualObjects;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.mkui.colormap.ColorMapFactory;
import org.molap.dataframe.DataFrame;
import org.molap.dataframe.JsonDataFrame;
import org.molap.subset.SubsetDataFrame;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * High-D for JavaFX: the 2000 largest public companies of the world (Forbes Global 2000, 2021) in a scatter plot and in
 * parallel coordinates. Both views share one visual, so that the rows probed (mouse over), selected, filtered (the
 * ranges of the axes) or colored in one view are so in the other.
 */
public class Demo extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // The licence of the library (an app key from the App keys section of the account on high-d.com); without one,
        // the views are marked
        // com.macrofocus.licensing.MacrofocusLicensing.INSTANCE.register("MFL1.eyJ...");
        DataFrame<Integer, String, Object> dataFrame = loadData();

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

        // Parallel coordinates: an axis per column, a curve per row; dragging the ends of an axis filters the rows. The
        // view and its controller (the mouse) are created one by one: JavaFX cannot yet move the mouse listeners of a
        // view to another controller, which DefaultParallelCoordinates does.
        DefaultParallelCoordinatesView<Integer, String> parallelCoordinates = new DefaultParallelCoordinatesView<>();
        parallelCoordinates.setModel(new DefaultParallelCoordinatesModel<>(dataFrame, visual));
        parallelCoordinates.getGeometry().setValue(Geometry.Polycurves);
        new DefaultParallelCoordinatesController<>(parallelCoordinates);

        // The settings: the color of the rows in both views, the columns of the scatter plot
        List<String> numericalColumns = new ArrayList<>();
        for (AxisModel<Integer, String> axis : axes.getAxisModels()) {
            if (axis.isNumerical()) {
                numericalColumns.add(axis.getColumn());
            }
        }
        List<String> colorColumns = new ArrayList<>(List.of("Sector", "Continent"));
        colorColumns.addAll(numericalColumns);

        VBox settings = new VBox(4,
                choice("Color:", colorColumns, "Sector", column -> visual.getColorMapping().getColorSelection().setSelected(column)),
                choice("X:", numericalColumns, "Revenue", column -> scatterPlotModel.getX().setSelected(axes.getAxisModel(column))),
                choice("Y:", numericalColumns, "Profits", column -> scatterPlotModel.getY().setSelected(axes.getAxisModel(column))));
        settings.setPadding(new Insets(8));
        settings.setPrefWidth(200);

        // The views, as JavaFX nodes
        SplitPane views = new SplitPane(
                (Node) scatterPlot.getComponent().getNativeComponent(),
                (Node) parallelCoordinates.getComponent().getNativeComponent());
        views.setOrientation(Orientation.VERTICAL);

        BorderPane root = new BorderPane();
        root.setLeft(settings);
        root.setCenter(views);
        stage.setTitle("High-D for JavaFX");
        stage.setScene(new Scene(root, 1200, 800));
        stage.show();
    }

    /** The data of the views: one row per company, read from a JSON file of the resources */
    static DataFrame<Integer, String, Object> loadData() throws IOException {
        try (InputStream inputStream = Demo.class.getResourceAsStream("/Forbes Global 2000 - 2021.json")) {
            return JsonDataFrame.fromInputStream(inputStream);
        }
    }

    /** A combo box of options under a label */
    static Node choice(String label, List<String> options, String initial, Consumer<String> onSelected) {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll(options);
        comboBox.setValue(initial);
        comboBox.setMaxWidth(Double.MAX_VALUE);
        comboBox.setOnAction(e -> onSelected.accept(comboBox.getValue()));
        return new VBox(2, new Label(label), comboBox);
    }

    public static void main(String[] args) {
        launch(Demo.class, args);
    }
}

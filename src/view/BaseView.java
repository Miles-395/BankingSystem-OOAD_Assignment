package view;

import app.AppContext;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.Callback;

import java.io.IOException;
import java.util.Optional;

public abstract class BaseView {
    protected AppContext context;
    protected Navigator navigator;
    private Parent root;

    public static BaseView load(String fxmlFile, AppContext context, Navigator navigator) throws IOException {
        FXMLLoader loader = new FXMLLoader(BaseView.class.getResource("/" + fxmlFile));
        Parent root = loader.load();
        BaseView view = loader.getController();
        view.context = context;
        view.navigator = navigator;
        view.root = root;
        view.start();
        return view;
    }

    /** @return the layout that was loaded from the FXML file. */
    public Parent getView() {
        return root;
    }

    /** Called once the screen is loaded. Each screen fills in its data here (polymorphism). */
    protected abstract void start();

    protected void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
        alert.setHeaderText("Something went wrong");
        alert.setTitle("Error");
        alert.showAndWait();
    }

    protected void showInfo(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alert.setHeaderText(header);
        alert.setTitle("Success");
        alert.showAndWait();
    }

    protected boolean confirm(String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(header);
        alert.setTitle("Please confirm");
        Optional<ButtonType> answer = alert.showAndWait();
        if (answer.isPresent() && answer.get() == ButtonType.YES) {
            return true;
        } else {
            return false;
        }
    }

    /**
     * The columns of a table are made in the FXML file. This method tells every column
     * what to show: for each row the table calls cellText(row, column title).
     */
    protected <S> void setUpColumns(TableView<S> table) {
        for (TableColumn<S, ?> column : table.getColumns()) {
            setUpColumn((TableColumn<S, String>) column);
        }
    }

    private <S> void setUpColumn(TableColumn<S, String> column) {
        String title = column.getText();
        column.setCellValueFactory(new Callback<TableColumn.CellDataFeatures<S, String>, ObservableValue<String>>() {
            @Override
            public ObservableValue<String> call(TableColumn.CellDataFeatures<S, String> cell) {
                return new SimpleStringProperty(cellText(cell.getValue(), title));
            }
        });
    }

    protected String cellText(Object row, String column) {
        return "";
    }
}


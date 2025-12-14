package alquiler_patinetes;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ResourceBundle;

import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ControladorConsulta implements Initializable {
    @FXML private Pagination pagination;
    @FXML private TextField dniTextField;

    private Modelo modelo = new Modelo();
    private static final int ROWS_PER_PAGE = 5;
    private ObservableList<AlquilerPatinete> datos = javafx.collections.FXCollections.observableArrayList();

    // Esta referencia te dará SIEMPRE el TableView mostrado
    private TableView<AlquilerPatinete> tableViewActivo;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            modelo.conexionDB();
        } catch (Exception e) {
            e.printStackTrace();
        }
        actualizarPaginacion();
    }

    @FXML
    private void buscarPorDNI() {
        String dni = dniTextField.getText().trim();
        try {
            datos = modelo.buscarAlquileresPorDni(dni);
            System.out.println("✅ Datos cargados en la lista: " + datos.size());
        } catch (SQLException e) {
            datos.clear();
            e.printStackTrace();
        }
        actualizarPaginacion();
    }

    @FXML
    private void handleEliminar(ActionEvent event) {
        TableView<AlquilerPatinete> tv = tableViewActivo;
        AlquilerPatinete seleccionado = tv != null ? tv.getSelectionModel().getSelectedItem() : null;

        if (seleccionado == null) {
            mostrarAlerta("Advertencia", "Por favor, selecciona un registro para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Estás seguro de eliminar este registro?");
        confirmacion.setContentText("DNI: " + dniTextField.getText().trim() + "\nNúmero de serie: " + seleccionado.getNumeroSerie());

        if (confirmacion.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            try {
                modelo.eliminarRegistro(dniTextField.getText().trim(), seleccionado.getNumeroSerie());
                datos.remove(seleccionado);
                actualizarPaginacion();
                mostrarAlerta("Éxito", "Registro eliminado correctamente.");
            } catch (SQLException e) {
                e.printStackTrace();
                mostrarAlerta("Error", "No se pudo eliminar el registro: " + e.getMessage());
            }
        }
    }

    private void actualizarPaginacion() {
        int pageCount = (int) Math.ceil((double) datos.size() / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount < 1 ? 1 : pageCount);
        pagination.setPageFactory(this::createPage);
    }

    private VBox createPage(int pageIndex) {
        TableView<AlquilerPatinete> tv = new TableView<>();

        TableColumn<AlquilerPatinete, String> colNombre = new TableColumn<>("Nombre");
        colNombre.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getNombre()));

        TableColumn<AlquilerPatinete, String> colNumSerie = new TableColumn<>("Número de serie");
        colNumSerie.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getNumeroSerie()));

        TableColumn<AlquilerPatinete, String> colFechaRecogida = new TableColumn<>("Fecha de recogida");
        colFechaRecogida.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getFechaRecogida()));

        TableColumn<AlquilerPatinete, String> colFechaDevolucion = new TableColumn<>("Fecha de devolución");
        colFechaDevolucion.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getFechaDevolucion()));

        tv.getColumns().addAll(colNombre, colNumSerie, colFechaRecogida, colFechaDevolucion);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, datos.size());
        ObservableList<AlquilerPatinete> subList = datos.isEmpty() 
            ? javafx.collections.FXCollections.observableArrayList() 
            : javafx.collections.FXCollections.observableArrayList(datos.subList(fromIndex, toIndex));
        tv.setItems(subList);

        VBox.setVgrow(tv, Priority.ALWAYS);
        VBox caja = new VBox(tv);
        caja.setFillWidth(true);

        // Esto asegura que SIEMPRE tengas la referencia del TableView visible
        tableViewActivo = tv;

        return caja;
    }

    @FXML
    private void handleAlta(ActionEvent event) throws IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("vistaRegistro.fxml"));
        Scene scene = new Scene(root);
        scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
        stage.setScene(scene);
        stage.setTitle("Registrar nuevo alquiler");
        stage.show();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

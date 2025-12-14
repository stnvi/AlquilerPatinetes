package alquiler_patinetes;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Pagination;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class ControladorListaPatinetes implements Initializable {
    @FXML private Pagination pagination;
    @FXML private javafx.scene.control.Button botonSeleccionar;
    @FXML private javafx.scene.control.Button botonVolver;
    private TableView<Patinete> currentTableView;

    private ObservableList<Patinete> listaPatinetes = FXCollections.observableArrayList();
    private static final int ROWS_PER_PAGE = 10;
    private ControladorRegistro controladorRegistroPrincipal;

    public void setControladorRegistro(ControladorRegistro ctrl) {
        this.controladorRegistroPrincipal = ctrl;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        cargarPatinetesDesdeBD();
        actualizarPaginacion();
    }

    private void cargarPatinetesDesdeBD() {
        listaPatinetes.clear();
        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ALQUILERPATIN", "ivants", "admin123")) {
            String sql = "SELECT numSerie, marca, color, modelo FROM patinetes";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                listaPatinetes.add(new Patinete(
                        rs.getInt("numSerie"),
                        rs.getString("marca"),
                        rs.getString("color"),
                        rs.getString("modelo")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void actualizarPaginacion() {
        int pageCount = (int) Math.ceil((double) listaPatinetes.size() / ROWS_PER_PAGE);
        pagination.setPageCount(pageCount == 0 ? 1 : pageCount);
        pagination.setCurrentPageIndex(0);
        pagination.setPageFactory(this::createPage);
    }

    private VBox createPage(int pageIndex) {
        TableView<Patinete> tv = new TableView<>();
        TableColumn<Patinete, Integer> colNumSerie = new TableColumn<>("Número de serie");
        TableColumn<Patinete, String> colMarca = new TableColumn<>("Marca");
        TableColumn<Patinete, String> colColor = new TableColumn<>("Color");
        TableColumn<Patinete, String> colModelo = new TableColumn<>("Modelo");

        colNumSerie.setCellValueFactory(p -> new javafx.beans.property.SimpleIntegerProperty(p.getValue().getNumeroSerie()).asObject());
        colMarca.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getMarca()));
        colColor.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getColor()));
        colModelo.setCellValueFactory(p -> new javafx.beans.property.SimpleStringProperty(p.getValue().getModelo()));
        tv.getColumns().addAll(colNumSerie, colMarca, colColor, colModelo);

        int fromIndex = pageIndex * ROWS_PER_PAGE;
        int toIndex = Math.min(fromIndex + ROWS_PER_PAGE, listaPatinetes.size());
        ObservableList<Patinete> subList = listaPatinetes.isEmpty()
                ? FXCollections.observableArrayList()
                : FXCollections.observableArrayList(listaPatinetes.subList(fromIndex, toIndex));
        tv.setItems(subList);

        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(tv, Priority.ALWAYS);

        VBox caja = new VBox(tv);
        caja.setFillWidth(true);
        caja.setSpacing(0);

        // Guarda currentTableView para usarlo en seleccionador
        currentTableView = tv;
        return caja;
    }

    @FXML
    private void handleSeleccionar(ActionEvent event) {
        // Toma la tabla de la página actual para obtener la selección
        Patinete seleccionado = currentTableView != null ? currentTableView.getSelectionModel().getSelectedItem() : null;
        if (seleccionado == null) {
            return;
        }
        if (controladorRegistroPrincipal != null) {
            controladorRegistroPrincipal.setNumeroSeriePatinete(String.valueOf(seleccionado.getNumeroSerie()));
        }
        Stage thisStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        thisStage.close();
    }

    @FXML
    private void handleVolver(ActionEvent event) {
        Stage thisStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        thisStage.close();
    }
}

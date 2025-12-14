package alquiler_patinetes;

import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ResourceBundle;
import java.util.regex.Pattern;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ControladorRegistro implements Initializable {

    @FXML private TextField txtDNI;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPatinete;
    @FXML private DatePicker dpRecogida;
    @FXML private DatePicker dpDevolucion;
    @FXML private Button botonBuscar;
    @FXML private Button botonGuardar;
    @FXML private Button botonLimpiarDatos;
    @FXML private Button botonConsulta;
    @FXML private Label lblDNI;
    @FXML private Label lblNombre;
    @FXML private Label lblEmail;
    @FXML private Label lblPatinete;
    @FXML private Label lblFRecog;
    @FXML private Label lblFDev;
    @FXML private TextField txtTelefono;
    @FXML private Label lblTelefono;

    
    private Modelo modelo = new Modelo();

    private static final Pattern DNI_PATTERN = Pattern.compile("^\\d{8}[A-Z]$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        try {
            modelo.conexionDB();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        // Configura formato de fechas dd/MM/yyyy (minúsculas)
        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy");
        
        dpRecogida.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? formatter.format(date) : "";
            }
            @Override
            public LocalDate fromString(String string) {
                return string != null && !string.isEmpty() ? LocalDate.parse(string, formatter) : null;
            }
        });
        
        dpDevolucion.setConverter(new javafx.util.StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate date) {
                return date != null ? formatter.format(date) : "";
            }
            @Override
            public LocalDate fromString(String string) {
                return string != null && !string.isEmpty() ? LocalDate.parse(string, formatter) : null;
            }
        });
    }

    
    public void setNumeroSeriePatinete(String numeroSerie) {
        txtPatinete.setText(numeroSerie);
    }

    @FXML
    private void guardarRegistro() {
        String dni = txtDNI.getText().trim();
        String nombre = txtNombre.getText().trim();
        String telefonoTexto = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String numSerie = txtPatinete.getText().trim();
        LocalDate fechaRecogida = dpRecogida.getValue();
        LocalDate fechaDevolucion = dpDevolucion.getValue();

        // Validación: campos vacíos
        if (dni.isEmpty() || nombre.isEmpty() || telefonoTexto.isEmpty() || email.isEmpty() || numSerie.isEmpty() || fechaRecogida == null || fechaDevolucion == null) {
            mostrarAlerta("Error de validación", "Todos los campos son obligatorios.");
            return;
        }

        // Validación: DNI formato 12345678X
        if (!DNI_PATTERN.matcher(dni).matches()) {
            mostrarAlerta("Error de validación", "El DNI debe tener el formato: 8 números seguidos de una letra (Ej: 12345678X).");
            return;
        }

        // Validación: Nombre completo (mínimo 2 palabras)
        String[] palabras = nombre.split("\\s+");
        if (palabras.length < 2) {
            mostrarAlerta("Error de validación", "El nombre completo debe contener al menos 2 palabras (nombre y apellido).");
            return;
        }

        // Validación: teléfono exactamente 9 dígitos
        if (!telefonoTexto.matches("\\d{9}")) {
            mostrarAlerta("Error de validación", "El teléfono debe tener exactamente 9 dígitos.");
            return;
        }

        int telefono = Integer.parseInt(telefonoTexto);

        // Validación: Email con formato correcto
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            mostrarAlerta("Error de validación", "El email debe tener un formato válido (Ej: usuario@dominio.com).");
            return;
        }

        // Validación: Fecha de recogida debe ser igual O anterior a la fecha de devolución
        if (fechaRecogida.isAfter(fechaDevolucion)) {
            mostrarAlerta("Error de validación", "La fecha de recogida NO puede ser posterior a la fecha de devolución.\n" +
                         "Recogida: " + fechaRecogida + "\n" +
                         "Devolución: " + fechaDevolucion);
            return;
        }

        // Si la fecha de recogida es igual a la de devolución, muestra una advertencia
        if (fechaRecogida.isEqual(fechaDevolucion)) {
            Alert advertencia = new Alert(Alert.AlertType.WARNING);
            advertencia.setTitle("Advertencia");
            advertencia.setHeaderText("Fechas iguales");
            advertencia.setContentText("La fecha de recogida y devolución son iguales. ¿Deseas continuar?");
            if (advertencia.showAndWait().get() != javafx.scene.control.ButtonType.OK) {
                return;
            }
        }

        // Lógica de almacenamiento en BD
        try {
            modelo.insertarRegistro(dni, nombre, email, telefono, numSerie, fechaRecogida, fechaDevolucion);
            mostrarAlerta("Éxito", "Registro guardado correctamente.");
            limpiarDatos();
        } catch (SQLException ex) {
            ex.printStackTrace();
            mostrarAlerta("Error de base de datos", "No se pudo guardar el registro: " + ex.getMessage());
        }
    }



    @FXML
    private void limpiarDatos() {
        txtDNI.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtEmail.clear();
        txtPatinete.clear();
        dpRecogida.setValue(null);
        dpDevolucion.setValue(null);
    }
    
    @FXML
    private void irConsulta(javafx.event.ActionEvent event) throws java.io.IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("vistaConsulta.fxml"));
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.setTitle("Consulta de Alquileres");
        stage.show();
    }
    
    @FXML
    private void irListaPatinetes(javafx.event.ActionEvent event) throws java.io.IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("vistaListaPatinetes.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle("Lista de patinetes");
        stage.setScene(new Scene(root));
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(((Node) event.getSource()).getScene().getWindow());

        ControladorListaPatinetes ctrl = loader.getController();
        ctrl.setControladorRegistro(this);

        stage.showAndWait();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}

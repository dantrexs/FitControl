
package cl.fitcontrol.controlador;

import cl.fitcontrol.repository.FitControlRepository;
import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.modelo.Membresia;
import cl.fitcontrol.modelo.MembresiaBasica;
import cl.fitcontrol.modelo.MembresiaPremium;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;
import java.io.IOException;
import java.util.ArrayList;

public class PrincipalController {

    // CAMPOS DE SOCIOS
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtBuscarSocio;

    // TABLA DE SOCIOS
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colRut;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colTelefono;
    @FXML private TableColumn<Socio, String> colCorreo;

    // CAMPOS DE MEMBRESIAS (se conservan porque existen en el FXML principal)
    @FXML private TextField txtCodigo;
    @FXML private DatePicker fechaInicio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidadClases;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private TextField txtBuscarMembresia;

    // TABLA DE MEMBRESIAS
    @FXML private TableView<Membresia> tablaMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, Integer> colDuracion;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colPrecio;

    // REPOSITORY
    private final FitControlRepository repository = new FitControlRepository();

    // LISTAS
    private final ObservableList<Socio> listaSocios =
            FXCollections.observableArrayList();

    private final ObservableList<Membresia> listaMembresias =
            FXCollections.observableArrayList();

    private final FilteredList<Socio> sociosFiltrados =
            new FilteredList<>(listaSocios, p -> true);

    private final FilteredList<Membresia> membresiasFiltradas =
            new FilteredList<>(listaMembresias, p -> true);

    @FXML
    public void initialize() {

        // TABLA SOCIOS
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        // TABLA MEMBRESIAS
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracionMeses"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colTipo.setCellValueFactory(dato -> {
            if (dato.getValue() instanceof MembresiaBasica) {
                return new SimpleStringProperty("Basica");
            }
            return new SimpleStringProperty("Premium");
        });

        colPrecio.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        "$" + String.format("%.0f",
                                dato.getValue().calcularPrecio())
                )
        );

        tablaSocios.setItems(sociosFiltrados);
        tablaMembresias.setItems(membresiasFiltradas);

        cargarSocios();
        cargarMembresias();

        // BUSQUEDA DE SOCIOS
        txtBuscarSocio.textProperty().addListener((observable, anterior, nuevo) -> {
            String busqueda = nuevo.toLowerCase().trim();

            sociosFiltrados.setPredicate(socio ->
                    socio.getRut().toLowerCase().contains(busqueda) ||
                            socio.getNombre().toLowerCase().contains(busqueda) ||
                            socio.getTelefono().toLowerCase().contains(busqueda) ||
                            socio.getCorreo().toLowerCase().contains(busqueda)
            );
        });

        // BUSQUEDA DE MEMBRESIAS
        txtBuscarMembresia.textProperty().addListener((observable, anterior, nuevo) -> {
            String busqueda = nuevo.toLowerCase().trim();

            membresiasFiltradas.setPredicate(membresia -> {

                String tipo = membresia instanceof MembresiaBasica
                        ? "basica" : "premium";

                Socio socio = membresia.getSocio();

                return membresia.getCodigo().toLowerCase().contains(busqueda) ||
                        membresia.getEstado().toLowerCase().contains(busqueda) ||
                        tipo.contains(busqueda) ||
                        socio.getNombre().toLowerCase().contains(busqueda) ||
                        socio.getRut().toLowerCase().contains(busqueda);
            });
        });

        // SELECCIONAR SOCIO
        tablaSocios.getSelectionModel().selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {
                    if (seleccionado != null) {
                        txtRut.setText(seleccionado.getRut());
                        txtNombre.setText(seleccionado.getNombre());
                        txtTelefono.setText(seleccionado.getTelefono());
                        txtCorreo.setText(seleccionado.getCorreo());
                    }
                });
    }

    // CARGAR SOCIOS
    private void cargarSocios() {
        try {
            listaSocios.setAll(repository.listarSocios());
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar socios: " + e.getMessage());
        }
    }

    // REGISTRAR SOCIO
    @FXML
    public void registrarSocio() {
        try {
            Socio socio = new Socio(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            repository.registrarSocio(socio);

            mostrarMensaje("Socio registrado correctamente.");
            limpiarCamposSocio();
            cargarSocios();

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error al registrar socio: " + e.getMessage());
        }
    }

    // MODIFICAR SOCIO
    @FXML
    public void modificarSocio() {
        try {
            Socio socio = new Socio(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            repository.modificarSocio(socio);

            mostrarMensaje("Socio modificado correctamente.");
            limpiarCamposSocio();
            cargarSocios();

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error al modificar socio: " + e.getMessage());
        }
    }

    // ELIMINAR SOCIO
    @FXML
    public void eliminarSocio() {
        try {
            String rut = txtRut.getText();

            if (rut == null || rut.isEmpty()) {
                mostrarMensaje("Seleccione un socio.");
                return;
            }

            if (!confirmarEliminacion("¿Esta seguro de eliminar este socio?")) {
                return;
            }

            repository.eliminarSocio(rut);

            mostrarMensaje("Socio eliminado correctamente.");
            limpiarCamposSocio();
            cargarSocios();

        } catch (SQLException e) {
            mostrarMensaje("No se pudo eliminar. El socio puede tener membresias asociadas.");
        }
    }

    // LIMPIAR SOCIOS
    @FXML
    public void limpiarCamposSocio() {
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        tablaSocios.getSelectionModel().clearSelection();
    }

    // ABRIR VENTANA PARA REGISTRAR
    @FXML
    public void registrarMembresia() {
        abrirVentanaMembresia(null);
    }

    // ABRIR VENTANA PARA MODIFICAR
    @FXML
    public void modificarMembresia() {
        Membresia seleccionada =
                tablaMembresias.getSelectionModel().getSelectedItem();

        if (seleccionada == null) {
            mostrarMensaje("Seleccione una membresia de la tabla.");
            return;
        }

        abrirVentanaMembresia(seleccionada);
    }

    // ABRIR VENTANA SECUNDARIA
    private void abrirVentanaMembresia(Membresia membresia) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/fitcontrol/vista/membresia.fxml")
            );

            Parent root = loader.load();

            MembresiaController controlador = loader.getController();

            if (membresia != null) {
                controlador.prepararEdicion(membresia);
            }

            Stage ventana = new Stage();
            ventana.setTitle("FitControl - Gestion de Membresias");
            ventana.setScene(new Scene(root));

            ventana.showAndWait();

            cargarMembresias();

        } catch (IOException e) {
            mostrarMensaje("Error al abrir la ventana: " + e.getMessage());
        }
    }

    // CARGAR MEMBRESIAS
    private void cargarMembresias() {
        try {
            listaMembresias.setAll(repository.listarMembresias());
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar membresias: " + e.getMessage());
        }
    }

    // ELIMINAR MEMBRESIA
    @FXML
    public void eliminarMembresia() {
        try {
            Membresia membresia =
                    tablaMembresias.getSelectionModel().getSelectedItem();

            if (membresia == null) {
                mostrarMensaje("Seleccione una membresia de la tabla.");
                return;
            }

            if (!confirmarEliminacion("¿Esta seguro de eliminar esta membresia?")) {
                return;
            }

            repository.eliminarMembresia(membresia.getCodigo());

            mostrarMensaje("Membresia eliminada correctamente.");
            cargarMembresias();

        } catch (SQLException e) {
            mostrarMensaje("Error al eliminar membresia: " + e.getMessage());
        }
    }

    // LIMPIAR MEMBRESIAS
    @FXML
    public void limpiarCamposMembresia() {
        txtCodigo.clear();
        fechaInicio.setValue(null);
        txtDuracion.clear();
        cmbSocio.setValue(null);
        cmbTipo.setValue(null);
        txtCantidadClases.clear();
        cmbEstado.setValue(null);
        tablaMembresias.getSelectionModel().clearSelection();
    }

    // CONFIRMAR ELIMINACION
    private boolean confirmarEliminacion(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminacion");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);

        return alerta.showAndWait()
                .filter(respuesta -> respuesta == ButtonType.OK)
                .isPresent();
    }

    // MOSTRAR MENSAJES
    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("FitControl");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

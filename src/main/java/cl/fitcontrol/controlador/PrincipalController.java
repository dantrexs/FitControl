
package cl.fitcontrol.controlador;

import cl.fitcontrol.repository.FitControlRepository;
import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.modelo.Membresia;
import cl.fitcontrol.modelo.MembresiaBasica;
import cl.fitcontrol.modelo.MembresiaPremium;

import javafx.fxml.FXML;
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
import java.time.LocalDate;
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

    // CAMPOS DE MEMBRESIAS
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

    // LISTAS PARA BUSQUEDA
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

        // CONFIGURAR TABLA DE SOCIOS
        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        // CONFIGURAR TABLA DE MEMBRESIAS
        colCodigo.setCellValueFactory(new PropertyValueFactory<>("codigo"));
        colDuracion.setCellValueFactory(new PropertyValueFactory<>("duracionMeses"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colTipo.setCellValueFactory(dato -> {
            Membresia membresia = dato.getValue();

            if (membresia instanceof MembresiaBasica) {
                return new SimpleStringProperty("Basica");
            } else {
                return new SimpleStringProperty("Premium");
            }
        });

        colPrecio.setCellValueFactory(dato -> {
            Membresia membresia = dato.getValue();

            return new SimpleStringProperty(
                    "$" + String.format("%.0f", membresia.calcularPrecio())
            );
        });

        // MOSTRAR LISTAS EN LAS TABLAS
        tablaSocios.setItems(sociosFiltrados);
        tablaMembresias.setItems(membresiasFiltradas);

        // OPCIONES DE MEMBRESIAS
        cmbTipo.getItems().addAll("Basica", "Premium");

        cmbEstado.getItems().addAll(
                "Pendiente",
                "Activa",
                "Suspendida",
                "Finalizada"
        );

        // CARGAR INFORMACION
        cargarSocios();
        cargarListaSocios();
        cargarMembresias();

        // BUSQUEDA DINAMICA DE SOCIOS
        txtBuscarSocio.textProperty().addListener((observable, anterior, nuevo) -> {

            String busqueda = nuevo.toLowerCase().trim();

            sociosFiltrados.setPredicate(socio ->
                    socio.getRut().toLowerCase().contains(busqueda) ||
                            socio.getNombre().toLowerCase().contains(busqueda) ||
                            socio.getTelefono().toLowerCase().contains(busqueda) ||
                            socio.getCorreo().toLowerCase().contains(busqueda)
            );
        });

        // BUSQUEDA DINAMICA DE MEMBRESIAS
        txtBuscarMembresia.textProperty().addListener((observable, anterior, nuevo) -> {

            String busqueda = nuevo.toLowerCase().trim();

            membresiasFiltradas.setPredicate(membresia -> {

                String tipo;

                if (membresia instanceof MembresiaBasica) {
                    tipo = "basica";
                } else {
                    tipo = "premium";
                }

                Socio socio = membresia.getSocio();

                return membresia.getCodigo().toLowerCase().contains(busqueda) ||
                        membresia.getEstado().toLowerCase().contains(busqueda) ||
                        tipo.contains(busqueda) ||
                        socio.getNombre().toLowerCase().contains(busqueda) ||
                        socio.getRut().toLowerCase().contains(busqueda);
            });
        });

        // SELECCIONAR SOCIO
        tablaSocios.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        txtRut.setText(seleccionado.getRut());
                        txtNombre.setText(seleccionado.getNombre());
                        txtTelefono.setText(seleccionado.getTelefono());
                        txtCorreo.setText(seleccionado.getCorreo());
                    }
                });

        // SELECCIONAR MEMBRESIA
        tablaMembresias.getSelectionModel()
                .selectedItemProperty()
                .addListener((observable, anterior, seleccionada) -> {

                    if (seleccionada != null) {

                        txtCodigo.setText(seleccionada.getCodigo());
                        fechaInicio.setValue(seleccionada.getFechaInicio());

                        txtDuracion.setText(
                                String.valueOf(seleccionada.getDuracionMeses())
                        );

                        cmbSocio.setValue(seleccionada.getSocio());
                        cmbEstado.setValue(seleccionada.getEstado());

                        if (seleccionada instanceof MembresiaBasica) {

                            MembresiaBasica basica =
                                    (MembresiaBasica) seleccionada;

                            cmbTipo.setValue("Basica");

                            txtCantidadClases.setText(
                                    String.valueOf(basica.getClasesGrupales())
                            );

                        } else {

                            MembresiaPremium premium =
                                    (MembresiaPremium) seleccionada;

                            cmbTipo.setValue("Premium");

                            txtCantidadClases.setText(
                                    String.valueOf(premium.getClasesPersonalizadas())
                            );
                        }
                    }
                });
    }

    // CARGAR SOCIOS EN LA TABLA
    private void cargarSocios() {

        try {
            ArrayList<Socio> socios = repository.listarSocios();
            listaSocios.setAll(socios);

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar socios: " + e.getMessage());
        }
    }

    // CARGAR SOCIOS EN EL COMBOBOX
    private void cargarListaSocios() {

        try {
            ArrayList<Socio> socios = repository.listarSocios();
            cmbSocio.getItems().setAll(socios);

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
            cargarListaSocios();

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
            cargarListaSocios();

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar socio: " + e.getMessage());
        }
    }

    // ELIMINAR SOCIO CON CONFIRMACION
    @FXML
    public void eliminarSocio() {

        try {
            String rut = txtRut.getText();

            if (rut == null || rut.isEmpty()) {
                mostrarMensaje("Seleccione un socio.");
                return;
            }

            if (!confirmarEliminacion(
                    "¿Esta seguro de que desea eliminar este socio?")) {
                return;
            }

            repository.eliminarSocio(rut);

            mostrarMensaje("Socio eliminado correctamente.");

            limpiarCamposSocio();
            cargarSocios();
            cargarListaSocios();

        } catch (SQLException e) {
            mostrarMensaje("No se pudo eliminar el socio. Puede tener membresias asociadas.");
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

    // CARGAR MEMBRESIAS
    private void cargarMembresias() {

        try {
            ArrayList<Membresia> membresias = repository.listarMembresias();
            listaMembresias.setAll(membresias);

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar membresias: " + e.getMessage());
        }
    }

    // REGISTRAR MEMBRESIA
    @FXML
    public void registrarMembresia() {

        try {

            if (cmbSocio.getValue() == null ||
                    cmbTipo.getValue() == null ||
                    fechaInicio.getValue() == null ||
                    cmbEstado.getValue() == null) {

                mostrarMensaje("Complete todos los campos de la membresia.");
                return;
            }

            String codigo = txtCodigo.getText();
            int duracion = Integer.parseInt(txtDuracion.getText());
            int cantidadClases = Integer.parseInt(txtCantidadClases.getText());

            Socio socio = cmbSocio.getValue();
            LocalDate fecha = fechaInicio.getValue();

            Membresia membresia;

            if (cmbTipo.getValue().equals("Basica")) {

                membresia = new MembresiaBasica(
                        codigo, fecha, duracion, socio, cantidadClases
                );

            } else {

                membresia = new MembresiaPremium(
                        codigo, fecha, duracion, socio, cantidadClases
                );
            }

            membresia.setEstado(cmbEstado.getValue());

            repository.registrarMembresia(membresia);

            mostrarMensaje(
                    "Membresia registrada correctamente.\nPrecio total: $" +
                            String.format("%.0f", membresia.calcularPrecio())
            );

            limpiarCamposMembresia();
            cargarMembresias();

        } catch (NumberFormatException e) {
            mostrarMensaje("La duracion y cantidad de clases deben ser numeros.");

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {
            mostrarMensaje("Error al registrar membresia: " + e.getMessage());
        }
    }

    // MODIFICAR MEMBRESIA
    @FXML
    public void modificarMembresia() {

        try {

            Membresia membresia =
                    tablaMembresias.getSelectionModel().getSelectedItem();

            if (membresia == null) {
                mostrarMensaje("Seleccione una membresia de la tabla.");
                return;
            }

            if (cmbEstado.getValue() == null) {
                mostrarMensaje("Seleccione un estado.");
                return;
            }

            int duracion = Integer.parseInt(txtDuracion.getText());

            membresia.setDuracionMeses(duracion);
            membresia.setEstado(cmbEstado.getValue());

            repository.modificarMembresia(membresia);

            mostrarMensaje("Membresia modificada correctamente.");

            limpiarCamposMembresia();
            cargarMembresias();

        } catch (NumberFormatException e) {
            mostrarMensaje("La duracion debe ser un numero.");

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar membresia: " + e.getMessage());
        }
    }

    // ELIMINAR MEMBRESIA CON CONFIRMACION
    @FXML
    public void eliminarMembresia() {

        try {

            Membresia membresia =
                    tablaMembresias.getSelectionModel().getSelectedItem();

            if (membresia == null) {
                mostrarMensaje("Seleccione una membresia de la tabla.");
                return;
            }

            if (!confirmarEliminacion(
                    "¿Esta seguro de que desea eliminar esta membresia?")) {
                return;
            }

            repository.eliminarMembresia(membresia.getCodigo());

            mostrarMensaje("Membresia eliminada correctamente.");

            limpiarCamposMembresia();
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

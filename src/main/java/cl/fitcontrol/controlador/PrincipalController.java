package cl.fitcontrol.controlador;

import cl.fitcontrol.dao.SocioDAO;
import cl.fitcontrol.modelo.Socio;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.util.ArrayList;

public class PrincipalController {

    @FXML
    private TextField txtRut;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtTelefono;

    @FXML
    private TextField txtCorreo;

    @FXML
    private TableView<Socio> tablaSocios;

    @FXML
    private TableColumn<Socio, String> colRut;

    @FXML
    private TableColumn<Socio, String> colNombre;

    @FXML
    private TableColumn<Socio, String> colTelefono;

    @FXML
    private TableColumn<Socio, String> colCorreo;

    private SocioDAO socioDAO = new SocioDAO();

    @FXML
    public void initialize() {

        colRut.setCellValueFactory(new PropertyValueFactory<>("rut"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colTelefono.setCellValueFactory(new PropertyValueFactory<>("telefono"));
        colCorreo.setCellValueFactory(new PropertyValueFactory<>("correo"));

        cargarSocios();

        tablaSocios.getSelectionModel().selectedItemProperty().addListener(
                (observable, anterior, seleccionado) -> {

                    if (seleccionado != null) {
                        txtRut.setText(seleccionado.getRut());
                        txtNombre.setText(seleccionado.getNombre());
                        txtTelefono.setText(seleccionado.getTelefono());
                        txtCorreo.setText(seleccionado.getCorreo());
                    }
                }
        );
    }

    // Cargar socios
    private void cargarSocios() {

        try {
            ArrayList<Socio> socios = socioDAO.listar();
            tablaSocios.getItems().setAll(socios);

        } catch (SQLException e) {
            mostrarMensaje("Error al cargar los socios: " + e.getMessage());
        }
    }

    // Registrar socio
    @FXML
    public void registrarSocio() {

        try {
            Socio socio = new Socio(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            socioDAO.registrar(socio);

            mostrarMensaje("Socio registrado correctamente.");

            limpiarCampos();
            cargarSocios();

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {
            mostrarMensaje("Error al registrar: " + e.getMessage());
        }
    }

    // Modificar socio
    @FXML
    public void modificarSocio() {

        try {
            Socio socio = new Socio(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );

            socioDAO.modificar(socio);

            mostrarMensaje("Socio modificado correctamente.");

            limpiarCampos();
            cargarSocios();

        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {
            mostrarMensaje("Error al modificar: " + e.getMessage());
        }
    }

    // Eliminar socio
    @FXML
    public void eliminarSocio() {

        String rut = txtRut.getText();

        if (rut.isEmpty()) {
            mostrarMensaje("Seleccione un socio para eliminar.");
            return;
        }

        try {
            socioDAO.eliminar(rut);

            mostrarMensaje("Socio eliminado correctamente.");

            limpiarCampos();
            cargarSocios();

        } catch (SQLException e) {
            mostrarMensaje("No se pudo eliminar. Puede tener membresias asociadas: "
                    + e.getMessage());
        }
    }

    // Limpiar campos
    @FXML
    public void limpiarCampos() {

        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();

        tablaSocios.getSelectionModel().clearSelection();
    }

    // Mostrar mensajes
    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("FitControl");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

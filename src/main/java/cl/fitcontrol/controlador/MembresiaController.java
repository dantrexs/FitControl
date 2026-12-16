
package cl.fitcontrol.controlador;

import cl.fitcontrol.modelo.Socio;
import cl.fitcontrol.modelo.Membresia;
import cl.fitcontrol.modelo.MembresiaBasica;
import cl.fitcontrol.modelo.MembresiaPremium;
import cl.fitcontrol.repository.FitControlRepository;

import javafx.fxml.FXML;
import javafx.stage.Stage;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.sql.SQLException;
import java.time.LocalDate;

public class MembresiaController {

    @FXML private TextField txtCodigo;
    @FXML private DatePicker fechaInicio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidadClases;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Label lblCantidadClases;

    private final FitControlRepository repository = new FitControlRepository();

    private Membresia membresiaEditar;
    private boolean modoEdicion = false;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll("Basica", "Premium");

        cmbEstado.getItems().addAll(
                "Pendiente",
                "Activa",
                "Suspendida",
                "Finalizada"
        );

        cargarSocios();
        cmbTipo.setOnAction(event -> actualizarCampoClases());
        cmbEstado.setValue("Pendiente");
    }

    private void cargarSocios() {
        try {
            cmbSocio.getItems().setAll(repository.listarSocios());
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar socios: " + e.getMessage());
        }
    }

    private void actualizarCampoClases() {
        if (cmbTipo.getValue() == null) {
            return;
        }

        if (cmbTipo.getValue().equals("Basica")) {
            lblCantidadClases.setText("Clases grupales (0 a 12)");
        } else {
            lblCantidadClases.setText("Clases personalizadas (0 a 20)");
        }
    }

    // PREPARAR DATOS PARA MODIFICAR
    public void prepararEdicion(Membresia membresia) {
        membresiaEditar = membresia;
        modoEdicion = true;

        txtCodigo.setText(membresia.getCodigo());
        txtCodigo.setEditable(false);

        fechaInicio.setValue(membresia.getFechaInicio());
        txtDuracion.setText(String.valueOf(membresia.getDuracionMeses()));
        cmbSocio.setValue(membresia.getSocio());
        cmbEstado.setValue(membresia.getEstado());

        if (membresia instanceof MembresiaBasica) {
            MembresiaBasica basica = (MembresiaBasica) membresia;
            cmbTipo.setValue("Basica");
            txtCantidadClases.setText(
                    String.valueOf(basica.getClasesGrupales())
            );
        } else {
            MembresiaPremium premium = (MembresiaPremium) membresia;
            cmbTipo.setValue("Premium");
            txtCantidadClases.setText(
                    String.valueOf(premium.getClasesPersonalizadas())
            );
        }

        actualizarCampoClases();
    }

    // GUARDAR
    @FXML
    public void guardar() {
        try {
            if (txtCodigo.getText().trim().isEmpty()
                    || fechaInicio.getValue() == null
                    || txtDuracion.getText().trim().isEmpty()
                    || cmbSocio.getValue() == null
                    || cmbTipo.getValue() == null
                    || txtCantidadClases.getText().trim().isEmpty()
                    || cmbEstado.getValue() == null) {

                mostrarMensaje("Complete todos los campos.");
                return;
            }

            int duracion = Integer.parseInt(txtDuracion.getText().trim());
            int cantidad = Integer.parseInt(txtCantidadClases.getText().trim());

            if (modoEdicion) {

                if (membresiaEditar instanceof MembresiaBasica
                        && cmbTipo.getValue().equals("Basica")) {

                    ((MembresiaBasica) membresiaEditar)
                            .setClasesGrupales(cantidad);

                } else if (membresiaEditar instanceof MembresiaPremium
                        && cmbTipo.getValue().equals("Premium")) {

                    ((MembresiaPremium) membresiaEditar)
                            .setClasesPersonalizadas(cantidad);

                } else {
                    mostrarMensaje("No se puede cambiar el tipo de membresia.");
                    return;
                }

                membresiaEditar.setDuracionMeses(duracion);
                membresiaEditar.setEstado(cmbEstado.getValue());

                repository.modificarMembresia(membresiaEditar);

                mostrarMensaje("Membresia modificada correctamente.");

            } else {

                Socio socio = cmbSocio.getValue();
                LocalDate fecha = fechaInicio.getValue();

                Membresia nueva;

                if (cmbTipo.getValue().equals("Basica")) {
                    nueva = new MembresiaBasica(
                            txtCodigo.getText().trim(),
                            fecha,
                            duracion,
                            socio,
                            cantidad
                    );
                } else {
                    nueva = new MembresiaPremium(
                            txtCodigo.getText().trim(),
                            fecha,
                            duracion,
                            socio,
                            cantidad
                    );
                }

                nueva.setEstado(cmbEstado.getValue());

                repository.registrarMembresia(nueva);

                mostrarMensaje("Membresia registrada correctamente.");
            }

            cerrarVentana();

        } catch (NumberFormatException e) {
            mostrarMensaje("La duracion y cantidad de clases deben ser numeros.");
        } catch (IllegalArgumentException e) {
            mostrarMensaje(e.getMessage());
        } catch (SQLException e) {
            mostrarMensaje("Error al guardar membresia: " + e.getMessage());
        }
    }

    // CANCELAR
    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtCodigo.getScene().getWindow();
        ventana.close();
    }

    private void mostrarMensaje(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.INFORMATION);
        alerta.setTitle("FitControl");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

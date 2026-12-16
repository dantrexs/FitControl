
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
import javafx.scene.control.CheckBox;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;

public class MembresiaController {

    @FXML private TextField txtCodigo;
    @FXML private DatePicker fechaInicio;
    @FXML private TextField txtDuracion;
    @FXML private ComboBox<Socio> cmbSocio;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCantidadClases;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Label lblCantidadClases;

    @FXML private CheckBox chkAccesoMaquinas;
    @FXML private CheckBox chkAsesoriaNutricional;

    private final FitControlRepository repository =
            new FitControlRepository();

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
        cmbEstado.setDisable(true);

        chkAccesoMaquinas.setVisible(false);
        chkAccesoMaquinas.setManaged(false);

        chkAsesoriaNutricional.setVisible(false);
        chkAsesoriaNutricional.setManaged(false);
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

            chkAccesoMaquinas.setVisible(true);
            chkAccesoMaquinas.setManaged(true);

            chkAsesoriaNutricional.setVisible(false);
            chkAsesoriaNutricional.setManaged(false);
            chkAsesoriaNutricional.setSelected(false);

        } else {

            lblCantidadClases.setText("Clases personalizadas (0 a 20)");

            chkAccesoMaquinas.setVisible(false);
            chkAccesoMaquinas.setManaged(false);
            chkAccesoMaquinas.setSelected(false);

            chkAsesoriaNutricional.setVisible(true);
            chkAsesoriaNutricional.setManaged(true);
        }
    }

    public void prepararEdicion(Membresia membresia) {

        membresiaEditar = membresia;
        modoEdicion = true;

        txtCodigo.setText(membresia.getCodigo());
        txtCodigo.setEditable(false);

        fechaInicio.setValue(membresia.getFechaInicio());
        fechaInicio.setDisable(true);

        txtDuracion.setText(
                String.valueOf(membresia.getDuracionMeses())
        );

        cmbSocio.setValue(membresia.getSocio());
        cmbSocio.setDisable(true);

        cmbEstado.setValue(membresia.getEstado());
        cmbEstado.setDisable(false);

        if (membresia instanceof MembresiaBasica) {

            MembresiaBasica basica = (MembresiaBasica) membresia;

            cmbTipo.setValue("Basica");

            txtCantidadClases.setText(
                    String.valueOf(basica.getClasesGrupales())
            );

            chkAccesoMaquinas.setSelected(
                    basica.isAccesoMaquinas()
            );

        } else if (membresia instanceof MembresiaPremium) {

            MembresiaPremium premium = (MembresiaPremium) membresia;

            cmbTipo.setValue("Premium");

            txtCantidadClases.setText(
                    String.valueOf(premium.getClasesPersonalizadas())
            );

            chkAsesoriaNutricional.setSelected(
                    premium.isAsesoriaNutricional()
            );
        }

        cmbTipo.setDisable(true);

        actualizarCampoClases();
    }

    private boolean validarFormatoCodigo(String codigo) {

        if (codigo.length() != 7) {
            return false;
        }

        String numero = codigo.substring(4);

        for (int i = 0; i < numero.length(); i++) {

            if (!Character.isDigit(numero.charAt(i))) {
                return false;
            }
        }

        return true;
    }

    private boolean codigoExiste(String codigo) throws SQLException {

        ArrayList<Membresia> membresias =
                repository.listarMembresias();

        for (Membresia membresia : membresias) {

            if (membresia.getCodigo().equalsIgnoreCase(codigo)) {

                if (modoEdicion &&
                        membresia.getCodigo().equalsIgnoreCase(
                                membresiaEditar.getCodigo())) {
                    continue;
                }

                return true;
            }
        }

        return false;
    }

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

            String codigo =
                    txtCodigo.getText().trim().toUpperCase();

            if (cmbTipo.getValue().equals("Basica")
                    && !codigo.startsWith("BAS-")) {

                mostrarMensaje(
                        "Las membresias basicas deben usar el formato BAS-001."
                );
                return;
            }

            if (cmbTipo.getValue().equals("Premium")
                    && !codigo.startsWith("PRE-")) {

                mostrarMensaje(
                        "Las membresias premium deben usar el formato PRE-001."
                );
                return;
            }

            if (!validarFormatoCodigo(codigo)) {

                mostrarMensaje(
                        "Codigo incorrecto. Use BAS-001 o PRE-001."
                );
                return;
            }

            if (codigoExiste(codigo)) {

                mostrarMensaje(
                        "Ya existe una membresia con ese codigo."
                );
                return;
            }

            int duracion =
                    Integer.parseInt(txtDuracion.getText().trim());

            int cantidad =
                    Integer.parseInt(txtCantidadClases.getText().trim());

            if (duracion < 1 || duracion > 24) {

                mostrarMensaje(
                        "La duracion debe estar entre 1 y 24 meses."
                );
                return;
            }

            if (cmbTipo.getValue().equals("Basica")) {

                if (cantidad < 0 || cantidad > 12) {

                    mostrarMensaje(
                            "Las clases grupales deben estar entre 0 y 12."
                    );
                    return;
                }

            } else {

                if (cantidad < 0 || cantidad > 20) {

                    mostrarMensaje(
                            "Las clases personalizadas deben estar entre 0 y 20."
                    );
                    return;
                }
            }

            if (modoEdicion) {

                if (membresiaEditar instanceof MembresiaBasica) {

                    MembresiaBasica basica =
                            (MembresiaBasica) membresiaEditar;

                    basica.setClasesGrupales(cantidad);
                    basica.setAccesoMaquinas(
                            chkAccesoMaquinas.isSelected()
                    );

                } else if (membresiaEditar instanceof MembresiaPremium) {

                    MembresiaPremium premium =
                            (MembresiaPremium) membresiaEditar;

                    premium.setClasesPersonalizadas(cantidad);
                    premium.setAsesoriaNutricional(
                            chkAsesoriaNutricional.isSelected()
                    );
                }

                membresiaEditar.setDuracionMeses(duracion);
                membresiaEditar.setEstado(cmbEstado.getValue());

                repository.modificarMembresia(membresiaEditar);

                mostrarMensaje(
                        "Membresia modificada correctamente."
                );

            } else {

                Socio socio = cmbSocio.getValue();
                LocalDate fecha = fechaInicio.getValue();

                Membresia nueva;

                if (cmbTipo.getValue().equals("Basica")) {

                    nueva = new MembresiaBasica(
                            codigo,
                            fecha,
                            duracion,
                            socio,
                            cantidad,
                            chkAccesoMaquinas.isSelected()
                    );

                } else {

                    nueva = new MembresiaPremium(
                            codigo,
                            fecha,
                            duracion,
                            socio,
                            cantidad,
                            chkAsesoriaNutricional.isSelected()
                    );
                }

                nueva.setEstado("Pendiente");

                repository.registrarMembresia(nueva);

                mostrarMensaje(
                        "Membresia registrada correctamente."
                );
            }

            cerrarVentana();

        } catch (NumberFormatException e) {

            mostrarMensaje(
                    "La duracion y cantidad de clases deben ser numeros."
            );

        } catch (IllegalArgumentException e) {

            mostrarMensaje(e.getMessage());

        } catch (SQLException e) {

            mostrarMensaje(
                    "Error al guardar membresia: " + e.getMessage()
            );
        }
    }

    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {

        Stage ventana =
                (Stage) txtCodigo.getScene().getWindow();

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

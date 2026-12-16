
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
    }

    // CARGAR SOCIOS
    private void cargarSocios() {

        try {
            cmbSocio.getItems().setAll(
                    repository.listarSocios()
            );

        } catch (SQLException e) {
            mostrarMensaje(
                    "Error al cargar socios: " + e.getMessage()
            );
        }
    }

    // ACTUALIZAR ETIQUETA DE CLASES
    private void actualizarCampoClases() {

        if (cmbTipo.getValue() == null) {
            return;
        }

        if (cmbTipo.getValue().equals("Basica")) {
            lblCantidadClases.setText(
                    "Clases grupales (0 a 12)"
            );
        } else {
            lblCantidadClases.setText(
                    "Clases personalizadas (0 a 20)"
            );
        }
    }

    // PREPARAR EDICION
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

        if (membresia instanceof MembresiaBasica) {

            MembresiaBasica basica =
                    (MembresiaBasica) membresia;

            cmbTipo.setValue("Basica");

            txtCantidadClases.setText(
                    String.valueOf(basica.getClasesGrupales())
            );

        } else {

            MembresiaPremium premium =
                    (MembresiaPremium) membresia;

            cmbTipo.setValue("Premium");

            txtCantidadClases.setText(
                    String.valueOf(premium.getClasesPersonalizadas())
            );
        }

        cmbTipo.setDisable(true);

        actualizarCampoClases();
    }

    // VALIDAR FORMATO DEL CODIGO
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

    // VALIDAR QUE EL CODIGO NO ESTE REPETIDO
    private boolean codigoExiste(String codigo)
            throws SQLException {

        ArrayList<Membresia> membresias =
                repository.listarMembresias();

        for (Membresia membresia : membresias) {

            if (membresia.getCodigo().equalsIgnoreCase(codigo)) {

                if (modoEdicion &&
                        membresia.getCodigo().equalsIgnoreCase(
                                membresiaEditar.getCodigo()
                        )) {
                    continue;
                }

                return true;
            }
        }

        return false;
    }

    // GUARDAR MEMBRESIA
    @FXML
    public void guardar() {

        try {

            // VALIDAR CAMPOS VACIOS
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

            String codigo = txtCodigo.getText()
                    .trim().toUpperCase();

            // VALIDAR PREFIJO DEL CODIGO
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

            // VALIDAR FORMATO
            if (!validarFormatoCodigo(codigo)) {

                mostrarMensaje(
                        "Codigo incorrecto. Use BAS-001 o PRE-001."
                );
                return;
            }

            // VALIDAR CODIGO REPETIDO
            if (codigoExiste(codigo)) {

                mostrarMensaje(
                        "Ya existe una membresia con ese codigo."
                );
                return;
            }

            // VALIDAR NUMEROS
            int duracion = Integer.parseInt(
                    txtDuracion.getText().trim()
            );

            int cantidad = Integer.parseInt(
                    txtCantidadClases.getText().trim()
            );

            // VALIDAR DURACION
            if (duracion < 1 || duracion > 24) {

                mostrarMensaje(
                        "La duracion debe estar entre 1 y 24 meses."
                );
                return;
            }

            // VALIDAR CANTIDAD DE CLASES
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

                // MODIFICAR MEMBRESIA BASICA
                if (membresiaEditar instanceof MembresiaBasica) {

                    ((MembresiaBasica) membresiaEditar)
                            .setClasesGrupales(cantidad);

                } else {

                    // MODIFICAR MEMBRESIA PREMIUM
                    ((MembresiaPremium) membresiaEditar)
                            .setClasesPersonalizadas(cantidad);
                }

                membresiaEditar.setDuracionMeses(duracion);
                membresiaEditar.setEstado(cmbEstado.getValue());

                repository.modificarMembresia(membresiaEditar);

                mostrarMensaje(
                        "Membresia modificada correctamente."
                );

            } else {

                // REGISTRAR NUEVA MEMBRESIA
                Socio socio = cmbSocio.getValue();
                LocalDate fecha = fechaInicio.getValue();

                Membresia nueva;

                if (cmbTipo.getValue().equals("Basica")) {

                    nueva = new MembresiaBasica(
                            codigo,
                            fecha,
                            duracion,
                            socio,
                            cantidad
                    );

                } else {

                    nueva = new MembresiaPremium(
                            codigo,
                            fecha,
                            duracion,
                            socio,
                            cantidad
                    );
                }

                nueva.setEstado(cmbEstado.getValue());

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

    // CANCELAR
    @FXML
    public void cancelar() {
        cerrarVentana();
    }

    // CERRAR VENTANA
    private void cerrarVentana() {

        Stage ventana = (Stage) txtCodigo
                .getScene()
                .getWindow();

        ventana.close();
    }

    // MOSTRAR MENSAJES
    private void mostrarMensaje(String mensaje) {

        Alert alerta = new Alert(
                Alert.AlertType.INFORMATION
        );

        alerta.setTitle("FitControl");
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}

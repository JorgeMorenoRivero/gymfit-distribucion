package es.jorge.gymfit;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AltaSocioController {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private static final List<String> PROVINCIAS = List.of(
            "Álava", "Albacete", "Alicante", "Almería", "Asturias", "Ávila", "Badajoz", "Barcelona",
            "Burgos", "Cáceres", "Cádiz", "Cantabria", "Castellón", "Ceuta", "Ciudad Real", "Córdoba",
            "Cuenca", "Girona", "Granada", "Guadalajara", "Gipuzkoa", "Huelva", "Huesca", "Illes Balears",
            "Jaén", "A Coruña", "La Rioja", "Las Palmas", "León", "Lleida", "Lugo", "Madrid", "Málaga",
            "Melilla", "Murcia", "Navarra", "Ourense", "Palencia", "Pontevedra", "Salamanca",
            "Santa Cruz de Tenerife", "Segovia", "Sevilla", "Soria", "Tarragona", "Teruel", "Toledo",
            "Valencia", "Valladolid", "Bizkaia", "Zamora", "Zaragoza");

    @FXML private BorderPane raiz;
    @FXML private ToolBar barraHerramientas;
    @FXML private CheckMenuItem menuVerHerramientas;
    @FXML private CheckMenuItem menuVerLista;
    @FXML private VBox panelLista;

    @FXML private HBox avisoCaja;
    @FXML private Label avisoIcono;
    @FXML private Label avisoTitulo;
    @FXML private Label avisoTexto;

    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido1;
    @FXML private TextField txtApellido2;
    @FXML private DatePicker dpNacimiento;
    @FXML private ToggleGroup grupoSexo;
    @FXML private ComboBox<String> cbProvincia;
    @FXML private ToggleGroup grupoCuota;
    @FXML private FlowPane panelClases;
    @FXML private TextField txtIban;

    @FXML private Label lblTituloLista;
    @FXML private TextField txtBuscar;
    @FXML private TableView<Socio> tablaSocios;
    @FXML private TableColumn<Socio, String> colNombre;
    @FXML private TableColumn<Socio, String> colNacimiento;
    @FXML private TableColumn<Socio, String> colProvincia;
    @FXML private TableColumn<Socio, String> colCuota;
    @FXML private TableColumn<Socio, String> colClases;
    @FXML private Label lblEstado;

    private final ObservableList<Socio> socios = FXCollections.observableArrayList();

    /** Datos de un socio (solo lo que necesita la pantalla). */
    public record Socio(String nombre, String apellidos, LocalDate nacimiento,
                        String provincia, String cuota, String clases) {
        String nombreCompleto() { return nombre + " " + apellidos; }
    }

    @FXML
    private void initialize() {
        cbProvincia.getItems().setAll(PROVINCIAS.stream().sorted().toList());

        // Fecha siempre en formato español dd/mm/aaaa, también al escribirla a mano
        dpNacimiento.setConverter(new StringConverter<>() {
            @Override public String toString(LocalDate fecha) {
                return fecha == null ? "" : FORMATO_FECHA.format(fecha);
            }
            @Override public LocalDate fromString(String texto) {
                if (texto == null || texto.isBlank()) return null;
                try {
                    return LocalDate.parse(texto.trim(), FORMATO_FECHA);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });

        // Tabla
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nombreCompleto()));
        colNacimiento.setCellValueFactory(c -> new SimpleStringProperty(FORMATO_FECHA.format(c.getValue().nacimiento())));
        colProvincia.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().provincia()));
        colCuota.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().cuota()));
        colClases.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().clases()));

        socios.addAll(
                new Socio("Ana", "Martín López", LocalDate.of(1999, 3, 12), "Sevilla", "Plus", "Yoga, Pilates"),
                new Socio("Luis", "Pérez Romero", LocalDate.of(2001, 7, 21), "Sevilla", "Joven", "Crossfit"),
                new Socio("Marta", "Sánchez Gil", LocalDate.of(1988, 11, 30), "Cádiz", "Premium", "Spinning"),
                new Socio("José", "Navarro Ruiz", LocalDate.of(2005, 2, 2), "Huelva", "Joven", "Boxeo, Natación"));

        FilteredList<Socio> filtrados = new FilteredList<>(socios, s -> true);
        txtBuscar.textProperty().addListener((obs, viejo, nuevo) -> {
            String filtro = nuevo == null ? "" : nuevo.trim().toLowerCase();
            filtrados.setPredicate(s -> filtro.isEmpty() || s.nombreCompleto().toLowerCase().contains(filtro));
        });
        tablaSocios.setItems(filtrados);
        socios.addListener((javafx.collections.ListChangeListener<Socio>) c -> actualizarTituloLista());
        actualizarTituloLista();

        // Menú Ver
        barraHerramientas.managedProperty().bind(menuVerHerramientas.selectedProperty());
        barraHerramientas.visibleProperty().bind(menuVerHerramientas.selectedProperty());
        panelLista.managedProperty().bind(menuVerLista.selectedProperty());
        panelLista.visibleProperty().bind(menuVerLista.selectedProperty());

        // Al corregir un campo se le quita el borde rojo
        for (Control c : List.of(txtNombre, txtApellido1, dpNacimiento, cbProvincia, txtIban)) {
            c.focusedProperty().addListener((o, a, enfocado) -> {
                if (!enfocado) c.getStyleClass().remove("campo-error");
            });
        }

        Platform.runLater(() -> txtNombre.requestFocus());
    }

    private void actualizarTituloLista() {
        lblTituloLista.setText("Socios registrados (" + socios.size() + ")");
    }

    // ================= Acciones =================

    @FXML
    private void guardarSocio(ActionEvent e) {
        limpiarErrores();
        String iban = txtIban.getText().replace(" ", "").toUpperCase();
        LocalDate nacimiento = dpNacimiento.getValue();
        String fechaEscrita = dpNacimiento.getEditor().getText();
        if (nacimiento == null && !fechaEscrita.isBlank()) {
            nacimiento = dpNacimiento.getConverter().fromString(fechaEscrita);
        }

        if (txtNombre.getText().isBlank()) {
            marcarError(txtNombre, "Falta el nombre del socio.",
                    "Escribe el nombre en el primer campo del formulario.");
            return;
        }
        if (txtApellido1.getText().isBlank()) {
            marcarError(txtApellido1, "Falta el primer apellido.",
                    "Escríbelo en el campo «Primer apellido». El segundo es opcional.");
            return;
        }
        if (nacimiento == null) {
            marcarError(dpNacimiento, "La fecha de nacimiento no es válida.",
                    "Elígela en el calendario o escríbela como dd/mm/aaaa, por ejemplo 14/05/2003.");
            return;
        }
        if (nacimiento.isAfter(LocalDate.now())) {
            marcarError(dpNacimiento, "La fecha de nacimiento es posterior a hoy.",
                    "Revisa el año: tiene que ser una fecha pasada, por ejemplo 14/05/2003.");
            return;
        }
        if (cbProvincia.getValue() == null) {
            marcarError(cbProvincia, "Falta la provincia.",
                    "Ábrela y elige una de la lista. Puedes teclear la primera letra para ir más rápido.");
            return;
        }
        if (grupoCuota.getSelectedToggle() == null) {
            mostrarAviso(true, "Falta el tipo de cuota.", "Marca una de las cinco opciones de «Tipo de cuota».");
            return;
        }
        if (!iban.isEmpty() && !iban.matches("ES\\d{22}")) {
            marcarError(txtIban, "El IBAN no tiene el formato correcto.",
                    "Debe empezar por ES y llevar 22 números, por ejemplo ES91 2100 0418 4502 0005 1332. Si no lo tienes ahora, déjalo vacío.");
            return;
        }

        String cuota = ((RadioButton) grupoCuota.getSelectedToggle()).getText().split(" ")[0];
        if (cuota.equals("Joven") && Period.between(nacimiento, LocalDate.now()).getYears() > 25) {
            mostrarAviso(true, "La cuota Joven es solo hasta los 25 años.",
                    "Según la fecha de nacimiento, el socio tiene más edad. Elige otra cuota o revisa la fecha.");
            return;
        }

        String clases = panelClases.getChildren().stream()
                .filter(n -> n instanceof CheckBox cb && cb.isSelected())
                .map(n -> ((CheckBox) n).getText())
                .collect(Collectors.joining(", "));
        String apellidos = (txtApellido1.getText().trim() + " " + txtApellido2.getText().trim()).trim();

        Socio nuevo = new Socio(txtNombre.getText().trim(), apellidos, nacimiento,
                cbProvincia.getValue(), cuota, clases.isEmpty() ? "—" : clases);
        socios.add(nuevo);
        tablaSocios.getSelectionModel().select(nuevo);
        tablaSocios.scrollTo(nuevo);

        reiniciarFormulario();
        mostrarAviso(false, nuevo.nombreCompleto() + " se ha dado de alta correctamente.",
                "Ya aparece en la lista de socios. Puedes empezar otra alta.");
        lblEstado.setText("Socio guardado: " + nuevo.nombreCompleto());
    }

    @FXML
    private void nuevoSocio(ActionEvent e) {
        if (formularioTieneDatos() && !confirmar("¿Empezar un alta nueva?",
                "Lo que has escrito en el formulario se perderá.", "Empezar de nuevo")) {
            return;
        }
        reiniciarFormulario();
        ocultarAviso();
    }

    @FXML
    private void vaciarFormulario(ActionEvent e) {
        if (!formularioTieneDatos()) return;
        if (confirmar("¿Vaciar el formulario?",
                "Se borrará todo lo que has escrito en esta alta. Los socios ya guardados no se tocan.",
                "Vaciar formulario")) {
            reiniciarFormulario();
            ocultarAviso();
            lblEstado.setText("Formulario vaciado");
        }
    }

    @FXML
    private void cancelar(ActionEvent e) {
        nuevoSocio(e);
    }

    @FXML
    private void darDeBaja(ActionEvent e) {
        Socio s = tablaSocios.getSelectionModel().getSelectedItem();
        if (s == null) {
            mostrarAviso(true, "No hay ningún socio seleccionado.",
                    "Haz clic en un socio de la lista y vuelve a elegir «Dar de baja».");
            return;
        }
        if (confirmar("¿Dar de baja a " + s.nombreCompleto() + "?",
                "Dejará de aparecer en la lista y no se le cobrarán más cuotas.", "Dar de baja")) {
            socios.remove(s);
            lblEstado.setText("Baja registrada: " + s.nombreCompleto());
        }
    }

    @FXML
    private void enfocarBusqueda(ActionEvent e) {
        txtBuscar.requestFocus();
    }

    @FXML
    private void mostrarAtajos(ActionEvent e) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Atajos de teclado");
        a.setHeaderText("Atajos de teclado");
        a.setContentText("""
                Ctrl+N  Nuevo socio
                Ctrl+S  Guardar socio
                Ctrl+F  Buscar socio
                Ctrl+E  Editar ficha
                Ctrl+R  Renovar cuota
                Ctrl+P  Imprimir ficha
                Ctrl+Q  Salir
                F1      Manual de uso""");
        a.initOwner(raiz.getScene().getWindow());
        a.showAndWait();
    }

    @FXML
    private void noDisponible(ActionEvent e) {
        String opcion = e.getSource() instanceof MenuItem mi ? mi.getText()
                : e.getSource() instanceof Button b ? b.getText() : "Esta opción";
        lblEstado.setText("«" + opcion.replace("…", "") + "» no está incluida en este prototipo");
    }

    @FXML
    private void salir(ActionEvent e) {
        Platform.exit();
    }

    // ================= Ayudantes =================

    private boolean confirmar(String titulo, String texto, String textoBotonSi) {
        ButtonType si = new ButtonType(textoBotonSi, ButtonBar.ButtonData.OK_DONE);
        ButtonType no = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, texto, no, si);
        a.setTitle("Confirmar");
        a.setHeaderText(titulo);
        a.initOwner(raiz.getScene().getWindow());
        // El botón por defecto es Cancelar, para que un Enter despistado no borre nada
        ((Button) a.getDialogPane().lookupButton(si)).setDefaultButton(false);
        ((Button) a.getDialogPane().lookupButton(no)).setDefaultButton(true);
        Optional<ButtonType> r = a.showAndWait();
        return r.isPresent() && r.get() == si;
    }

    private void marcarError(Control campo, String titulo, String solucion) {
        if (!campo.getStyleClass().contains("campo-error")) campo.getStyleClass().add("campo-error");
        mostrarAviso(true, titulo, solucion);
        campo.requestFocus();
    }

    private void mostrarAviso(boolean esError, String titulo, String texto) {
        avisoCaja.getStyleClass().removeAll("aviso-error", "aviso-ok");
        avisoCaja.getStyleClass().add(esError ? "aviso-error" : "aviso-ok");
        avisoIcono.setText(esError ? "!" : "✓");
        avisoTitulo.setText(titulo);
        avisoTexto.setText(texto);
        avisoCaja.setManaged(true);
        avisoCaja.setVisible(true);
        lblEstado.setText(esError ? "No se ha guardado: " + titulo : titulo);
    }

    private void ocultarAviso() {
        avisoCaja.setManaged(false);
        avisoCaja.setVisible(false);
    }

    private void limpiarErrores() {
        for (Node n : List.of(txtNombre, txtApellido1, dpNacimiento, cbProvincia, txtIban)) {
            n.getStyleClass().remove("campo-error");
        }
    }

    private boolean formularioTieneDatos() {
        return !txtNombre.getText().isBlank() || !txtApellido1.getText().isBlank()
                || !txtApellido2.getText().isBlank() || dpNacimiento.getValue() != null
                || !dpNacimiento.getEditor().getText().isBlank()
                || grupoSexo.getSelectedToggle() != null || cbProvincia.getValue() != null
                || grupoCuota.getSelectedToggle() != null || !txtIban.getText().isBlank()
                || panelClases.getChildren().stream().anyMatch(n -> n instanceof CheckBox cb && cb.isSelected());
    }

    private void reiniciarFormulario() {
        limpiarErrores();
        txtNombre.clear();
        txtApellido1.clear();
        txtApellido2.clear();
        dpNacimiento.setValue(null);
        dpNacimiento.getEditor().clear();
        grupoSexo.selectToggle(null);
        cbProvincia.getSelectionModel().clearSelection();
        cbProvincia.setValue(null);
        grupoCuota.selectToggle(null);
        panelClases.getChildren().forEach(n -> { if (n instanceof CheckBox cb) cb.setSelected(false); });
        txtIban.clear();
        txtNombre.requestFocus();
    }
}

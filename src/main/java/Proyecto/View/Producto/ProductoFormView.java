package Proyecto.View.Producto;

import Proyecto.Model.Categoria;
import Proyecto.Model.Producto;
import Proyecto.services.CategoriaServices;
import Proyecto.services.ProductoServices;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

public class ProductoFormView {

    private static final Pattern FORMATO_PRECIO = Pattern.compile("\\d*(?:,\\d{0,2})?");

    private TextField txtNombre;
    private TextArea txtDescripcion;
    private ComboBox<Categoria> cbCategoria;
    private TextField txtPrecioCompra;
    private TextField txtPrecioVenta;
    private TextField txtStock;
    private TextField txtImagen;
    private Button btnGuardar;
    private Button btnCancelar;

    private final ProductoServices productoServices;
    private final CategoriaServices categoriaServices;
    private final boolean editando;
    private final Integer idProducto;
    private boolean guardadoExitoso = false;
    private int stockOriginal;

    private Stage dialogStage;

    // ── Constructores ────────────────────────────────────────────────────────
    /** Nuevo producto */
    public ProductoFormView(Window owner) {
        this.productoServices = new ProductoServices();
        this.categoriaServices = new CategoriaServices();
        this.editando = false;
        this.idProducto = null;
        build(owner, "Nuevo Producto");
    }

    /** Editar producto existente */
    public ProductoFormView(Window owner, int idProducto) {
        this.productoServices = new ProductoServices();
        this.categoriaServices = new CategoriaServices();
        this.editando = true;
        this.idProducto = idProducto;
        build(owner, "Editar Producto");
        cargarDatosProducto();
    }

    // ── Construcción de la interfaz ──────────────────────────────────────────
    private void build(Window owner, String titulo) {
        dialogStage = new Stage();
        dialogStage.setTitle(titulo);
        dialogStage.setResizable(false);
        dialogStage.initModality(Modality.WINDOW_MODAL);
        dialogStage.initOwner(owner);

        GridPane grid = new GridPane();
        grid.setBackground(new Background(new BackgroundFill(Color.WHITE, null, null)));
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setPadding(new Insets(25));

        // Columnas
        ColumnConstraints col0 = new ColumnConstraints(160);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(col0, col1);

        int fila = 0;

        // Título
        Label lblTitulo = new Label(editando ? "EDITAR PRODUCTO" : "NUEVO PRODUCTO");
        lblTitulo.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        lblTitulo.setTextFill(Color.web("#0A1933"));
        GridPane.setColumnSpan(lblTitulo, 2);
        GridPane.setHalignment(lblTitulo, HPos.CENTER);
        grid.add(lblTitulo, 0, fila++);

        // Separador
        Separator sep = new Separator();
        GridPane.setColumnSpan(sep, 2);
        grid.add(sep, 0, fila++);

        // Nombre
        txtNombre = campoTexto();
        grid.add(etiqueta("Nombre del Producto:"), 0, fila);
        grid.add(txtNombre, 1, fila++);

        // Categoría
        cbCategoria = new ComboBox<>();
        cbCategoria.setMaxWidth(Double.MAX_VALUE);
        cbCategoria.setStyle("-fx-font-size: 12px;");
        cargarCategorias();
        grid.add(etiqueta("Categoría:"), 0, fila);
        grid.add(cbCategoria, 1, fila++);

        // Descripción
        txtDescripcion = new TextArea();
        txtDescripcion.setPrefRowCount(3);
        txtDescripcion.setWrapText(true);
        txtDescripcion.setFont(Font.font("Arial", 12));
        txtDescripcion.setStyle(
                "-fx-border-color: #B4B4B4; -fx-border-width: 1; -fx-padding: 6;");
        grid.add(etiqueta("Descripción:"), 0, fila);
        grid.add(new ScrollPane(txtDescripcion) {
            {
                setPrefHeight(80);
                setFitToWidth(true);
            }
        }, 1, fila++);

        // Precio Compra
        txtPrecioCompra = campoTexto();
        configurarCampoPrecio(txtPrecioCompra);
        grid.add(etiqueta("Precio de Compra:"), 0, fila);
        grid.add(txtPrecioCompra, 1, fila++);

        // Precio Venta
        txtPrecioVenta = campoTexto();
        configurarCampoPrecio(txtPrecioVenta);
        grid.add(etiqueta("Precio de Venta:"), 0, fila);
        grid.add(txtPrecioVenta, 1, fila++);

        // Stock
        txtStock = campoTexto();
        grid.add(etiqueta(editando ? "Stock Actual:" : "Stock Inicial:"), 0, fila);
        grid.add(txtStock, 1, fila++);

        txtImagen = campoTexto();
        txtImagen.setEditable(false);
        Button btnImagen = boton("SELECCIONAR", "#646464");
        btnImagen.setPrefWidth(130);
        btnImagen.setOnAction(e -> seleccionarImagen());
        HBox imagenBox = new HBox(8, txtImagen, btnImagen);
        HBox.setHgrow(txtImagen, Priority.ALWAYS);
        grid.add(etiqueta("Imagen:"), 0, fila);
        grid.add(imagenBox, 1, fila++);

        // Botones
        btnGuardar = boton(editando ? "ACTUALIZAR" : "GUARDAR", "#00C8FF");
        btnGuardar.setOnAction(e -> guardarProducto());

        btnCancelar = boton("CANCELAR", "#646464");
        btnCancelar.setOnAction(e -> dialogStage.close());

        HBox btnBox = new HBox(20, btnGuardar, btnCancelar);
        btnBox.setAlignment(Pos.CENTER);
        GridPane.setColumnSpan(btnBox, 2);
        grid.add(btnBox, 0, fila);

        Scene scene = new Scene(grid, 500, 640);
        dialogStage.setScene(scene);
        dialogStage.showAndWait();
    }

    // ── Datos ────────────────────────────────────────────────────────────────
    private void cargarCategorias() {
        cbCategoria.getItems().clear();
        List<Categoria> lista = categoriaServices.obtenerTodasLasCategorias();
        if (lista.isEmpty()) {
            cbCategoria.getItems().add(new Categoria(1, "General", "Categoría general"));
        } else {
            cbCategoria.getItems().addAll(lista);
        }
        cbCategoria.getSelectionModel().selectFirst();
    }

    private void cargarDatosProducto() {
        if (idProducto == null)
            return;
        Producto p = productoServices.obtenerProducto(idProducto);
        if (p == null)
            return;

        txtNombre.setText(p.getNombre());
        txtDescripcion.setText(p.getDescripcion());
        txtPrecioCompra.setText(String.format(Locale.ROOT, "%.2f", p.getPrecioCompra()).replace('.', ','));
        txtPrecioVenta.setText(String.format(Locale.ROOT, "%.2f", p.getPrecioVenta()).replace('.', ','));
        txtStock.setText(String.valueOf(p.getCantidad()));
        stockOriginal = p.getCantidad();
        txtImagen.setText(p.getImagenUrl());

        if (p.getCategoria() != null) {
            cbCategoria.getItems().stream()
                    .filter(c -> c.getId() == p.getCategoria().getId())
                    .findFirst()
                    .ifPresent(c -> cbCategoria.getSelectionModel().select(c));
        }
    }

    // ── Guardar ──────────────────────────────────────────────────────────────
    private void guardarProducto() {
        if (!validarCampos())
            return;

        String nombre = txtNombre.getText().trim();
        String descripcion = txtDescripcion.getText().trim();
        Categoria categoria = cbCategoria.getSelectionModel().getSelectedItem();
        double precioCompra = leerPrecio(txtPrecioCompra);
        double precioVenta = leerPrecio(txtPrecioVenta);
        int stock = Integer.parseInt(txtStock.getText().trim());

        String motivoAjuste = null;
        if (editando && stock != stockOriginal) {
            TextInputDialog dialogoMotivo = new TextInputDialog();
            dialogoMotivo.setTitle("Ajuste de inventario");
            dialogoMotivo.setHeaderText("El stock cambiará de " + stockOriginal + " a " + stock + " unidades.");
            dialogoMotivo.setContentText("Motivo del ajuste:");
            Optional<String> resultado = dialogoMotivo.showAndWait();
            if (resultado.isEmpty()) {
                return;
            }
            motivoAjuste = resultado.get().trim();
            if (motivoAjuste.isEmpty()) {
                error("El motivo del ajuste de stock es obligatorio");
                return;
            }
        }

        boolean ok = editando
                ? productoServices.actualizarProducto(idProducto, categoria.getId(), nombre, descripcion,
                        precioCompra, precioVenta, stock,
                        txtImagen.getText(), motivoAjuste)
                : productoServices.crearProducto(categoria.getId(), nombre, descripcion, precioCompra, precioVenta,
                        stock, txtImagen.getText());

        if (ok) {
            guardadoExitoso = true;
            info(editando ? "Producto actualizado exitosamente" : "Producto creado exitosamente");
            dialogStage.close();
        } else {
            error("Error al " + (editando ? "actualizar" : "crear") + " el producto");
        }

    }

    private void seleccionarImagen() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Seleccionar imagen del producto");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                "Imágenes", "*.png", "*.jpg", "*.jpeg", "*.gif"));
        File archivo = chooser.showOpenDialog(dialogStage);
        if (archivo != null) {
            try {
                Path carpetaImagenes = Path.of("assets", "img", "products");
                Files.createDirectories(carpetaImagenes);

                String extension = obtenerExtension(archivo.getName());
                String nombreDestino = UUID.randomUUID() + extension;
                Path destino = carpetaImagenes.resolve(nombreDestino);
                Files.copy(archivo.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
                txtImagen.setText(Path.of("assets", "img", "products", nombreDestino).toString());
            } catch (IOException ex) {
                error("No se pudo copiar la imagen del producto: " + ex.getMessage());
            }
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        int punto = nombreArchivo.lastIndexOf('.');
        return punto >= 0 ? nombreArchivo.substring(punto).toLowerCase() : ".png";
    }

    // ── Validación ───────────────────────────────────────────────────────────
    private boolean validarCampos() {
        if (txtNombre.getText().trim().isEmpty()) {
            return err("El nombre del producto es requerido", txtNombre);
        }
        try {
            double pc = leerPrecio(txtPrecioCompra);
            if (pc <= 0)
                return err("El precio de compra debe ser mayor a 0", txtPrecioCompra);
        } catch (NumberFormatException e) {
            return err("Ingrese un precio de compra válido", txtPrecioCompra);
        }
        try {
            double pv = leerPrecio(txtPrecioVenta);
            if (pv <= 0)
                return err("El precio de venta debe ser mayor a 0", txtPrecioVenta);
            double pc = leerPrecio(txtPrecioCompra);
            if (pv < pc)
                return err("El precio de venta no puede ser menor al de compra", txtPrecioVenta);
        } catch (NumberFormatException e) {
            return err("Ingrese un precio de venta válido", txtPrecioVenta);
        }
        try {
            int s = Integer.parseInt(txtStock.getText().trim());
            if (s < 0)
                return err("El stock no puede ser negativo", txtStock);
        } catch (NumberFormatException e) {
            return err("Ingrese un stock válido", txtStock);
        }
        return true;
    }

    private boolean err(String msg, Control foco) {
        error(msg);
        foco.requestFocus();
        return false;
    }

    // ── Helpers visuales ─────────────────────────────────────────────────────
    private Label etiqueta(String texto) {
        Label l = new Label(texto);
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        l.setTextFill(Color.web("#323232"));
        return l;
    }

    private TextField campoTexto() {
        TextField tf = new TextField();
        tf.setFont(Font.font("Arial", 12));
        tf.setStyle(
                "-fx-border-color: #B4B4B4; -fx-border-width: 1; -fx-padding: 8;");
        return tf;
    }

    private void configurarCampoPrecio(TextField campo) {
        campo.setPromptText("Ej. 350.000,50");
        campo.setTextFormatter(new TextFormatter<String>(change -> {
            if (!change.isContentChange()) {
                return change;
            }

            String textoVisible = change.getControlNewText();
            int posicionCursor = Math.max(0, Math.min(change.getCaretPosition(), textoVisible.length()));
            int caracteresAntesCursor = textoVisible.substring(0, posicionCursor).replace(".", "").length();
            String valorSinAgrupadores = textoVisible.replace(".", "");
            if (!FORMATO_PRECIO.matcher(valorSinAgrupadores).matches()) {
                return null;
            }

            String textoFormateado = agruparMiles(valorSinAgrupadores);
            change.setRange(0, change.getControlText().length());
            change.setText(textoFormateado);
            int cursorFormateado = posicionCursor(textoFormateado, caracteresAntesCursor);
            change.setCaretPosition(cursorFormateado);
            change.setAnchor(cursorFormateado);
            return change;
        }));
    }

    private double leerPrecio(TextField campo) {
        return Double.parseDouble(campo.getText().trim().replace(".", "").replace(',', '.'));
    }

    private String agruparMiles(String valor) {
        int separadorDecimal = valor.indexOf(',');
        String entero = separadorDecimal < 0 ? valor : valor.substring(0, separadorDecimal);
        String decimales = separadorDecimal < 0 ? "" : valor.substring(separadorDecimal);
        return entero.replaceAll("\\B(?=(\\d{3})+(?!\\d))", ".") + decimales;
    }

    private int posicionCursor(String texto, int caracteresAntesCursor) {
        if (caracteresAntesCursor <= 0) {
            return 0;
        }

        int caracteresContados = 0;
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) != '.') {
                caracteresContados++;
                if (caracteresContados == caracteresAntesCursor) {
                    return i + 1;
                }
            }
        }
        return texto.length();
    }

    private Button boton(String texto, String color) {
        Button b = new Button(texto);
        b.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        b.setTextFill(Color.WHITE);
        b.setPrefSize(130, 40);
        b.setStyle("-fx-background-color: " + color + "; -fx-border-width: 0; -fx-cursor: hand;");
        return b;
    }

    private void info(String msg) {
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait();
    }

    private void error(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Error de validación");
        a.showAndWait();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}
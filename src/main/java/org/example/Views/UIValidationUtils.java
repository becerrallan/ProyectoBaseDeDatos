package org.example.Views;

import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Locale;
import java.util.function.BooleanSupplier;

public final class UIValidationUtils {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DecimalFormat MONEY_FORMAT;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(new Locale("es", "EC"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        MONEY_FORMAT = new DecimalFormat("#,##0.00", symbols);
    }

    private UIValidationUtils() {}

    public static void ejemplo(TextField field, String text) {
        field.setPromptText(text);
    }

    public static void limitarTexto(TextField field, int maximo) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().length() <= maximo ? change : null));
    }

    public static void soloEnteros(TextField field, int maximoDigitos) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0," + maximoDigitos + "}") ? change : null));
    }

    public static void soloDecimales(TextField field, int enteros, int decimales) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0," + enteros + "}([.,]\\d{0," + decimales + "})?") ? change : null));
    }

    public static void telefono(TextField field) {
        field.setTextFormatter(new TextFormatter<String>(change ->
                change.getControlNewText().matches("\\d{0,15}") ? change : null));
    }

    public static void soloLetras(TextField field, int maximo) {
        field.setTextFormatter(new TextFormatter<String>(change -> {
            String text = change.getControlNewText();
            return text.length() <= maximo && text.matches("[\\p{L} .'-]*") ? change : null;
        }));
    }

    @SafeVarargs
    public static void desactivarSiIncompleto(Button button, ObservableValue<?>... values) {
        button.disableProperty().bind(Bindings.createBooleanBinding(
                () -> Arrays.stream(values).anyMatch(UIValidationUtils::estaVacio), values));
    }

    @SafeVarargs
    public static void desactivarSiInvalido(Button button, BooleanSupplier formularioValido,
                                            ObservableValue<?>... values) {
        button.disableProperty().bind(Bindings.createBooleanBinding(
                () -> !formularioValido.getAsBoolean(), values));
    }

    private static boolean estaVacio(ObservableValue<?> value) {
        Object content = value.getValue();
        return content == null || (content instanceof String text && text.trim().isEmpty());
    }

    public static boolean nombreValido(String value) {
        return value != null && !value.isBlank() && value.matches("[\\p{L} .'-]+");
    }

    public static boolean emailValido(String value) {
        return value == null || value.isBlank()
                || value.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    public static boolean telefonoValido(String value) {
        return value == null || value.isBlank() || value.matches("\\d{7,15}");
    }

    public static boolean identificadorValido(String value, int minimo, int maximo) {
        return value != null && value.matches("[A-Za-z0-9_-]{" + minimo + "," + maximo + "}");
    }

    public static boolean documentoNumericoValido(String value, int minimo, int maximo) {
        return value != null && value.matches("\\d{" + minimo + "," + maximo + "}");
    }

    public static boolean textoValido(String value, int minimo, int maximo) {
        return value != null && value.trim().length() >= minimo && value.trim().length() <= maximo;
    }

    public static boolean urlValida(String value) {
        return value == null || value.isBlank() || value.matches("(?i)^https?://\\S+$");
    }

    public static BigDecimal decimalPositivo(String value) {
        try {
            BigDecimal result = new BigDecimal(value.trim().replace(',', '.'));
            return result.signum() > 0 ? result : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static Integer enteroEnRango(String value, int minimo, int maximo) {
        try {
            int result = Integer.parseInt(value.trim());
            return result >= minimo && result <= maximo ? result : null;
        } catch (Exception ignored) {
            return null;
        }
    }

    public static boolean fechasEnOrden(LocalDate... dates) {
        LocalDate previous = null;
        for (LocalDate date : dates) {
            if (date == null) continue;
            if (previous != null && date.isBefore(previous)) return false;
            previous = date;
        }
        return true;
    }

    public static String formatearMoneda(Object value) {
        if (value == null) return "";
        try {
            return "$" + MONEY_FORMAT.format(new BigDecimal(value.toString()));
        } catch (NumberFormatException ignored) {
            return value.toString();
        }
    }

    public static String formatearFecha(Object value) {
        if (value == null) return "";
        if (value instanceof LocalDate date) return DATE_FORMAT.format(date);
        if (value instanceof LocalDateTime dateTime) return DATE_FORMAT.format(dateTime.toLocalDate());
        if (value instanceof java.sql.Date sqlDate) return DATE_FORMAT.format(sqlDate.toLocalDate());
        if (value instanceof java.sql.Timestamp timestamp) return DATE_FORMAT.format(timestamp.toLocalDateTime().toLocalDate());
        return value.toString();
    }

    public static void advertencia(String message) { mostrar(Alert.AlertType.WARNING, "Revise los datos", message); }
    public static void exito(String message) { mostrar(Alert.AlertType.INFORMATION, "Operación exitosa", message); }
    public static void error(String message) { mostrar(Alert.AlertType.ERROR, "No se pudo completar", message); }

    public static boolean confirmarEliminacion(String description) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Esta acción eliminará " + description + " y no se puede deshacer. ¿Desea continuar?",
                ButtonType.YES, ButtonType.NO);
        alert.setTitle("Confirmar eliminación");
        alert.setHeaderText("Advertencia");
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private static void mostrar(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type, message, ButtonType.OK);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.showAndWait();
    }
}

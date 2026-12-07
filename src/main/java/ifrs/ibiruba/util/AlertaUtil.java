package ifrs.ibiruba.util;

import java.io.InputStream;
import java.net.URL;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.Window;

public class AlertaUtil {

    private static final String CAMINHO_CSS = "/view/style.css";
    private static final String CAMINHO_ICONE = "/view/icone.png";

    private AlertaUtil() {
    }

    public static void sucesso(Window owner, String titulo, String mensagem) {
        exibir(Alert.AlertType.INFORMATION, owner, "Operação Concluída", titulo, mensagem, "alerta-sucesso");
    }

    public static void aviso(Window owner, String titulo, String mensagem) {
        exibir(Alert.AlertType.WARNING, owner, "Atenção", titulo, mensagem, "alerta-aviso");
    }

    public static void erro(Window owner, String titulo, String mensagem) {
        exibir(Alert.AlertType.ERROR, owner, "Erro na Operação", titulo, mensagem, "alerta-erro");
    }

    public static boolean confirmar(Window owner, String titulo, String mensagem) {
        Alert alert = criarAlertaBase(
                Alert.AlertType.CONFIRMATION, owner, "Confirmação", titulo, mensagem, "alerta-confirmacao");

        ButtonType btnConfirmar = new ButtonType("Confirmar", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(btnConfirmar, btnCancelar);

        Optional<ButtonType> resultado = alert.showAndWait();
        return resultado.isPresent() && resultado.get() == btnConfirmar;
    }

    private static void exibir(
            Alert.AlertType tipo, Window owner, String tituloJanela, String cabecalho, String mensagem, String classeCss) {
        Alert alert = criarAlertaBase(tipo, owner, tituloJanela, cabecalho, mensagem, classeCss);
        alert.showAndWait();
    }

    private static Alert criarAlertaBase(
            Alert.AlertType tipo, Window owner, String tituloJanela, String cabecalho, String mensagem, String classeCss) {
        Alert alert = new Alert(tipo);
        alert.setTitle(tituloJanela);
        alert.setHeaderText(cabecalho);
        alert.setContentText(mensagem);

        if (owner != null) {
            alert.initOwner(owner);
        }

        DialogPane dialogPane = alert.getDialogPane();
        URL cssUrl = AlertaUtil.class.getResource(CAMINHO_CSS);
        if (cssUrl != null) {
            dialogPane.getStylesheets().add(cssUrl.toExternalForm());
        }
        dialogPane.getStyleClass().addAll("alerta-custom", classeCss);

        if (dialogPane.lookup(".content.label") instanceof Label contentLabel) {
            contentLabel.setWrapText(true);
            contentLabel.setMaxWidth(420);
        }

        if (dialogPane.getScene() != null && dialogPane.getScene().getWindow() instanceof Stage alertStage) {
            aplicarIcone(alertStage);
        }

        return alert;
    }

    public static void aplicarIcone(Stage stage) {
        try (InputStream is = AlertaUtil.class.getResourceAsStream(CAMINHO_ICONE)) {
            if (is != null) {
                stage.getIcons().add(new Image(is));
            }
        } catch (Exception ignored) {
        }
    }
}
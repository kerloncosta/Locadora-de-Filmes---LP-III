package ifrs.ibiruba.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;

public class MainController {

    @FXML private TabPane tabPane;
    @FXML private Tab tabClientes;
    @FXML private Tab tabFilmes;
    @FXML private Tab tabLocacoes;

    @FXML private ClienteController clientesViewController;
    @FXML private FilmeController filmesViewController;
    @FXML private LocacaoController locacoesViewController;

    @FXML
    public void initialize() {
        tabPane.getSelectionModel().selectedItemProperty().addListener((obs, abaAntiga, abaNova) -> {
            if (abaNova == tabClientes && clientesViewController != null) {
                clientesViewController.atualizarDados();
            } else if (abaNova == tabFilmes && filmesViewController != null) {
                filmesViewController.atualizarDados();
            } else if (abaNova == tabLocacoes && locacoesViewController != null) {
                locacoesViewController.atualizarDados();
            }
        });
    }
}
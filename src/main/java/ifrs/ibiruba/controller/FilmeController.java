package ifrs.ibiruba.controller;

import ifrs.ibiruba.model.Filme;
import ifrs.ibiruba.service.FilmeService;
import ifrs.ibiruba.util.AlertaUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Window;

public class FilmeController {

    @FXML private TextField txtTitulo;
    @FXML private TextField txtGenero;
    @FXML private TextField txtDiretor;
    @FXML private TextField txtAno;
    @FXML private TextField txtValorDiaria;
    @FXML private TextField txtQuantidade;
    @FXML private TextField txtBusca;

    @FXML private Button btnSalvar;
    @FXML private Button btnNovo;
    @FXML private Button btnExcluir;
    @FXML private Label lblTotal;

    @FXML private TableView<Filme> tabelaFilmes;
    @FXML private TableColumn<Filme, Long> colId;
    @FXML private TableColumn<Filme, String> colTitulo;
    @FXML private TableColumn<Filme, String> colGenero;
    @FXML private TableColumn<Filme, String> colDiretor;
    @FXML private TableColumn<Filme, Integer> colAno;
    @FXML private TableColumn<Filme, String> colValorDiaria;
    @FXML private TableColumn<Filme, Integer> colQuantidade;

    private final FilmeService filmeService = new FilmeService();
    private final ObservableList<Filme> listaFilmes = FXCollections.observableArrayList();
    private Filme filmeSelecionado;

    @FXML
    public void initialize() {
        aplicarFiltroInteiro(txtAno, 4);
        aplicarFiltroInteiro(txtQuantidade, 4);
        aplicarFiltroDecimal(txtValorDiaria);

        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colTitulo.setCellValueFactory(new PropertyValueFactory<>("titulo"));
        colGenero.setCellValueFactory(new PropertyValueFactory<>("genero"));
        colDiretor.setCellValueFactory(new PropertyValueFactory<>("diretor"));
        colAno.setCellValueFactory(new PropertyValueFactory<>("anoLancamento"));
        colValorDiaria.setCellValueFactory(cellData -> {
            Double valor = cellData.getValue().getValorDiaria();
            String formatado = (valor != null) ? String.format("R$ %.2f", valor) : "";
            return new SimpleStringProperty(formatado);
        });
        colQuantidade.setCellValueFactory(new PropertyValueFactory<>("quantidadeDisponivel"));

        tabelaFilmes.setItems(listaFilmes);

        btnExcluir.disableProperty().bind(
                tabelaFilmes.getSelectionModel().selectedItemProperty().isNull()
        );

        tabelaFilmes.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            filmeSelecionado = novo;
            if (novo != null) {
                txtTitulo.setText(novo.getTitulo());
                txtGenero.setText(novo.getGenero());
                txtDiretor.setText(novo.getDiretor() != null ? novo.getDiretor() : "");
                txtAno.setText(novo.getAnoLancamento() != null ? String.valueOf(novo.getAnoLancamento()) : "");
                txtValorDiaria.setText(novo.getValorDiaria() != null
                        ? String.format("%.2f", novo.getValorDiaria()).replace('.', ',') : "");
                txtQuantidade.setText(novo.getQuantidadeDisponivel() != null
                        ? String.valueOf(novo.getQuantidadeDisponivel()) : "");
            }
        });

        colId.setSortType(TableColumn.SortType.ASCENDING);
        tabelaFilmes.getSortOrder().add(colId);

        txtBusca.textProperty().addListener((obs, antigo, novoTexto) -> {
            listaFilmes.setAll(filmeService.buscarPorFiltro(novoTexto));
            atualizarContador();
        });

        carregarTabela();
    }

    public void atualizarDados() {
        carregarTabela();
    }

    @FXML
    private void onSalvar() {
        try {
            boolean edicao = filmeSelecionado != null;
            Filme filme = new Filme();
            if (edicao) {
                filme.setId(filmeSelecionado.getId());
            }

            filme.setTitulo(txtTitulo.getText());
            filme.setGenero(txtGenero.getText());
            filme.setDiretor(txtDiretor.getText() != null ? txtDiretor.getText().trim() : null);

            String anoTexto = txtAno.getText().trim();
            filme.setAnoLancamento(anoTexto.isEmpty() ? null : Integer.parseInt(anoTexto));

            String valorTexto = txtValorDiaria.getText().trim().replace(',', '.');
            filme.setValorDiaria(valorTexto.isEmpty() ? null : Double.parseDouble(valorTexto));

            String qtdTexto = txtQuantidade.getText().trim();
            filme.setQuantidadeDisponivel(qtdTexto.isEmpty() ? null : Integer.parseInt(qtdTexto));

            filmeService.salvar(filme);
            limparFormulario();
            carregarTabela();

            AlertaUtil.sucesso(
                    getJanela(),
                    edicao ? "Filme atualizado" : "Filme cadastrado",
                    "Os dados do filme foram salvos com sucesso."
            );
        } catch (IllegalArgumentException e) {
            AlertaUtil.aviso(getJanela(), "Dados inválidos", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.erro(getJanela(), "Não foi possível salvar o filme", e.getMessage());
        }
    }

    @FXML
    private void onNovo() {
        limparFormulario();
    }

    @FXML
    private void onExcluir() {
        Filme selecionado = tabelaFilmes.getSelectionModel().getSelectedItem();
        if (selecionado == null) return;

        boolean confirmado = AlertaUtil.confirmar(
                getJanela(),
                "Excluir o filme \"" + selecionado.getTitulo() + "\"?",
                "Esta ação não poderá ser desfeita."
        );

        if (confirmado) {
            try {
                filmeService.excluir(selecionado.getId());
                limparFormulario();
                carregarTabela();
                AlertaUtil.sucesso(getJanela(), "Filme excluído", "O filme foi removido do catálogo.");
            } catch (Exception e) {
                AlertaUtil.erro(getJanela(), "Exclusão não permitida", e.getMessage());
            }
        }
    }

    private void carregarTabela() {
        listaFilmes.setAll(filmeService.buscarPorFiltro(txtBusca.getText()));
        atualizarContador();
        tabelaFilmes.sort();
    }

    private void limparFormulario() {
        tabelaFilmes.getSelectionModel().clearSelection();
        filmeSelecionado = null;
        txtTitulo.clear();
        txtGenero.clear();
        txtDiretor.clear();
        txtAno.clear();
        txtValorDiaria.clear();
        txtQuantidade.clear();
    }

    private void atualizarContador() {
        lblTotal.setText("Total de filmes: " + listaFilmes.size());
    }

    private Window getJanela() {
        return tabelaFilmes.getScene() != null ? tabelaFilmes.getScene().getWindow() : null;
    }

    private void aplicarFiltroInteiro(TextField campo, int maxDigitos) {
        campo.setTextFormatter(new TextFormatter<>(change -> {
            String novoTexto = change.getControlNewText();
            if (novoTexto.matches("\\d{0," + maxDigitos + "}")) {
                return change;
            }
            return null;
        }));
    }

    private void aplicarFiltroDecimal(TextField campo) {
        campo.setTextFormatter(new TextFormatter<>(change -> {
            String novoTexto = change.getControlNewText();
            if (novoTexto.matches("\\d{0,6}([.,]\\d{0,2})?")) {
                return change;
            }
            return null;
        }));
    }
}
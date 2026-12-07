package ifrs.ibiruba.controller;

import ifrs.ibiruba.model.Cliente;
import ifrs.ibiruba.model.Filme;
import ifrs.ibiruba.model.Locacao;
import ifrs.ibiruba.service.ClienteService;
import ifrs.ibiruba.service.FilmeService;
import ifrs.ibiruba.service.LocacaoService;
import ifrs.ibiruba.util.AlertaUtil;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class LocacaoController {

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private ComboBox<Filme> cbFilme;
    @FXML private Button btnAdicionarFilme;
    @FXML private DatePicker dpRetirada;
    @FXML private DatePicker dpDevolucaoPrevista;
    @FXML private ListView<Filme> lvFilmesSelecionados;
    @FXML private Button btnRemoverFilme;
    @FXML private Label lblValorPrevisto;
    @FXML private Button btnRegistrarLocacao;

    @FXML private DatePicker dpDevolucaoReal;
    @FXML private Button btnRegistrarDevolucao;
    @FXML private ComboBox<String> cbFiltroStatus;

    @FXML private TableView<Locacao> tabelaLocacoes;
    @FXML private TableColumn<Locacao, Long> colId;
    @FXML private TableColumn<Locacao, String> colCliente;
    @FXML private TableColumn<Locacao, String> colFilme;
    @FXML private TableColumn<Locacao, String> colDataRetirada;
    @FXML private TableColumn<Locacao, String> colDataPrevista;
    @FXML private TableColumn<Locacao, String> colDataReal;
    @FXML private TableColumn<Locacao, String> colValorTotal;
    @FXML private TableColumn<Locacao, String> colStatus;
    @FXML private Label lblTotal;

    private final ClienteService clienteService = new ClienteService();
    private final FilmeService filmeService = new FilmeService();
    private final LocacaoService locacaoService = new LocacaoService();

    private final ObservableList<Locacao> listaLocacoes = FXCollections.observableArrayList();
    private final ObservableList<Filme> filmesSelecionados = FXCollections.observableArrayList();
    private final DateTimeFormatter formatoData = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        dpRetirada.setValue(LocalDate.now());
        dpDevolucaoPrevista.setValue(LocalDate.now().plusDays(3));
        dpDevolucaoReal.setValue(LocalDate.now());

        cbFiltroStatus.setItems(FXCollections.observableArrayList("Todos", "Aberta", "Finalizada"));
        cbFiltroStatus.setValue("Todos");

        configurarColunas();
        tabelaLocacoes.setItems(listaLocacoes);
        lvFilmesSelecionados.setItems(filmesSelecionados);

        btnRemoverFilme.disableProperty().bind(
                lvFilmesSelecionados.getSelectionModel().selectedItemProperty().isNull()
        );

        btnRegistrarDevolucao.setDisable(true);
        tabelaLocacoes.getSelectionModel().selectedItemProperty().addListener((obs, antigo, novo) -> {
            boolean podeDevolver = (novo != null && "Aberta".equals(novo.getStatus()));
            btnRegistrarDevolucao.setDisable(!podeDevolver);
        });

        cbFiltroStatus.valueProperty().addListener((obs, antigo, novoStatus) -> carregarTabela());

        // Recalcula o valor previsto sempre que as datas mudarem
        dpRetirada.valueProperty().addListener((obs, a, b) -> recalcularValorPrevisto());
        dpDevolucaoPrevista.valueProperty().addListener((obs, a, b) -> recalcularValorPrevisto());

        colId.setSortType(TableColumn.SortType.ASCENDING);
        tabelaLocacoes.getSortOrder().add(colId);

        atualizarDados();
    }

    private void configurarColunas() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getCliente().getNome()));
        colFilme.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getFilme().getTitulo()));
        colDataRetirada.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarData(cell.getValue().getDataRetirada())));
        colDataPrevista.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarData(cell.getValue().getDataDevolucaoPrevista())));
        colDataReal.setCellValueFactory(cell ->
                new SimpleStringProperty(formatarData(cell.getValue().getDataDevolucaoReal())));
        colValorTotal.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("R$ %.2f", cell.getValue().getValorTotal())));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
    }

    public void atualizarDados() {
        Cliente clienteAtual = cbCliente.getValue();
        Filme filmeAtual = cbFilme.getValue();

        cbCliente.setItems(FXCollections.observableArrayList(clienteService.listarTodos()));
        cbFilme.setItems(FXCollections.observableArrayList(filmeService.listarDisponiveis()));

        if (clienteAtual != null) {
            cbCliente.getItems().stream()
                    .filter(c -> c.getId().equals(clienteAtual.getId()))
                    .findFirst()
                    .ifPresent(cbCliente::setValue);
        }
        if (filmeAtual != null) {
            cbFilme.getItems().stream()
                    .filter(f -> f.getId().equals(filmeAtual.getId()))
                    .findFirst()
                    .ifPresent(cbFilme::setValue);
        }

        recalcularValorPrevisto();
        carregarTabela();
    }

    @FXML
    private void onAdicionarFilme() {
        Filme selecionado = cbFilme.getValue();
        if (selecionado == null) {
            AlertaUtil.aviso(getJanela(), "Seleção necessária", "Selecione um filme para adicionar.");
            return;
        }

        long jaAdicionados = filmesSelecionados.stream()
                .filter(f -> f.getId().equals(selecionado.getId()))
                .count();

        if (jaAdicionados >= selecionado.getQuantidadeDisponivel()) {
            AlertaUtil.aviso(getJanela(), "Estoque insuficiente",
                    "Todas as cópias disponíveis de \"" + selecionado.getTitulo() + "\" já foram adicionadas.");
            return;
        }

        filmesSelecionados.add(selecionado);
        cbFilme.getSelectionModel().clearSelection();
        recalcularValorPrevisto();
    }

    @FXML
    private void onRemoverFilme() {
        Filme selecionado = lvFilmesSelecionados.getSelectionModel().getSelectedItem();
        if (selecionado != null) {
            filmesSelecionados.remove(selecionado);
            recalcularValorPrevisto();
        }
    }

    @FXML
    private void onRegistrarLocacao() {
        try {
            locacaoService.registrarLocacoes(
                    cbCliente.getValue(),
                    filmesSelecionados,
                    dpRetirada.getValue(),
                    dpDevolucaoPrevista.getValue()
            );

            cbCliente.getSelectionModel().clearSelection();
            cbFilme.getSelectionModel().clearSelection();
            filmesSelecionados.clear();
            dpRetirada.setValue(LocalDate.now());
            dpDevolucaoPrevista.setValue(LocalDate.now().plusDays(3));

            atualizarDados();
            AlertaUtil.sucesso(getJanela(), "Locação registrada", "Locação(ões) registrada(s) e estoque atualizado.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.aviso(getJanela(), "Dados inválidos", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.erro(getJanela(), "Erro ao registrar locação", e.getMessage());
        }
    }

    @FXML
    private void onRegistrarDevolucao() {
        Locacao selecionada = tabelaLocacoes.getSelectionModel().getSelectedItem();
        if (selecionada == null) return;

        try {
            LocalDate dataReal = dpDevolucaoReal.getValue();
            double valorFinal = locacaoService.calcularValorFinalComMulta(selecionada, dataReal);
            double diferenca = valorFinal - selecionada.getValorTotal();

            String linhaAjuste = diferenca < -0.009
                    ? String.format("Desconto (Entrega Antecipada): -R$ %.2f", Math.abs(diferenca))
                    : String.format("Multa por Atraso: R$ %.2f", Math.max(0.0, diferenca));

            String resumo = String.format(
                    "Cliente: %s\nFilme: %s\nValor Previsto: R$ %.2f\n%s\nTotal a Cobrar: R$ %.2f",
                    selecionada.getCliente().getNome(),
                    selecionada.getFilme().getTitulo(),
                    selecionada.getValorTotal(),
                    linhaAjuste,
                    valorFinal
            );

            boolean confirmado = AlertaUtil.confirmar(
                    getJanela(),
                    "Finalizar locação #" + selecionada.getId() + "?",
                    resumo
            );

            if (confirmado) {
                locacaoService.registrarDevolucao(selecionada, dataReal);
                atualizarDados();
                AlertaUtil.sucesso(
                        getJanela(),
                        "Devolução concluída",
                        "Devolução registrada e cópia devolvida ao estoque."
                );
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            AlertaUtil.aviso(getJanela(), "Dados inválidos", e.getMessage());
        } catch (Exception e) {
            AlertaUtil.erro(getJanela(), "Erro ao registrar devolução", e.getMessage());
        }
    }

    private void recalcularValorPrevisto() {
        try {
            double valor = locacaoService.calcularValorPrevistoLista(
                    filmesSelecionados,
                    dpRetirada.getValue(),
                    dpDevolucaoPrevista.getValue()
            );
            lblValorPrevisto.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
            lblValorPrevisto.setText(String.format("Valor Previsto Total: R$ %.2f", valor));
        } catch (IllegalArgumentException e) {
            lblValorPrevisto.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #dc2626;");
            lblValorPrevisto.setText(e.getMessage());
        }
    }

    private void carregarTabela() {
        listaLocacoes.setAll(locacaoService.filtrarPorStatus(cbFiltroStatus.getValue()));
        lblTotal.setText("Total de locações: " + listaLocacoes.size());
        tabelaLocacoes.sort();
    }

    private String formatarData(LocalDate data) {
        return (data != null) ? data.format(formatoData) : "-";
    }

    private Window getJanela() {
        return tabelaLocacoes.getScene() != null ? tabelaLocacoes.getScene().getWindow() : null;
    }
}
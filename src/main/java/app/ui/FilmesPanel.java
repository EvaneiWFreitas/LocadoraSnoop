package app.ui;

import config.AppConfig;
import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Image;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.Filme;
import model.Option;
import util.AppException;
import util.Format;

public final class FilmesPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTextField busca = new JTextField(20);
    private final JComboBox<Option> genero = new JComboBox<>();
    private final JComboBox<Option> categoria = new JComboBox<>();
    private final JCheckBox disponiveis = new JCheckBox("Somente disponíveis");
    private final JTable table = new JTable();

    public FilmesPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        genero.addItem(new Option(0, "Todos"));
        controller.generos().forEach(g -> genero.addItem(new Option(g.id(), g.nome())));
        categoria.addItem(new Option(0, "Todas"));
        controller.categorias().forEach(c -> categoria.addItem(new Option(c.id(), c.nome())));
        JPanel top = Ui.toolbar(new JLabel("Busca:"), busca, new JLabel("Gênero:"), genero,
                new JLabel("Categoria:"), categoria, disponiveis,
                Ui.button("Pesquisar", this::refresh),
                Ui.button("Novo", this::novo),
                Ui.button("Editar", this::editar),
                Ui.button("Excluir", this::excluir),
                Ui.button("Detalhes / Estoque", this::detalhes),
                Ui.button("Novo gênero", this::novoGenero),
                Ui.button("Nova categoria", this::novaCategoria));
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        List<Filme> filmes = controller.filmes(busca.getText(), FormDialog.id(Map.of("v", genero.getSelectedItem()), "v"),
                FormDialog.id(Map.of("v", categoria.getSelectedItem()), "v"), disponiveis.isSelected());
        Object[][] rows = filmes.stream().map(f -> new Object[]{f.id(), f.titulo(), f.quantidade(), f.disponivel(),
                Format.money(f.valorLocacao()), f.status(), f.diretor() == null ? "-" : f.diretor()}).toArray(Object[][]::new);
        Ui.setData(table, new String[]{"Cód.", "Título", "Exemplares", "Disponíveis", "Valor", "Status", "Diretor"},
                Arrays.asList(rows));
    }

    private List<Option> comboGeneros() {
        List<Option> options = new ArrayList<>();
        controller.generos().forEach(g -> options.add(new Option(g.id(), g.nome())));
        return options;
    }

    private List<Option> comboCategorias() {
        List<Option> options = new ArrayList<>();
        controller.categorias().forEach(c -> options.add(new Option(c.id(), c.nome())));
        return options;
    }

    private List<app.ui.FormDialog.Field> fields(Filme f) {
        return List.of(
                FormDialog.Field.text("titulo", "Título", f.titulo()),
                FormDialog.Field.area("sinopse", "Sinopse", f.sinopse()),
                FormDialog.Field.combo("genero", "Gênero", comboGeneros(), f.generoId()),
                FormDialog.Field.combo("categoria", "Categoria", comboCategorias(), f.categoriaId()),
                FormDialog.Field.text("diretor", "Diretor", f.diretor()),
                FormDialog.Field.area("elenco", "Elenco", f.elenco()),
                FormDialog.Field.integer("ano", "Ano de lançamento", f.anoLancamento() == null ? 2020 : f.anoLancamento()),
                FormDialog.Field.integer("duracao", "Duração (min)", f.duracaoMin() == null ? 90 : f.duracaoMin()),
                FormDialog.Field.text("classificacao", "Classificação", f.classificacao()),
                FormDialog.Field.text("idioma", "Idioma", f.idioma()),
                FormDialog.Field.text("legenda", "Legenda", f.legenda()),
                FormDialog.Field.text("distribuidora", "Distribuidora", f.distribuidora()),
                FormDialog.Field.text("capa", "Capa (caminho da imagem)", f.capaPath()),
                FormDialog.Field.integer("quantidade", "Quantidade de exemplares", f.quantidade()),
                FormDialog.Field.decimal("valor", "Valor da locação", f.valorLocacao() == null ? 0 : f.valorLocacao().doubleValue()));
    }

    private void novo() {
        Filme empty = new Filme(0, "", null, null, null, null, null, null, null, null, null, null, null, null,
                0, 0, java.math.BigDecimal.ZERO, "DISPONIVEL", true, null);
        FormDialog dialog = new FormDialog(this, "Novo filme", fields(empty), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            controller.salvarFilme(toFilme(0, values));
            refresh();
        }
    }

    private void editar() {
        int id = Ui.selectedId(table);
        Filme f = controller.filme(id);
        FormDialog dialog = new FormDialog(this, "Editar filme", fields(f), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            controller.salvarFilme(toFilme(id, values));
            refresh();
        }
    }

    private Filme toFilme(int id, Map<String, Object> v) {
        String capa = FormDialog.str(v, "capa");
        if (!capa.isBlank()) {
            Path source = Paths.get(capa);
            if (Files.isRegularFile(source)) {
                try {
                    Path dir = AppConfig.path("storage/uploads/capas");
                    String name = System.currentTimeMillis() + "_" + source.getFileName();
                    Files.copy(source, dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
                    capa = dir.relativize(dir.resolve(name)).toString();
                } catch (Exception e) {
                    throw new AppException("Não foi possível copiar a capa: " + e.getMessage());
                }
            }
        } else {
            capa = null;
        }
        return new Filme(id, FormDialog.str(v, "titulo"), FormDialog.str(v, "sinopse"),
                FormDialog.id(v, "genero") == 0 ? null : FormDialog.id(v, "genero"),
                FormDialog.id(v, "categoria") == 0 ? null : FormDialog.id(v, "categoria"),
                FormDialog.str(v, "diretor"), FormDialog.str(v, "elenco"), FormDialog.id(v, "ano"),
                FormDialog.id(v, "duracao"), FormDialog.str(v, "classificacao"), FormDialog.str(v, "idioma"),
                FormDialog.str(v, "legenda"), FormDialog.str(v, "distribuidora"), capa,
                FormDialog.id(v, "quantidade"), 0, Format.decimal(FormDialog.decimal(v, "valor")),
                "DISPONIVEL", true, null);
    }

    private void excluir() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Confirma a exclusão/baixa do filme #" + id + "?")) {
            controller.excluirFilme(id);
            refresh();
        }
    }

    private void detalhes() {
        int id = Ui.selectedId(table);
        Filme f = controller.filme(id);
        StringBuilder sb = new StringBuilder("<html><b>" + f.titulo() + "</b><br>");
        sb.append("Sinopse: ").append(f.sinopse() == null ? "-" : f.sinopse()).append("<br>");
        sb.append("Ano: ").append(f.anoLancamento()).append(" | Duração: ").append(f.duracaoMin()).append(" min<br>");
        sb.append("Diretor: ").append(nullToEmpty(f.diretor())).append("<br>");
        sb.append("Exemplares: ").append(f.quantidade()).append(" | Disponíveis: ").append(f.disponivel()).append("<br>");
        sb.append("Valor: ").append(Format.money(f.valorLocacao())).append("</html>");
        var exemplares = controller.exemplares(id);
        StringBuilder codes = new StringBuilder();
        exemplares.forEach(e -> codes.append(e.codigo()).append(" [").append(e.status()).append("]\n"));
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel(sb.toString()), BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTable(Ui.toArray(exemplares.stream()
                .map(e -> new Object[]{e.id(), e.codigo(), e.status()}).toList()),
                new Object[]{"Cód.", "Exemplar", "Status"})), BorderLayout.CENTER);
        Object[] options = {"Adicionar exemplar", "Remover exemplar disponível", "Fechar"};
        int choice = javax.swing.JOptionPane.showOptionDialog(this, panel, "Detalhes do filme",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[2]);
        if (choice == 0) {
            controller.adicionarExemplar(id);
            refresh();
        } else if (choice == 1) {
            String answer = Ui.input(this, "Informe o código do exemplar a remover:\n" + codes);
            if (answer != null) {
                var target = exemplares.stream().filter(e -> e.codigo().equalsIgnoreCase(answer.trim())).findFirst();
                target.ifPresent(e -> controller.removerExemplar(e.id()));
                refresh();
            }
        }
    }

    private void novoGenero() {
        String nome = Ui.input(this, "Nome do novo gênero:");
        if (nome != null && !nome.isBlank()) {
            controller.addGenero(nome, null);
            refresh();
        }
    }

    private void novaCategoria() {
        String nome = Ui.input(this, "Nome da nova categoria:");
        if (nome != null && !nome.isBlank()) {
            controller.addCategoria(nome, null);
            refresh();
        }
    }

    private String nullToEmpty(String value) {
        return value == null ? "-" : value;
    }
}

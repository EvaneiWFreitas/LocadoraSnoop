package app.ui;

import config.AppConfig;
import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import model.DashboardData;
import util.Format;
import util.Theme;

public final class DashboardPanel extends JPanel implements Refreshable {
    private static final int LOGO_MAX_WIDTH = 96;
    private static final int LOGO_MAX_HEIGHT = 56;

    private final SnoopController controller;
    private final JLabel logo = new JLabel();
    private final JPanel cards = new JPanel(new GridLayout(2, 4, 10, 10));
    private final ChartPanel chart = new ChartPanel("Faturamento por mês", List.of());
    private final JTable topFilmes = new JTable();
    private final JTable topClientes = new JTable();
    private final JTable ultimas = new JTable();

    public DashboardPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        logo.setToolTipText("Logo da locadora");
        JPanel header = new JPanel(new BorderLayout());
        JPanel titulo = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        titulo.add(logo);
        titulo.add(Ui.title("Visão geral"));
        header.add(titulo, BorderLayout.WEST);
        header.add(Ui.toolbar(Ui.button("Atualizar", this::refresh)), BorderLayout.EAST);
        add(header, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(12, 12));
        center.add(cards, BorderLayout.NORTH);
        JPanel bottom = new JPanel(new GridLayout(1, 3, 10, 10));
        bottom.add(titled("Filmes mais alugados", topFilmes));
        bottom.add(titled("Clientes mais ativos", topClientes));
        bottom.add(titled("Últimas operações", ultimas));
        center.add(bottom, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        add(chart, BorderLayout.SOUTH);
        refresh();
    }

    private JPanel titled(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refresh() {
        DashboardData d = controller.dashboard();
        cards.removeAll();
        cards.add(card("Total de filmes", String.valueOf(d.totalFilmes())));
        cards.add(card("Total de clientes", String.valueOf(d.totalClientes())));
        cards.add(card("Filmes disponíveis", String.valueOf(d.filmesDisponiveis())));
        cards.add(card("Exemplares alugados", String.valueOf(d.filmesAlugados())));
        cards.add(card("Locações em andamento", String.valueOf(d.locacoesAbertas())));
        cards.add(card("Locações atrasadas", String.valueOf(d.locacoesAtrasadas())));
        cards.add(card("Reservas pendentes", String.valueOf(d.reservasPendentes())));
        cards.add(card("Faturamento do dia", Format.money(d.faturamentoDia())));
        cards.revalidate();
        cards.repaint();
        chart.setData("Faturamento por mês", d.vendasPorMes());
        chart.setPreferredSize(new Dimension(480, 220));
        Ui.setData(topFilmes, new String[]{"Filme", "Locações"}, Ui.rows(d.filmesMaisAlugados()));
        Ui.setData(topClientes, new String[]{"Cliente", "Locações"}, Ui.rows(d.clientesMaisAtivos()));
        Ui.setData(ultimas, new String[]{"Data", "Ação", "Módulo"}, Ui.rows(d.ultimasOperacoes()));
        atualizarLogo();
    }

    private void atualizarLogo() {
        logo.setIcon(null);
        logo.setText("");
        String caminho = controller.logoDashboard();
        if (caminho.isBlank()) {
            return;
        }
        Path arquivo = Paths.get(caminho);
        if (!arquivo.isAbsolute()) {
            arquivo = AppConfig.path(caminho);
        }
        if (!Files.isRegularFile(arquivo)) {
            return;
        }
        try {
            BufferedImage imagem = ImageIO.read(arquivo.toFile());
            if (imagem == null) {
                return;
            }
            double escala = Math.min(LOGO_MAX_WIDTH / (double) imagem.getWidth(),
                    LOGO_MAX_HEIGHT / (double) imagem.getHeight());
            int largura = Math.max(1, (int) (imagem.getWidth() * escala));
            int altura = Math.max(1, (int) (imagem.getHeight() * escala));
            Image redimensionada = imagem.getScaledInstance(largura, altura, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(redimensionada));
        } catch (IOException ignored) {
            logo.setIcon(null);
        }
    }

    private JPanel card(String label, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.borderColor(), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        JLabel title = new JLabel(label);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 11f));
        title.setForeground(UIManager.getColor("Label.disabledForeground"));
        JLabel number = new JLabel(value);
        number.setFont(number.getFont().deriveFont(Font.BOLD, 20f));
        number.setForeground(Color.decode(Theme.accent()));
        panel.add(title, BorderLayout.NORTH);
        panel.add(number, BorderLayout.CENTER);
        panel.setBackground(getBackground().brighter());
        return panel;
    }
}

package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import model.Option;
import model.Usuario;
import util.Format;

public final class UsuariosPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTable table = new JTable();

    public UsuariosPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        add(Ui.header("Usuários e permissões", "Gerencie contas, perfis e módulos liberados",
                Ui.button("Novo", this::novo),
                Ui.button("Editar", this::editar),
                Ui.button("Redefinir senha", this::senha),
                Ui.button("Bloquear/desbloquear", this::bloquear),
                Ui.button("Permissões", this::permissoes),
                Ui.button("Excluir", this::excluir),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(Ui.card(new JScrollPane(table)), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Ui.setData(table, new String[]{"Cód.", "Nome", "Login", "Perfil", "Ativo", "Último acesso"},
                controller.usuarios().stream().map(u -> new Object[]{u.id(), u.nome(), u.login(), u.perfil(),
                        u.ativo() ? "SIM" : "NÃO", Format.dateTime(u.ultimoAcesso())}).toList());
    }

    private List<Option> perfis() {
        return Arrays.asList("ADMINISTRADOR", "GERENTE", "ATENDENTE").stream().map(p -> new Option(0, p)).toList();
    }

    private void novo() {
        FormDialog dialog = new FormDialog(this, "Novo usuário", List.of(
                FormDialog.Field.text("nome", "Nome", ""),
                FormDialog.Field.text("login", "Login", ""),
                FormDialog.Field.password("senha", "Senha"),
                FormDialog.Field.combo("perfil", "Perfil", perfis(), "ATENDENTE"),
                FormDialog.Field.text("email", "E-mail", ""),
                FormDialog.Field.text("telefone", "Telefone", "")), v -> null);
        Map<String, Object> v = dialog.showForm();
        if (v != null) {
            controller.criarUsuario(FormDialog.str(v, "nome"), FormDialog.str(v, "login"),
                    FormDialog.str(v, "senha"), FormDialog.str(v, "perfil"), FormDialog.str(v, "email"),
                    FormDialog.str(v, "telefone"), List.of());
            refresh();
        }
    }

    private void editar() {
        int id = Ui.selectedId(table);
        Usuario u = controller.usuarios().stream().filter(x -> x.id() == id).findFirst().orElseThrow();
        FormDialog dialog = new FormDialog(this, "Editar usuário", List.of(
                FormDialog.Field.text("nome", "Nome", u.nome()),
                FormDialog.Field.text("login", "Login", u.login()),
                FormDialog.Field.password("senha", "Nova senha (em branco para manter)"),
                FormDialog.Field.combo("perfil", "Perfil", perfis(), u.perfil()),
                FormDialog.Field.text("email", "E-mail", u.email()),
                FormDialog.Field.text("telefone", "Telefone", u.telefone()),
                FormDialog.Field.check("ativo", "Ativo", u.ativo())), x -> null);
        Map<String, Object> v = dialog.showForm();
        if (v != null) {
            String login = FormDialog.str(v, "login");
            String novaSenha = FormDialog.str(v, "senha");
            if (login.isBlank()) {
                Ui.error(this, "Informe o login.");
                return;
            }
            if (!novaSenha.isBlank() && novaSenha.length() < 6) {
                Ui.error(this, "A senha deve ter pelo menos 6 caracteres.");
                return;
            }
            controller.editarUsuario(id, FormDialog.str(v, "nome"), login,
                    novaSenha.isBlank() ? null : novaSenha, FormDialog.str(v, "perfil"),
                    FormDialog.str(v, "email"), FormDialog.str(v, "telefone"), FormDialog.bool(v, "ativo"),
                    controller.permissoes(id));
            refresh();
            Ui.info(this, "Usuário salvo. Login: " + login
                    + (novaSenha.isBlank() ? "" : "\nNova senha atualizada."));
        }
    }

    private void senha() {
        int id = Ui.selectedId(table);
        FormDialog dialog = new FormDialog(this, "Redefinir senha", List.of(
                FormDialog.Field.password("senha", "Nova senha")), v -> null);
        Map<String, Object> v = dialog.showForm();
        if (v != null) {
            String novaSenha = FormDialog.str(v, "senha");
            if (novaSenha.length() < 6) {
                Ui.error(this, "A senha deve ter pelo menos 6 caracteres.");
                return;
            }
            controller.redefinirSenha(id, novaSenha);
            refresh();
            Ui.info(this, "Senha atualizada com sucesso.");
        }
    }

    private void bloquear() {
        int id = Ui.selectedId(table);
        Usuario u = controller.usuarios().stream().filter(x -> x.id() == id).findFirst().orElseThrow();
        controller.bloquearUsuario(id, u.ativo());
        refresh();
    }

    private void excluir() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Confirma a exclusão lógica do usuário #" + id + "?")) {
            controller.excluirUsuario(id);
            refresh();
        }
    }

    private void permissoes() {
        int id = Ui.selectedId(table);
        Usuario usuario = controller.usuarios().stream().filter(x -> x.id() == id).findFirst().orElseThrow();
        List<String> marcadas = controller.permissoes(id);
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), "Permissões do usuário",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(new Dimension(380, 620));
        dialog.setLocationRelativeTo(this);
        JPanel checks = new JPanel(new GridLayout(0, 1, 6, 6));
        checks.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        List<JCheckBox> boxes = new ArrayList<>();
        for (String module : controller.modulos()) {
            JCheckBox box = new JCheckBox(module, marcadas.contains(module));
            boxes.add(box);
            checks.add(box);
        }
        dialog.setLayout(new BorderLayout());
        dialog.add(new JLabel("Selecione os módulos permitidos"), BorderLayout.NORTH);
        dialog.add(new JScrollPane(checks), BorderLayout.CENTER);
        dialog.add(Ui.toolbar(Ui.button("Salvar", () -> {
            List<String> selected = boxes.stream().filter(JCheckBox::isSelected)
                    .map(JCheckBox::getText).toList();
            controller.editarUsuario(id, usuario.nome(), usuario.login(), null, usuario.perfil(),
                    usuario.email(), usuario.telefone(), usuario.ativo(), selected);
            dialog.dispose();
            refresh();
        }), Ui.button("Cancelar", dialog::dispose)), BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}

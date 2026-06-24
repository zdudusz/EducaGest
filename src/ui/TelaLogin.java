package ui;

import enums.Perfil;
import model.Professor;
import service.Repositorio;

import javax.swing.*;
import java.awt.*;

public class TelaLogin extends JFrame {

    private final Repositorio repo = Repositorio.getInstancia();
    private final JPanel cartao = new JPanel(new CardLayout());

    public TelaLogin() {
        super("EducaGest");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 580);
        setMinimumSize(new Dimension(440, 520));
        setLocationRelativeTo(null);

        JPanel fundo = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, Color.WHITE,
                        getWidth(), getHeight(), new Color(0xD6, 0xE7, 0xFB)));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        fundo.setBackground(Tema.FUNDO);

        JPanel painel = criarPainelCentral();
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        gbc.insets = new Insets(40, 48, 40, 48);
        fundo.add(painel, gbc);

        setContentPane(fundo);
    }

    private JPanel criarPainelCentral() {
        JPanel painel = new JPanel(new BorderLayout(0, 28));
        painel.setOpaque(false);

        painel.add(criarCabecalho(), BorderLayout.NORTH);

        cartao.setOpaque(false);
        cartao.add(criarSelecao(), "SELECAO");
        cartao.add(criarLoginProfessor(), "PROFESSOR");
        painel.add(cartao, BorderLayout.CENTER);

        mostrar("SELECAO");
        return painel;
    }

    private JPanel criarCabecalho() {
        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);

        JLabel logo = new JLabel("EducaGest");
        logo.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 36));
        logo.setForeground(Tema.PRIMARIA);
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel badge = new JLabel("SISTEMA DE GESTAO ESCOLAR");
        badge.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 10));
        badge.setForeground(Tema.TEXTO_FRACO);
        badge.setAlignmentX(Component.CENTER_ALIGNMENT);
        badge.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        topo.add(logo);
        topo.add(badge);
        return topo;
    }

    private JPanel criarSelecao() {
        JPanel card = Tema.painelCartao();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Tema.SUPERFICIE);

        JLabel msg = new JLabel("Como deseja acessar?");
        msg.setFont(Tema.FONTE_SUBTITULO);
        msg.setForeground(Tema.TEXTO);
        msg.setAlignmentX(Component.CENTER_ALIGNMENT);
        msg.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JButton btnProf = Tema.botaoPrimario("Entrar como Professor");
        JButton btnAluno = Tema.botaoNeutro("Entrar como Aluno");
        dimensionar(btnProf);
        dimensionar(btnAluno);

        btnProf.addActionListener(e -> mostrar("PROFESSOR"));
        btnAluno.addActionListener(e -> abrirComo(Perfil.ALUNO, "Visitante"));

        card.add(Box.createVerticalGlue());
        card.add(msg);
        card.add(btnProf);
        card.add(Box.createVerticalStrut(12));
        card.add(btnAluno);
        card.add(Box.createVerticalGlue());
        return card;
    }

    private JPanel criarLoginProfessor() {
        JPanel card = Tema.painelCartao();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Tema.SUPERFICIE);

        JLabel titulo = new JLabel("Acesso do Professor");
        titulo.setFont(Tema.FONTE_TITULO);
        titulo.setForeground(Tema.TEXTO);
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel desc = new JLabel("Use nome, registro ou CPF + senha");
        desc.setFont(Tema.FONTE_PEQUENA);
        desc.setForeground(Tema.TEXTO_FRACO);
        desc.setAlignmentX(Component.LEFT_ALIGNMENT);
        desc.setBorder(BorderFactory.createEmptyBorder(4, 0, 24, 0));

        JTextField campoUsuario = Tema.campo(0);
        JPasswordField campoSenha = Tema.campoSenha(0);
        limitarAltura(campoUsuario);
        limitarAltura(campoSenha);

        JLabel lblUsuario = Tema.rotulo("Nome, registro ou CPF");
        lblUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel lblSenha = Tema.rotulo("Senha");
        lblSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        campoSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnEntrar = Tema.botaoPrimario("Entrar");
        JButton btnVoltar = Tema.botaoNeutro("Voltar");
        dimensionar(btnEntrar);

        Runnable tentarLogin = () -> {
            String usuario = campoUsuario.getText().trim();
            String senha = new String(campoSenha.getPassword());
            Professor prof = autenticar(usuario, senha);
            if (prof != null) {
                repo.getGerenciador().registrarLog("Login: " + prof.getNome());
                abrirComo(Perfil.PROFESSOR, prof.getNome());
            } else {
                JOptionPane.showMessageDialog(this,
                    "Credenciais invalidas ou professor nao cadastrado.",
                    "Falha no login", JOptionPane.ERROR_MESSAGE);
                campoSenha.setText("");
            }
        };

        btnEntrar.addActionListener(e -> tentarLogin.run());
        campoSenha.addActionListener(e -> tentarLogin.run());
        btnVoltar.addActionListener(e -> mostrar("SELECAO"));

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acoes.setOpaque(false);
        acoes.setAlignmentX(Component.LEFT_ALIGNMENT);
        acoes.add(btnEntrar);
        acoes.add(btnVoltar);

        card.add(titulo);
        card.add(desc);
        card.add(lblUsuario);
        card.add(Box.createVerticalStrut(6));
        card.add(campoUsuario);
        card.add(Box.createVerticalStrut(16));
        card.add(lblSenha);
        card.add(Box.createVerticalStrut(6));
        card.add(campoSenha);
        card.add(Box.createVerticalStrut(24));
        card.add(acoes);
        return card;
    }

    private Professor autenticar(String usuario, String senha) {
        if (usuario == null || usuario.isEmpty()) return null;
        String alvo = usuario.trim().toUpperCase();
        for (Professor p : repo.getProfessores()) {
            boolean ok = p.getNome().toUpperCase().equals(alvo)
                || p.getRegistro().toUpperCase().equals(alvo)
                || (p.getCpf().replaceAll("[^0-9]", "").equals(usuario.replaceAll("[^0-9]", ""))
                    && !usuario.replaceAll("[^0-9]", "").isEmpty());
            if (ok && p.autenticar(senha)) return p;
        }
        return null;
    }

    private void abrirComo(Perfil perfil, String nome) {
        dispose();
        SwingUtilities.invokeLater(() -> new MainWindow(perfil, nome).setVisible(true));
    }

    private void mostrar(String card) {
        ((CardLayout) cartao.getLayout()).show(cartao, card);
    }

    private void dimensionar(JButton b) {
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setPreferredSize(new Dimension(280, 46));
    }

    private void limitarAltura(JComponent c) {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        c.setPreferredSize(new Dimension(Integer.MAX_VALUE, 40));
    }
}

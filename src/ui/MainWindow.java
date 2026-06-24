package ui;

import enums.Perfil;
import service.Repositorio;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;

public class MainWindow extends JFrame {

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel conteudo = new JPanel(cardLayout);

    private final PainelAlunos painelAlunos = new PainelAlunos();
    private final PainelAcademico painelAcademico = new PainelAcademico();
    private final PainelAvaliacoes painelAvaliacoes = new PainelAvaliacoes();
    private final PainelFrequencia painelFrequencia = new PainelFrequencia();
    private final PainelRelatorios painelRelatorios = new PainelRelatorios();

    private final Perfil perfil;
    private final String nomeUsuario;

    private final List<JButton> botoesNav = new ArrayList<>();
    private JButton botaoAtivo;

    public MainWindow() { this(Perfil.PROFESSOR, "Professor"); }

    public MainWindow(Perfil perfil, String nomeUsuario) {
        super("EducaGest");
        this.perfil = perfil;
        this.nomeUsuario = nomeUsuario;
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1120, 740);
        setMinimumSize(new Dimension(960, 620));
        setLocationRelativeTo(null);

        conteudo.setBackground(Tema.FUNDO);
        conteudo.add(painelAlunos, "ALUNOS");
        conteudo.add(painelAcademico, "ACADEMICO");
        conteudo.add(painelAvaliacoes, "AVALIACOES");
        conteudo.add(painelFrequencia, "FREQUENCIA");
        conteudo.add(painelRelatorios, "RELATORIOS");

        add(criarSidebar(), BorderLayout.WEST);
        add(conteudo, BorderLayout.CENTER);

        configurarFechamento();
        mostrar(perfil == Perfil.ALUNO ? "RELATORIOS" : "ALUNOS");
    }

    private JPanel criarSidebar() {
        JPanel barra = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setColor(new Color(0x47, 0x55, 0x69, 30));
                g2.fillRect(getWidth() - 1, 0, 1, getHeight());
            }
        };
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        barra.setBackground(Tema.SIDEBAR_BG);
        barra.setPreferredSize(new Dimension(240, 0));
        barra.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));

        // Header da sidebar
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(Tema.SIDEBAR_BG);
        header.setBorder(BorderFactory.createEmptyBorder(28, 20, 28, 20));

        JLabel logo = new JLabel("EducaGest");
        logo.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 22));
        logo.setForeground(Tema.PRIMARIA);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel usuario = new JLabel(perfil.getDescricao() + ": " + nomeUsuario);
        usuario.setFont(Tema.FONTE_PEQUENA);
        usuario.setForeground(Tema.TEXTO_FRACO);
        usuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        usuario.setBorder(BorderFactory.createEmptyBorder(6, 0, 0, 0));

        // Linha separadora
        JSeparator sep = new JSeparator();
        sep.setForeground(Tema.BORDA);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));

        header.add(logo);
        header.add(usuario);
        barra.add(header);
        barra.add(sep);
        barra.add(Box.createVerticalStrut(12));

        // Secao de navegacao
        JLabel secao = new JLabel("  NAVEGACAO");
        secao.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 10));
        secao.setForeground(Tema.TEXTO_FRACO);
        secao.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 0));
        barra.add(secao);

        String[][] itens;
        if (perfil == Perfil.ALUNO) {
            itens = new String[][]{ {"  Relatorios", "RELATORIOS"} };
        } else {
            itens = new String[][]{
                {"  Alunos", "ALUNOS"},
                {"  Academico", "ACADEMICO"},
                {"  Avaliacoes", "AVALIACOES"},
                {"  Frequencia", "FREQUENCIA"},
                {"  Relatorios", "RELATORIOS"}
            };
        }

        for (String[] item : itens) {
            JButton btn = criarBotaoNav(item[0], item[1]);
            botoesNav.add(btn);
            barra.add(btn);
        }

        barra.add(Box.createVerticalGlue());

        // Rodape da sidebar
        JSeparator sepBot = new JSeparator();
        sepBot.setForeground(Tema.BORDA);
        sepBot.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        barra.add(sepBot);
        barra.add(Box.createVerticalStrut(12));

        if (perfil == Perfil.PROFESSOR) {
            JButton salvar = criarBotaoAcao("  Salvar dados");
            salvar.setForeground(Tema.PRIMARIA);
            salvar.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { salvar.setForeground(Tema.PRIMARIA_ESC); }
                @Override public void mouseExited(java.awt.event.MouseEvent e)  { salvar.setForeground(Tema.PRIMARIA); }
            });
            salvar.addActionListener(e -> {
                Repositorio.getInstancia().salvarTudo();
                JOptionPane.showMessageDialog(this, "Dados salvos com sucesso!");
            });
            barra.add(salvar);
        }

        JButton sair = criarBotaoAcao("  Trocar usuario");
        sair.addActionListener(e -> {
            if (perfil == Perfil.PROFESSOR) Repositorio.getInstancia().salvarTudo();
            dispose();
            SwingUtilities.invokeLater(() -> new TelaLogin().setVisible(true));
        });
        barra.add(sair);
        barra.add(Box.createVerticalStrut(4));

        return barra;
    }

    private JButton criarBotaoNav(String texto, String card) {
        JButton b = new JButton(texto);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        b.setFont(Tema.FONTE_SUBTITULO);
        b.setForeground(Tema.TEXTO_FRACO);
        b.setBackground(Tema.SIDEBAR_BG);
        b.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true);
        b.setOpaque(true);

        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                if (b != botaoAtivo) b.setBackground(Tema.SIDEBAR_HOVER);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                if (b != botaoAtivo) b.setBackground(Tema.SIDEBAR_BG);
            }
        });
        b.addActionListener(e -> {
            ativarBotao(b);
            mostrar(card);
        });
        return b;
    }

    private void ativarBotao(JButton alvo) {
        for (JButton b : botoesNav) {
            b.setForeground(Tema.TEXTO_FRACO);
            b.setBackground(Tema.SIDEBAR_BG);
            b.setFont(Tema.FONTE_SUBTITULO);
        }
        alvo.setForeground(Tema.PRIMARIA_ESC);
        alvo.setBackground(Tema.SIDEBAR_ATIVO);
        alvo.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 14));
        botaoAtivo = alvo;
    }

    private JButton criarBotaoAcao(String texto) {
        JButton b = new JButton(texto);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setFont(Tema.FONTE_NORMAL);
        b.setForeground(Tema.TEXTO_FRACO);
        b.setBackground(Tema.SIDEBAR_BG);
        b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        b.setFocusPainted(false);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setContentAreaFilled(true);
        b.setOpaque(true);
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { b.setBackground(Tema.SIDEBAR_HOVER); }
            @Override public void mouseExited(java.awt.event.MouseEvent e)  { b.setBackground(Tema.SIDEBAR_BG); }
        });
        return b;
    }

    private void mostrar(String card) {
        switch (card) {
            case "ACADEMICO":  painelAcademico.atualizarReferencias(); break;
            case "AVALIACOES": painelAvaliacoes.atualizarReferencias(); break;
            case "FREQUENCIA": painelFrequencia.atualizarReferencias(); break;
            case "RELATORIOS": painelRelatorios.atualizarReferencias(); break;
            default: break;
        }
        cardLayout.show(conteudo, card);
        // Ativar botao correspondente
        for (JButton b : botoesNav) {
            String label = b.getText().trim();
            boolean match =
                (card.equals("ALUNOS")     && label.equals("Alunos")) ||
                (card.equals("ACADEMICO")  && label.equals("Academico")) ||
                (card.equals("AVALIACOES") && label.equals("Avaliacoes")) ||
                (card.equals("FREQUENCIA") && label.equals("Frequencia")) ||
                (card.equals("RELATORIOS") && label.equals("Relatorios"));
            if (match && b != botaoAtivo) ativarBotao(b);
        }
    }

    private void configurarFechamento() {
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) {
                int op = JOptionPane.showConfirmDialog(MainWindow.this,
                    "Deseja salvar os dados antes de sair?",
                    "Sair do EducaGest", JOptionPane.YES_NO_CANCEL_OPTION);
                if (op == JOptionPane.YES_OPTION) {
                    Repositorio.getInstancia().salvarTudo();
                    dispose(); System.exit(0);
                } else if (op == JOptionPane.NO_OPTION) {
                    dispose(); System.exit(0);
                }
            }
        });
    }
}

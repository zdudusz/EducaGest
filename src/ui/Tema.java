package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashSet;

public final class Tema {

    private Tema() {}

    // === Paleta Light (branco + azul claro) ===
    public static final Color FUNDO        = new Color(0xF4, 0xF8, 0xFD);
    public static final Color SUPERFICIE   = new Color(0xFF, 0xFF, 0xFF);
    public static final Color SUPERFICIE_2 = new Color(0xE9, 0xF2, 0xFC);
    public static final Color SIDEBAR_BG   = new Color(0xE3, 0xEE, 0xFC);
    public static final Color SIDEBAR_HOVER = new Color(0xD2, 0xE3, 0xFC);
    public static final Color SIDEBAR_ATIVO = new Color(0xC4, 0xDB, 0xFB);
    public static final Color PRIMARIA     = new Color(0x2F, 0x6F, 0xED);
    public static final Color PRIMARIA_ESC = new Color(0x1D, 0x4E, 0xD8);
    public static final Color SECUNDARIA   = new Color(0x02, 0x84, 0xC7);
    public static final Color SUCESSO      = new Color(0x16, 0xA3, 0x4A);
    public static final Color SUCESSO_ESC  = new Color(0x0F, 0x76, 0x34);
    public static final Color PERIGO       = new Color(0xDC, 0x26, 0x26);
    public static final Color ALERTA       = new Color(0xD9, 0x77, 0x06);
    public static final Color TEXTO        = new Color(0x1E, 0x29, 0x3B);
    public static final Color TEXTO_FRACO  = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDA        = new Color(0xCB, 0xD9, 0xEC);

    // === Tipografia — usa Inter se disponivel, senao Segoe UI, senao SansSerif ===
    public static final String FONTE_FAMILIA = detectarFamilia();

    private static String detectarFamilia() {
        HashSet<String> disponiveis = new HashSet<>(Arrays.asList(
            GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String c : new String[]{"Inter", "Segoe UI", "SF Pro Display", "Helvetica Neue"}) {
            if (disponiveis.contains(c)) return c;
        }
        return "SansSerif";
    }

    public static final Font FONTE_TITULO    = new Font(FONTE_FAMILIA, Font.BOLD,  24);
    public static final Font FONTE_SUBTITULO = new Font(FONTE_FAMILIA, Font.BOLD,  15);
    public static final Font FONTE_NORMAL    = new Font(FONTE_FAMILIA, Font.PLAIN, 13);
    public static final Font FONTE_PEQUENA   = new Font(FONTE_FAMILIA, Font.PLAIN, 11);
    public static final Font FONTE_MONO      = new Font("Monospaced",  Font.PLAIN, 13);

    // Registra Inter a partir dos arquivos do projeto (chamado em aplicarLookAndFeel)
    private static void registrarInterDoClasspath() {
        String[] arquivos = {
            "/fonts/Inter-Regular.ttf",
            "/fonts/Inter-Bold.ttf",
            "/fonts/Inter-Medium.ttf",
            "/fonts/Inter-SemiBold.ttf"
        };
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for (String arq : arquivos) {
            try (InputStream is = Tema.class.getResourceAsStream(arq)) {
                if (is != null) ge.registerFont(Font.createFont(Font.TRUETYPE_FONT, is));
            } catch (Exception ignored) {}
        }
    }

    // === Botao com cantos arredondados ===
    public static class BotaoRound extends JButton {
        private final Color bgBase;
        private boolean hover;

        public BotaoRound(String texto, Color bg, Color fg) {
            super(texto);
            this.bgBase = bg;
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setFont(FONTE_SUBTITULO);
            setForeground(fg);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(java.awt.event.MouseEvent e)  { hover = false; repaint(); }
            });
        }

        // Forca a UI padrao (Basic) para que o componente nao dependa de
        // pintura/cache especificos do Look&Feel ativo (evita distorcao do
        // botao ao redimensionar/maximizar a janela sob Nimbus/Synth).
        @Override
        public void updateUI() {
            setUI(new javax.swing.plaf.basic.BasicButtonUI());
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color bg = hover ? escurecerCor(bgBase, 0.82f) : bgBase;
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton botaoPrimario(String texto) {
        return new BotaoRound(texto, PRIMARIA, Color.WHITE);
    }

    public static JButton botaoSecundario(String texto) {
        return new BotaoRound(texto, SECUNDARIA, Color.WHITE);
    }

    public static JButton botaoPerigo(String texto) {
        return new BotaoRound(texto, PERIGO, Color.WHITE);
    }

    public static JButton botaoSucesso(String texto) {
        return new BotaoRound(texto, SUCESSO, Color.WHITE);
    }

    public static JButton botaoNeutro(String texto) {
        return new BotaoRound(texto, SUPERFICIE_2, TEXTO);
    }

    // === Labels ===
    public static JLabel rotulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_NORMAL);
        l.setForeground(TEXTO_FRACO);
        return l;
    }

    public static JLabel titulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_TITULO);
        l.setForeground(TEXTO);
        return l;
    }

    public static JLabel subtitulo(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FONTE_SUBTITULO);
        l.setForeground(TEXTO_FRACO);
        return l;
    }

    // === Campos de texto estilizados com foco visual ===
    public static JTextField campo(int colunas) {
        JTextField f = new JTextField(colunas);
        estilizarCampo(f);
        return f;
    }

    public static JPasswordField campoSenha(int colunas) {
        JPasswordField f = new JPasswordField(colunas);
        estilizarCampo(f);
        return f;
    }

    public static void estilizarCampo(JTextComponent f) {
        f.setBackground(SUPERFICIE_2);
        f.setForeground(TEXTO);
        f.setCaretColor(PRIMARIA);
        f.setFont(FONTE_NORMAL);
        Border bn = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDA, 1, true),
            BorderFactory.createEmptyBorder(9, 12, 9, 12));
        Border bf = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARIA, 2, true),
            BorderFactory.createEmptyBorder(8, 11, 8, 11));
        f.setBorder(bn);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { f.setBorder(bf); }
            @Override public void focusLost(FocusEvent e)   { f.setBorder(bn); }
        });
    }

    // === Paineis cartao ===
    public static Border bordaPainel() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDA, 1, true),
            BorderFactory.createEmptyBorder(20, 24, 20, 24));
    }

    public static JPanel painelCartao() {
        JPanel p = new JPanel();
        p.setBackground(SUPERFICIE);
        p.setBorder(bordaPainel());
        return p;
    }

    public static JSeparator separador() {
        JSeparator s = new JSeparator();
        s.setForeground(BORDA);
        s.setBackground(BORDA);
        return s;
    }

    public static Color escurecerCor(Color c, float f) {
        return new Color(
            Math.max(0, Math.min(255, (int)(c.getRed() * f))),
            Math.max(0, Math.min(255, (int)(c.getGreen() * f))),
            Math.max(0, Math.min(255, (int)(c.getBlue() * f))));
    }

    // === Estilizacao da tabela (chamado por todos os paineis) ===
    public static void estilizarTabela(JTable tabela) {
        tabela.setRowHeight(32);
        tabela.setFont(FONTE_NORMAL);
        tabela.setBackground(SUPERFICIE);
        tabela.setForeground(TEXTO);
        tabela.setGridColor(BORDA);
        tabela.setSelectionBackground(PRIMARIA_ESC);
        tabela.setSelectionForeground(Color.WHITE);
        tabela.setIntercellSpacing(new Dimension(0, 0));
        tabela.setShowVerticalLines(false);
        tabela.setShowHorizontalLines(true);
        tabela.getTableHeader().setFont(FONTE_SUBTITULO);
        tabela.getTableHeader().setBackground(SUPERFICIE_2);
        tabela.getTableHeader().setForeground(TEXTO_FRACO);
        tabela.getTableHeader().setBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDA));
    }

    // Nimbus (Synth) faz cache de imagens pintadas por tamanho de componente;
    // ao maximizar a janela esse cache pode ficar desatualizado e gerar
    // botoes "distorcidos"/fora de lugar. Usamos o L&F cross-platform (Metal),
    // que pinta diretamente sem esse cache, garantindo proporcao correta em
    // qualquer tamanho de janela.
    public static void aplicarLookAndFeel() {
        // Registra Inter do classpath antes de qualquer componente ser criado
        registrarInterDoClasspath();

        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("control", SUPERFICIE);
        UIManager.put("background", FUNDO);
        UIManager.put("text", TEXTO);
        UIManager.put("textForeground", TEXTO);
        UIManager.put("menuText", TEXTO);
        UIManager.put("infoText", TEXTO);
        UIManager.put("controlText", TEXTO);
        UIManager.put("ComboBox.background", SUPERFICIE_2);
        UIManager.put("ComboBox.foreground", TEXTO);
        UIManager.put("ComboBox.selectionBackground", PRIMARIA_ESC);
        UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        UIManager.put("TextField.background", SUPERFICIE_2);
        UIManager.put("TextField.foreground", TEXTO);
        UIManager.put("TextField.caretForeground", PRIMARIA);
        UIManager.put("PasswordField.background", SUPERFICIE_2);
        UIManager.put("PasswordField.foreground", TEXTO);
        UIManager.put("TextArea.background", SUPERFICIE_2);
        UIManager.put("TextArea.foreground", TEXTO);
        UIManager.put("Table.background", SUPERFICIE);
        UIManager.put("Table.foreground", TEXTO);
        UIManager.put("Table.alternateRowColor", SUPERFICIE_2);
        UIManager.put("Table.gridColor", BORDA);
        UIManager.put("TableHeader.background", SUPERFICIE_2);
        UIManager.put("TableHeader.foreground", TEXTO_FRACO);
        UIManager.put("OptionPane.background", SUPERFICIE);
        UIManager.put("OptionPane.messageForeground", TEXTO);
        UIManager.put("Panel.background", FUNDO);
        UIManager.put("TabbedPane.selected", SUPERFICIE);
        UIManager.put("TabbedPane.background", FUNDO);
        UIManager.put("TabbedPane.foreground", TEXTO);
        UIManager.put("TabbedPane.contentAreaColor", SUPERFICIE);
        UIManager.put("ScrollBar.thumb", SUPERFICIE_2);
        UIManager.put("ScrollBar.track", FUNDO);
        UIManager.put("defaultFont", FONTE_NORMAL);
        UIManager.put("Button.font", FONTE_SUBTITULO);
        UIManager.put("Label.font", FONTE_NORMAL);
        UIManager.put("ComboBox.font", FONTE_NORMAL);
        UIManager.put("TextField.font", FONTE_NORMAL);
        UIManager.put("PasswordField.font", FONTE_NORMAL);
        UIManager.put("TextArea.font", FONTE_NORMAL);
        UIManager.put("Table.font", FONTE_NORMAL);
        UIManager.put("TableHeader.font", FONTE_SUBTITULO);
        UIManager.put("TabbedPane.font", FONTE_SUBTITULO);
        UIManager.put("OptionPane.messageFont", FONTE_NORMAL);
        UIManager.put("OptionPane.buttonFont", FONTE_SUBTITULO);
    }
}

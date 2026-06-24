package ui;

import model.Aluno;
import model.Disciplina;
import model.Frequencia;
import service.GestorAlunos;
import service.GestorFrequencias;
import service.Repositorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PainelFrequencia extends JPanel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final GestorAlunos gestorAlunos = new GestorAlunos();
    private final GestorFrequencias gestorFrequencias = new GestorFrequencias();

    private final JComboBox<Aluno> comboAluno = new JComboBox<>();
    private final JComboBox<Disciplina> comboDisciplina = new JComboBox<>();
    private final JTextField campoData = Tema.campo(0);
    private final JToggleButton btnPresente = criarToggle("Presente", Tema.SUCESSO);
    private final JToggleButton btnAusente  = criarToggle("Ausente",  Tema.PERIGO);

    private final DefaultTableModel modelo =
        new DefaultTableModel(new String[]{"Data", "Disciplina", "Situacao"}, 0);
    private final JLabel lblPercentual = new JLabel("--");

    public PainelFrequencia() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Garante que apenas um toggle fica ativo por vez
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(btnPresente);
        grupo.add(btnAusente);
        btnPresente.setSelected(true);
        atualizarToggle(btnPresente, true);
        atualizarToggle(btnAusente, false);

        btnPresente.addActionListener(e -> { atualizarToggle(btnPresente, true); atualizarToggle(btnAusente, false); });
        btnAusente.addActionListener(e ->  { atualizarToggle(btnPresente, false); atualizarToggle(btnAusente, true); });

        add(criarFormulario(), BorderLayout.NORTH);

        JTable tabela = new JTable(modelo);
        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        add(sp, BorderLayout.CENTER);

        add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel cartao = Tema.painelCartao();
        cartao.setLayout(new BorderLayout(0, 16));

        JPanel ttlPanel = new JPanel();
        ttlPanel.setLayout(new BoxLayout(ttlPanel, BoxLayout.Y_AXIS));
        ttlPanel.setBackground(Tema.SUPERFICIE);
        ttlPanel.add(Tema.titulo("Controle de Frequencia"));
        JLabel sub = Tema.subtitulo("Registre presencas e acompanhe o percentual por disciplina");
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        ttlPanel.add(sub);
        cartao.add(ttlPanel, BorderLayout.NORTH);

        campoData.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        estilizarCombo(comboAluno);
        estilizarCombo(comboDisciplina);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setBackground(Tema.SUPERFICIE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        g.gridx = 0; g.gridy = 0; g.weightx = 0; grade.add(Tema.rotulo("Aluno"), g);
        g.gridx = 1; grade.add(Tema.rotulo("Disciplina"), g);
        g.gridx = 0; g.gridy = 1; g.weightx = 0.5; grade.add(comboAluno, g);
        g.gridx = 1; grade.add(comboDisciplina, g);

        g.gridx = 0; g.gridy = 2; g.weightx = 0; grade.add(Tema.rotulo("Data (dd/MM/aaaa)"), g);
        g.gridx = 1; grade.add(Tema.rotulo("Presenca"), g);
        g.gridx = 0; g.gridy = 3; g.weightx = 0.5; grade.add(campoData, g);

        JPanel toggles = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toggles.setBackground(Tema.SUPERFICIE);
        toggles.add(btnPresente);
        toggles.add(btnAusente);
        g.gridx = 1; grade.add(toggles, g);

        cartao.add(grade, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.setBackground(Tema.SUPERFICIE);
        acoes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JButton registrar = Tema.botaoPrimario("Registrar");
        JButton verificar = Tema.botaoSecundario("Ver frequencia");
        acoes.add(registrar);
        acoes.add(verificar);
        cartao.add(acoes, BorderLayout.SOUTH);

        registrar.addActionListener(e -> registrar());
        verificar.addActionListener(e -> verificar());
        comboAluno.addActionListener(e -> atualizarTabela());
        comboDisciplina.addActionListener(e -> atualizarTabela());

        return cartao;
    }

    private JPanel criarRodape() {
        JPanel painel = Tema.painelCartao();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT, 16, 0));

        JLabel label = Tema.rotulo("FREQUENCIA ATUAL");
        label.setFont(Tema.FONTE_PEQUENA);
        lblPercentual.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 28));
        lblPercentual.setForeground(Tema.TEXTO);

        JPanel bloco = new JPanel();
        bloco.setLayout(new BoxLayout(bloco, BoxLayout.Y_AXIS));
        bloco.setBackground(Tema.SUPERFICIE);
        bloco.add(label);
        bloco.add(lblPercentual);
        painel.add(bloco);
        return painel;
    }

    private void registrar() {
        try {
            Aluno aluno = (Aluno) comboAluno.getSelectedItem();
            Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
            if (aluno == null || disc == null) {
                JOptionPane.showMessageDialog(this, "Selecione aluno e disciplina.",
                    "Atencao", JOptionPane.WARNING_MESSAGE);
                return;
            }
            LocalDate data = LocalDate.parse(campoData.getText().trim(),
                DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            boolean presente = btnPresente.isSelected();
            gestorFrequencias.registrar(aluno, disc, data, presente);
            atualizarTabela();
            JOptionPane.showMessageDialog(this, "Frequencia registrada!");
        } catch (java.time.format.DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Data invalida. Use o formato dd/MM/aaaa.",
                "Dados invalidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void verificar() {
        Aluno aluno = (Aluno) comboAluno.getSelectedItem();
        Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
        if (aluno == null || disc == null) return;
        double pct = gestorFrequencias.calcularPercentual(aluno, disc);
        lblPercentual.setText(String.format("%.0f%%", pct));
        if (gestorFrequencias.abaixoDoMinimo(aluno, disc)) {
            lblPercentual.setForeground(Tema.PERIGO);
            JOptionPane.showMessageDialog(this,
                String.format("ALERTA: %s esta com %.0f%% de frequencia em %s (minimo %.0f%%).",
                    aluno.getNome(), pct, disc.getNome(), gestorFrequencias.getLimiteMinimo()),
                "Frequencia baixa", JOptionPane.WARNING_MESSAGE);
        } else {
            lblPercentual.setForeground(Tema.SUCESSO);
        }
    }

    private void atualizarTabela() {
        Aluno aluno = (Aluno) comboAluno.getSelectedItem();
        Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
        modelo.setRowCount(0);
        if (aluno == null || disc == null) return;
        for (Frequencia f : gestorFrequencias.listarPorAlunoEDisciplina(aluno, disc)) {
            modelo.addRow(new Object[]{
                f.getData().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")),
                f.getDisciplina().getNome(),
                f.isPresente() ? "Presente" : "Ausente"
            });
        }
        verificar();
    }

    public void atualizarReferencias() {
        comboAluno.removeAllItems();
        for (Aluno a : gestorAlunos.listarTodos()) comboAluno.addItem(a);
        comboDisciplina.removeAllItems();
        for (Disciplina d : repo.getDisciplinas()) comboDisciplina.addItem(d);
    }

    private static JToggleButton criarToggle(String texto, Color cor) {
        JToggleButton b = new JToggleButton(texto);
        b.setFocusPainted(false);
        b.setFont(Tema.FONTE_NORMAL);
        b.setForeground(Tema.TEXTO_FRACO);
        b.setBackground(Tema.SUPERFICIE_2);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Tema.BORDA, 1, true),
            BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        return b;
    }

    private static void atualizarToggle(JToggleButton b, boolean ativo) {
        if (ativo) {
            b.setBackground(Tema.PRIMARIA_ESC);
            b.setForeground(Color.WHITE);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.PRIMARIA, 2, true),
                BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        } else {
            b.setBackground(Tema.SUPERFICIE_2);
            b.setForeground(Tema.TEXTO_FRACO);
            b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Tema.BORDA, 1, true),
                BorderFactory.createEmptyBorder(8, 16, 8, 16)));
        }
    }

    private static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(Tema.SUPERFICIE_2);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE_NORMAL);
    }
}

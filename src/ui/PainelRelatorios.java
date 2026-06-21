package ui;

import model.Aluno;
import model.Turma;
import service.GestorAlunos;
import service.Relatorio;
import service.Repositorio;

import javax.swing.*;
import java.awt.*;

public class PainelRelatorios extends JPanel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final GestorAlunos gestorAlunos = new GestorAlunos();
    private final Relatorio relatorio = new Relatorio();

    private final JComboBox<Aluno> comboAluno = new JComboBox<>();
    private final JComboBox<Turma> comboTurma = new JComboBox<>();
    private final JTextArea area = new JTextArea();

    public PainelRelatorios() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(criarBarra(), BorderLayout.NORTH);

        area.setEditable(false);
        area.setFont(Tema.FONTE_MONO);
        area.setBackground(Tema.SUPERFICIE_2);
        area.setForeground(Tema.TEXTO);
        area.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        area.setLineWrap(false);

        JScrollPane sp = new JScrollPane(area);
        sp.getViewport().setBackground(Tema.SUPERFICIE_2);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        add(sp, BorderLayout.CENTER);

        add(criarRodape(), BorderLayout.SOUTH);
    }

    private JPanel criarBarra() {
        JPanel cartao = Tema.painelCartao();
        cartao.setLayout(new BorderLayout(0, 16));

        JPanel ttlPanel = new JPanel();
        ttlPanel.setLayout(new BoxLayout(ttlPanel, BoxLayout.Y_AXIS));
        ttlPanel.setBackground(Tema.SUPERFICIE);
        ttlPanel.add(Tema.titulo("Relatorios de Desempenho"));
        JLabel sub = Tema.subtitulo("Gere boletins individuais, rankings de turma e listas de situacao");
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        ttlPanel.add(sub);
        cartao.add(ttlPanel, BorderLayout.NORTH);

        estilizarCombo(comboAluno);
        estilizarCombo(comboTurma);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.setBackground(Tema.SUPERFICIE);

        acoes.add(Tema.rotulo("Aluno:"));
        acoes.add(comboAluno);
        JButton btnBoletim = Tema.botaoPrimario("Boletim individual");
        acoes.add(btnBoletim);

        acoes.add(Box.createHorizontalStrut(20));

        acoes.add(Tema.rotulo("Turma:"));
        acoes.add(comboTurma);
        JButton btnRanking = Tema.botaoSecundario("Ranking da turma");
        acoes.add(btnRanking);

        cartao.add(acoes, BorderLayout.CENTER);

        JPanel sub2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        sub2.setBackground(Tema.SUPERFICIE);
        sub2.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JButton btnRecuperacao = Tema.botaoNeutro("Listar recuperacao e reprovados");
        sub2.add(btnRecuperacao);
        cartao.add(sub2, BorderLayout.SOUTH);

        btnBoletim.addActionListener(e -> {
            Aluno a = (Aluno) comboAluno.getSelectedItem();
            if (a == null) { avisarSelecione(); return; }
            area.setText(relatorio.gerarBoletim(a));
            area.setCaretPosition(0);
        });
        btnRanking.addActionListener(e -> {
            Turma t = (Turma) comboTurma.getSelectedItem();
            if (t == null) { avisarSelecione(); return; }
            area.setText(relatorio.gerarRelatorioTurma(t));
            area.setCaretPosition(0);
        });
        btnRecuperacao.addActionListener(e -> {
            area.setText(relatorio.listarRecuperacaoEReprovados());
            area.setCaretPosition(0);
        });

        return cartao;
    }

    private JPanel criarRodape() {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painel.setBackground(Tema.FUNDO);
        JButton exportar = Tema.botaoNeutro("Exportar como .txt");
        painel.add(exportar);

        exportar.addActionListener(e -> {
            if (area.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Gere um relatorio antes de exportar.",
                    "Atencao", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String nome = "relatorio_" + System.currentTimeMillis() + ".txt";
            boolean ok = repo.getGerenciador().exportarTexto(area.getText(), nome);
            JOptionPane.showMessageDialog(this,
                ok ? "Relatorio exportado em: " + repo.getGerenciador().getPasta() + "/" + nome
                   : "Falha ao exportar.",
                ok ? "Exportado" : "Erro",
                ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        });

        return painel;
    }

    private void avisarSelecione() {
        JOptionPane.showMessageDialog(this, "Selecione um item primeiro.",
            "Atencao", JOptionPane.WARNING_MESSAGE);
    }

    public void atualizarReferencias() {
        comboAluno.removeAllItems();
        for (Aluno a : gestorAlunos.listarTodos()) comboAluno.addItem(a);
        comboTurma.removeAllItems();
        for (Turma t : repo.getTurmas()) comboTurma.addItem(t);
    }

    private static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(Tema.SUPERFICIE_2);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE_NORMAL);
    }
}

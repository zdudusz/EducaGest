package ui;

import enums.SituacaoFinal;
import enums.TipoAvaliacao;
import model.*;
import service.GestorAlunos;
import service.GestorAvaliacoes;
import service.Repositorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;

public class PainelAvaliacoes extends JPanel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final GestorAlunos gestorAlunos = new GestorAlunos();
    private final GestorAvaliacoes gestorAvaliacoes = new GestorAvaliacoes();

    private final JComboBox<Aluno> comboAluno = new JComboBox<>();
    private final JComboBox<Disciplina> comboDisciplina = new JComboBox<>();
    private final JComboBox<TipoAvaliacao> comboTipo = new JComboBox<>(TipoAvaliacao.values());
    private final JTextField campoNota = Tema.campo(0);
    private final JTextField campoPeso = Tema.campo(0);

    private final DefaultTableModel modeloNotas =
        new DefaultTableModel(new String[]{"Tipo", "Disciplina", "Nota", "Peso", "Data"}, 0);
    private final JLabel lblMedia    = new JLabel("--");
    private final JLabel lblSituacao = new JLabel("--");

    public PainelAvaliacoes() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(criarFormulario(), BorderLayout.NORTH);

        JTable tabela = new JTable(modeloNotas);
        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        add(sp, BorderLayout.CENTER);

        add(criarRodapeResultado(), BorderLayout.SOUTH);
    }

    private JPanel criarFormulario() {
        JPanel cartao = Tema.painelCartao();
        cartao.setLayout(new BorderLayout(0, 16));

        JPanel ttlPanel = new JPanel();
        ttlPanel.setLayout(new BoxLayout(ttlPanel, BoxLayout.Y_AXIS));
        ttlPanel.setBackground(Tema.SUPERFICIE);
        ttlPanel.add(Tema.titulo("Lancamento de Notas"));
        JLabel sub = Tema.subtitulo("Selecione o aluno, disciplina e tipo de avaliacao");
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        ttlPanel.add(sub);
        cartao.add(ttlPanel, BorderLayout.NORTH);

        estilizarCombo(comboAluno);
        estilizarCombo(comboDisciplina);
        estilizarCombo(comboTipo);

        JPanel grade = new JPanel(new GridBagLayout());
        grade.setBackground(Tema.SUPERFICIE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        // Linha 0: Aluno | Disciplina
        g.gridx = 0; g.gridy = 0; g.weightx = 0; grade.add(Tema.rotulo("Aluno"), g);
        g.gridx = 1; grade.add(Tema.rotulo("Disciplina"), g);
        g.gridx = 0; g.gridy = 1; g.weightx = 0.5; grade.add(comboAluno, g);
        g.gridx = 1; grade.add(comboDisciplina, g);

        // Linha 1: Tipo | Nota | Peso
        g.gridx = 0; g.gridy = 2; g.weightx = 0; grade.add(Tema.rotulo("Tipo de avaliacao"), g);
        g.gridx = 1; grade.add(Tema.rotulo("Nota (0-10)"), g);
        g.gridx = 2; grade.add(Tema.rotulo("Peso"), g);
        g.gridx = 0; g.gridy = 3; g.weightx = 0.34; grade.add(comboTipo, g);
        g.gridx = 1; g.weightx = 0.33; grade.add(campoNota, g);
        g.gridx = 2; grade.add(campoPeso, g);

        cartao.add(grade, BorderLayout.CENTER);

        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.setBackground(Tema.SUPERFICIE);
        acoes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        JButton lancar = Tema.botaoPrimario("Lancar nota");
        JButton calcular = Tema.botaoSecundario("Calcular media");
        acoes.add(lancar);
        acoes.add(calcular);
        cartao.add(acoes, BorderLayout.SOUTH);

        lancar.addActionListener(e -> lancarNota());
        calcular.addActionListener(e -> calcular());
        comboAluno.addActionListener(e -> atualizarNotas());
        comboDisciplina.addActionListener(e -> atualizarNotas());

        return cartao;
    }

    private JPanel criarRodapeResultado() {
        JPanel painel = Tema.painelCartao();
        painel.setLayout(new FlowLayout(FlowLayout.LEFT, 32, 0));

        JLabel mLabel = Tema.rotulo("MEDIA");
        mLabel.setFont(Tema.FONTE_PEQUENA);
        lblMedia.setFont(new Font(Tema.FONTE_FAMILIA, Font.BOLD, 28));
        lblMedia.setForeground(Tema.TEXTO);

        JLabel sLabel = Tema.rotulo("SITUACAO");
        sLabel.setFont(Tema.FONTE_PEQUENA);
        lblSituacao.setFont(Tema.FONTE_SUBTITULO);
        lblSituacao.setForeground(Tema.TEXTO_FRACO);

        JPanel mPanel = new JPanel();
        mPanel.setLayout(new BoxLayout(mPanel, BoxLayout.Y_AXIS));
        mPanel.setBackground(Tema.SUPERFICIE);
        mPanel.add(mLabel);
        mPanel.add(lblMedia);

        JPanel sPanel = new JPanel();
        sPanel.setLayout(new BoxLayout(sPanel, BoxLayout.Y_AXIS));
        sPanel.setBackground(Tema.SUPERFICIE);
        sPanel.add(sLabel);
        sPanel.add(lblSituacao);

        painel.add(mPanel);
        painel.add(sPanel);
        return painel;
    }

    private void lancarNota() {
        try {
            Aluno aluno = (Aluno) comboAluno.getSelectedItem();
            Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
            if (aluno == null || disc == null) {
                JOptionPane.showMessageDialog(this, "Selecione aluno e disciplina.",
                    "Atencao", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double nota = Double.parseDouble(campoNota.getText().trim().replace(",", "."));
            double peso = Double.parseDouble(campoPeso.getText().trim().replace(",", "."));
            TipoAvaliacao tipo = (TipoAvaliacao) comboTipo.getSelectedItem();
            Avaliacao av = criarAvaliacao(tipo, disc, aluno, peso, nota);
            gestorAvaliacoes.lancar(av);
            campoNota.setText("");
            campoPeso.setText("");
            atualizarNotas();
            JOptionPane.showMessageDialog(this, "Nota lancada com sucesso!");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Nota e peso devem ser numeros validos.",
                "Dados invalidos", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Dados invalidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Avaliacao criarAvaliacao(TipoAvaliacao tipo, Disciplina disc, Aluno aluno,
                                     double peso, double nota) {
        LocalDate hoje = LocalDate.now();
        switch (tipo) {
            case TRABALHO:   return new Trabalho(disc, aluno, hoje, peso, nota, true);
            case SEMINARIO:  return new Seminario(disc, aluno, hoje, peso, nota, 3);
            default:         return new Prova(disc, aluno, hoje, peso, nota);
        }
    }

    private void calcular() {
        Aluno aluno = (Aluno) comboAluno.getSelectedItem();
        Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
        if (aluno == null || disc == null) return;
        double media = gestorAvaliacoes.calcularMedia(aluno, disc);
        SituacaoFinal sit = gestorAvaliacoes.situacaoNaDisciplina(aluno, disc);
        lblMedia.setText(String.format("%.2f", media));
        lblSituacao.setText(sit.toString());
        lblSituacao.setForeground(corDaSituacao(sit));
    }

    private Color corDaSituacao(SituacaoFinal sit) {
        switch (sit) {
            case APROVADO:    return Tema.SUCESSO;
            case RECUPERACAO: return Tema.ALERTA;
            case REPROVADO:   return Tema.PERIGO;
            default:          return Tema.TEXTO_FRACO;
        }
    }

    private void atualizarNotas() {
        Aluno aluno = (Aluno) comboAluno.getSelectedItem();
        Disciplina disc = (Disciplina) comboDisciplina.getSelectedItem();
        modeloNotas.setRowCount(0);
        if (aluno == null || disc == null) return;
        for (Avaliacao av : gestorAvaliacoes.listarPorAlunoEDisciplina(aluno, disc)) {
            modeloNotas.addRow(new Object[]{
                av.getTipo(), av.getDisciplina().getNome(),
                String.format("%.1f", av.getNota()), av.getPesoNota(),
                av.getDataAplicacao()
            });
        }
        calcular();
    }

    public void atualizarReferencias() {
        comboAluno.removeAllItems();
        for (Aluno a : gestorAlunos.listarTodos()) comboAluno.addItem(a);
        comboDisciplina.removeAllItems();
        for (Disciplina d : repo.getDisciplinas()) comboDisciplina.addItem(d);
    }

    private static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(Tema.SUPERFICIE_2);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE_NORMAL);
    }
}

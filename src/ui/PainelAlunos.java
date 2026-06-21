package ui;

import enums.StatusAluno;
import enums.Turno;
import model.Aluno;
import service.GestorAlunos;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class PainelAlunos extends JPanel {

    private final GestorAlunos gestor = new GestorAlunos();

    private final JTextField campoNome      = Tema.campo(0);
    private final JTextField campoMatricula = Tema.campo(0);
    private final JTextField campoCpf       = Tema.campo(0);
    private final JTextField campoEmail     = Tema.campo(0);
    private final JTextField campoTelefone  = Tema.campo(0);
    private final JComboBox<Turno> comboTurno = new JComboBox<>(Turno.values());
    private final JComboBox<StatusAluno> comboStatus = new JComboBox<>(StatusAluno.values());

    private final JTextField campoBusca = Tema.campo(0);
    private final JComboBox<String> comboFiltroTurno =
            new JComboBox<>(new String[]{"Todos os turnos", "MANHA", "TARDE", "NOITE"});

    private final DefaultTableModel modeloTabela;
    private final JTable tabela;

    private Aluno alunoEmEdicao = null;
    private final JButton btnSalvar = Tema.botaoPrimario("Cadastrar");
    private final JButton btnLimpar = Tema.botaoNeutro("Limpar");
    private final JButton btnRemover = Tema.botaoPerigo("Remover");

    public PainelAlunos() {
        setLayout(new BorderLayout(0, 16));
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        add(criarFormulario(), BorderLayout.NORTH);

        String[] colunas = {"Nome", "Matricula", "CPF", "Turno", "Situacao", "E-mail"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modeloTabela);
        Tema.estilizarTabela(tabela);

        JScrollPane scroll = new JScrollPane(tabela);
        scroll.setBackground(Tema.SUPERFICIE);
        scroll.getViewport().setBackground(Tema.SUPERFICIE);
        scroll.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));
        add(scroll, BorderLayout.CENTER);

        add(criarRodape(), BorderLayout.SOUTH);

        configurarEventos();
        atualizarTabela(gestor.listarTodos());
    }

    private JPanel criarFormulario() {
        JPanel cartao = Tema.painelCartao();
        cartao.setLayout(new BorderLayout(0, 16));

        // Cabecalho
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBackground(Tema.SUPERFICIE);
        JLabel ttl = Tema.titulo("Gestao de Alunos");
        JLabel sub = Tema.subtitulo("Cadastre, edite e gerencie os alunos da instituicao");
        sub.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        JPanel ttlPanel = new JPanel();
        ttlPanel.setLayout(new BoxLayout(ttlPanel, BoxLayout.Y_AXIS));
        ttlPanel.setBackground(Tema.SUPERFICIE);
        ttlPanel.add(ttl);
        ttlPanel.add(sub);
        cabecalho.add(ttlPanel, BorderLayout.CENTER);
        cartao.add(cabecalho, BorderLayout.NORTH);

        // Grade de campos — 3 colunas de pares (label+campo)
        JPanel grade = new JPanel(new GridBagLayout());
        grade.setBackground(Tema.SUPERFICIE);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        addCampoVertical(grade, g, 0, 0, "Nome completo", campoNome);
        addCampoVertical(grade, g, 1, 0, "Matricula", campoMatricula);
        addCampoVertical(grade, g, 2, 0, "CPF", campoCpf);

        addCampoVertical(grade, g, 0, 2, "E-mail", campoEmail);
        addCampoVertical(grade, g, 1, 2, "Telefone (9 dig. comeca com 9)", campoTelefone);

        // Combos
        g.gridx = 2; g.gridy = 2; g.weightx = 0;
        grade.add(Tema.rotulo("Turno"), g);
        g.gridy = 3; g.weightx = 0.33;
        estilizarCombo(comboTurno);
        grade.add(comboTurno, g);

        g.gridx = 0; g.gridy = 4; g.weightx = 0;
        grade.add(Tema.rotulo("Situacao"), g);
        g.gridy = 5; g.weightx = 0.33;
        estilizarCombo(comboStatus);
        grade.add(comboStatus, g);

        cartao.add(grade, BorderLayout.CENTER);

        // Acoes
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoes.setBackground(Tema.SUPERFICIE);
        acoes.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
        acoes.add(btnSalvar);
        acoes.add(btnLimpar);
        cartao.add(acoes, BorderLayout.SOUTH);

        return cartao;
    }

    private void addCampoVertical(JPanel p, GridBagConstraints g,
                                   int col, int row, String label, JComponent campo) {
        g.gridx = col; g.gridy = row; g.weightx = 0;
        p.add(Tema.rotulo(label), g);
        g.gridy = row + 1; g.weightx = 0.33;
        p.add(campo, g);
    }

    private JPanel criarRodape() {
        JPanel painel = new JPanel(new BorderLayout(8, 0));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));

        JPanel busca = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        busca.setBackground(Tema.FUNDO);
        busca.add(Tema.rotulo("Buscar por nome:"));
        campoBusca.setPreferredSize(new Dimension(200, 36));
        busca.add(campoBusca);
        estilizarCombo(comboFiltroTurno);
        busca.add(comboFiltroTurno);
        JButton btnBuscar = Tema.botaoSecundario("Buscar");
        JButton btnTodos = Tema.botaoNeutro("Todos");
        busca.add(btnBuscar);
        busca.add(btnTodos);

        painel.add(busca, BorderLayout.WEST);
        painel.add(btnRemover, BorderLayout.EAST);

        btnBuscar.addActionListener(e -> executarBusca());
        campoBusca.addActionListener(e -> executarBusca());
        btnTodos.addActionListener(e -> {
            campoBusca.setText("");
            comboFiltroTurno.setSelectedIndex(0);
            atualizarTabela(gestor.listarTodos());
        });

        return painel;
    }

    private void configurarEventos() {
        btnSalvar.addActionListener(e -> salvar());
        btnLimpar.addActionListener(e -> limparFormulario());
        btnRemover.addActionListener(e -> removerSelecionado());

        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0)
                carregarParaEdicao();
        });
    }

    private void salvar() {
        try {
            String nome = campoNome.getText();
            String matricula = campoMatricula.getText();
            String cpf = campoCpf.getText();
            String email = campoEmail.getText();
            String telefone = campoTelefone.getText();
            Turno turno = (Turno) comboTurno.getSelectedItem();
            StatusAluno status = (StatusAluno) comboStatus.getSelectedItem();

            if (alunoEmEdicao == null) {
                gestor.cadastrar(nome, matricula, cpf, email, telefone, turno, status);
                JOptionPane.showMessageDialog(this, "Aluno cadastrado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            } else {
                gestor.editar(alunoEmEdicao, nome, cpf, email, telefone, turno, status);
                JOptionPane.showMessageDialog(this, "Dados atualizados com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
            }
            limparFormulario();
            atualizarTabela(gestor.listarTodos());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                "Dados invalidos", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void carregarParaEdicao() {
        int linha = tabela.getSelectedRow();
        String matricula = (String) modeloTabela.getValueAt(linha, 1);
        Aluno aluno = gestor.buscarPorMatricula(matricula);
        if (aluno == null) return;
        alunoEmEdicao = aluno;
        campoNome.setText(aluno.getNome());
        campoMatricula.setText(aluno.getMatricula());
        campoMatricula.setEditable(false);
        campoCpf.setText(aluno.getCpf());
        campoEmail.setText(aluno.getEmail());
        campoTelefone.setText(aluno.getTelefone());
        comboTurno.setSelectedItem(aluno.getTurno());
        comboStatus.setSelectedItem(aluno.getSituacao());
        btnSalvar.setText("Salvar alteracoes");
    }

    private void removerSelecionado() {
        int linha = tabela.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um aluno na tabela.",
                "Atencao", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String matricula = (String) modeloTabela.getValueAt(linha, 1);
        Aluno aluno = gestor.buscarPorMatricula(matricula);
        if (aluno == null) return;
        int op = JOptionPane.showConfirmDialog(this,
            "Remover o aluno " + aluno.getNome() + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            gestor.remover(aluno);
            limparFormulario();
            atualizarTabela(gestor.listarTodos());
        }
    }

    private void executarBusca() {
        String termo = campoBusca.getText();
        Turno filtro = null;
        String sel = (String) comboFiltroTurno.getSelectedItem();
        if (sel != null && !sel.startsWith("Todos")) filtro = Turno.valueOf(sel);
        atualizarTabela(gestor.buscarPorNomeETurno(termo, filtro));
    }

    private void limparFormulario() {
        alunoEmEdicao = null;
        campoNome.setText("");
        campoMatricula.setText("");
        campoMatricula.setEditable(true);
        campoCpf.setText("");
        campoEmail.setText("");
        campoTelefone.setText("");
        comboTurno.setSelectedIndex(0);
        comboStatus.setSelectedIndex(0);
        btnSalvar.setText("Cadastrar");
        tabela.clearSelection();
    }

    private void atualizarTabela(ArrayList<Aluno> alunos) {
        modeloTabela.setRowCount(0);
        for (Aluno a : alunos) {
            modeloTabela.addRow(new Object[]{
                a.getNome(), a.getMatricula(), a.getCpf(),
                a.getTurno(), a.getSituacao(), a.getEmail()
            });
        }
    }

    private static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(Tema.SUPERFICIE_2);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE_NORMAL);
    }

    // Mantido para compatibilidade com outros paineis
    public static void estilizarTabela(JTable tabela) {
        Tema.estilizarTabela(tabela);
    }
}

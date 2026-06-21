package ui;

import enums.Turno;
import model.*;
import service.GestorAlunos;
import service.Repositorio;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PainelAcademico extends JPanel {

    private final Repositorio repo = Repositorio.getInstancia();
    private final GestorAlunos gestorAlunos = new GestorAlunos();

    public PainelAcademico() {
        setLayout(new BorderLayout());
        setBackground(Tema.FUNDO);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(Tema.FONTE_SUBTITULO);
        abas.setBackground(Tema.FUNDO);
        abas.addTab("Professores", criarAbaProfessores());
        abas.addTab("Disciplinas", criarAbaDisciplinas());
        abas.addTab("Turmas", criarAbaTurmas());
        add(abas, BorderLayout.CENTER);
    }

    // ============ Professores ============
    private final DefaultTableModel modeloProf =
        new DefaultTableModel(new String[]{"Nome", "Registro", "CPF", "E-mail"}, 0);

    private JPanel criarAbaProfessores() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JTextField nome     = Tema.campo(0);
        JTextField registro = Tema.campo(0);
        JTextField cpf      = Tema.campo(0);
        JTextField email    = Tema.campo(0);
        JTextField telefone = Tema.campo(0);
        JPasswordField senha = Tema.campoSenha(0);

        JPanel form = Tema.painelCartao();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        // Titulo
        g.gridx = 0; g.gridy = 0; g.gridwidth = 4; g.weightx = 0;
        JLabel ttl = Tema.titulo("Cadastro de Professores");
        form.add(ttl, g);
        g.gridy = 1;
        form.add(Tema.subtitulo("Preencha os dados e defina uma senha de acesso"), g);
        g.gridwidth = 1;
        g.gridy = 2;
        form.add(Box.createVerticalStrut(8), g);

        // Linha 1: Nome + Registro
        adicionarPar(form, g, 0, 3, "Nome completo", nome, "Registro", registro);
        // Linha 2: CPF + Telefone
        adicionarPar(form, g, 0, 5, "CPF", cpf, "Telefone (9 dig. comeca com 9)", telefone);
        // Linha 3: Email + Senha
        adicionarPar(form, g, 0, 7, "E-mail", email, "Senha (min. 6 caracteres)", senha);

        JButton add = Tema.botaoPrimario("Cadastrar professor");
        g.gridx = 0; g.gridy = 9; g.gridwidth = 2; g.weightx = 0;
        form.add(add, g);

        JTable tabela = new JTable(modeloProf);
        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));

        add.addActionListener(e -> {
            try {
                String pwd = new String(senha.getPassword());
                if (pwd.trim().isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Defina uma senha para o professor.",
                        "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (pwd.length() < 6) {
                    JOptionPane.showMessageDialog(this, "A senha deve ter no minimo 6 caracteres.",
                        "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String cpfDigitos = cpf.getText().replaceAll("[^0-9]", "");
                String regStr = registro.getText().trim();
                for (Professor existente : repo.getProfessores()) {
                    if (existente.getCpf().replaceAll("[^0-9]", "").equals(cpfDigitos) && !cpfDigitos.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Ja existe um professor cadastrado com este CPF.",
                            "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    if (existente.getRegistro().equalsIgnoreCase(regStr) && !regStr.isEmpty()) {
                        JOptionPane.showMessageDialog(this, "Ja existe um professor com o registro '" + regStr + "'.",
                            "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                Professor p = new Professor(nome.getText(), regStr,
                    cpf.getText(), email.getText(), telefone.getText(), pwd);
                repo.getProfessores().add(p);
                repo.getGerenciador().registrarLog("Professor cadastrado: " + p.getNome());
                nome.setText(""); registro.setText(""); cpf.setText("");
                email.setText(""); telefone.setText(""); senha.setText("");
                recarregarProfessores();
                JOptionPane.showMessageDialog(this, "Professor cadastrado com sucesso!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dados invalidos", JOptionPane.WARNING_MESSAGE);
            }
        });

        painel.add(form, BorderLayout.NORTH);
        painel.add(sp, BorderLayout.CENTER);
        recarregarProfessores();
        return painel;
    }

    private void recarregarProfessores() {
        modeloProf.setRowCount(0);
        for (Professor p : repo.getProfessores())
            modeloProf.addRow(new Object[]{p.getNome(), p.getRegistro(), p.getCpf(), p.getEmail()});
    }

    // ============ Disciplinas ============
    private final DefaultTableModel modeloDisc =
        new DefaultTableModel(new String[]{"Codigo", "Nome", "Carga", "Professor"}, 0);
    private JComboBox<Professor> comboProfDisc;

    private JPanel criarAbaDisciplinas() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JTextField codigo = Tema.campo(0);
        JTextField nome   = Tema.campo(0);
        JTextField carga  = Tema.campo(0);
        comboProfDisc = new JComboBox<>();
        estilizarCombo(comboProfDisc);

        JPanel form = Tema.painelCartao();
        form.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 4; g.weightx = 0;
        form.add(Tema.titulo("Cadastro de Disciplinas"), g);
        g.gridy = 1;
        form.add(Tema.subtitulo("Vincule cada disciplina a um professor responsavel"), g);
        g.gridwidth = 1; g.gridy = 2;
        form.add(Box.createVerticalStrut(8), g);

        adicionarPar(form, g, 0, 3, "Codigo", codigo, "Nome da disciplina", nome);

        g.gridx = 0; g.gridy = 5; g.weightx = 0; form.add(Tema.rotulo("Carga horaria (horas)"), g);
        g.gridy = 6; g.weightx = 0.5; form.add(carga, g);
        g.gridx = 1; g.gridy = 5; g.weightx = 0; form.add(Tema.rotulo("Professor responsavel"), g);
        g.gridy = 6; g.weightx = 0.5; form.add(comboProfDisc, g);

        JButton add = Tema.botaoPrimario("Cadastrar disciplina");
        g.gridx = 0; g.gridy = 7; g.gridwidth = 2; g.weightx = 0;
        form.add(add, g);

        JTable tabela = new JTable(modeloDisc);
        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));

        add.addActionListener(e -> {
            try {
                Professor prof = (Professor) comboProfDisc.getSelectedItem();
                if (prof == null) {
                    JOptionPane.showMessageDialog(this, "Selecione um professor responsavel pela disciplina.",
                        "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int ch = Integer.parseInt(carga.getText().trim());
                Disciplina d = new Disciplina(codigo.getText(), nome.getText(), ch, prof);
                repo.getDisciplinas().add(d);
                repo.getGerenciador().registrarLog("Disciplina cadastrada: " + d.getCodigo());
                codigo.setText(""); nome.setText(""); carga.setText("");
                recarregarDisciplinas();
                JOptionPane.showMessageDialog(this, "Disciplina cadastrada com sucesso!");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Carga horaria deve ser um numero inteiro.",
                    "Dados invalidos", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dados invalidos", JOptionPane.WARNING_MESSAGE);
            }
        });

        painel.add(form, BorderLayout.NORTH);
        painel.add(sp, BorderLayout.CENTER);
        recarregarDisciplinas();
        return painel;
    }

    private void recarregarDisciplinas() {
        modeloDisc.setRowCount(0);
        for (Disciplina d : repo.getDisciplinas()) {
            String prof = d.getProfessor() != null ? d.getProfessor().getNome() : "-";
            modeloDisc.addRow(new Object[]{d.getCodigo(), d.getNome(), d.getCargaHoraria(), prof});
        }
        atualizarCombosProfessores();
    }

    private void atualizarCombosProfessores() {
        if (comboProfDisc != null) {
            comboProfDisc.removeAllItems();
            for (Professor p : repo.getProfessores()) comboProfDisc.addItem(p);
        }
    }

    // ============ Turmas ============
    private final DefaultTableModel modeloTurma =
        new DefaultTableModel(new String[]{"Codigo", "Disciplina", "Turno", "Qtd. alunos"}, 0);
    private JComboBox<Disciplina> comboDiscTurma;
    private JComboBox<Turma> comboTurmaMatricula;
    private JComboBox<Aluno> comboAlunoMatricula;

    private JPanel criarAbaTurmas() {
        JPanel painel = new JPanel(new BorderLayout(0, 14));
        painel.setBackground(Tema.FUNDO);
        painel.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));

        JTextField codigo = Tema.campo(0);
        comboDiscTurma = new JComboBox<>();
        estilizarCombo(comboDiscTurma);
        JComboBox<Turno> turno = new JComboBox<>(Turno.values());
        estilizarCombo(turno);

        JPanel formTurma = Tema.painelCartao();
        formTurma.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(4, 6, 4, 6);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;

        g.gridx = 0; g.gridy = 0; g.gridwidth = 4; g.weightx = 0;
        formTurma.add(Tema.titulo("Criacao de Turmas"), g);
        g.gridy = 1;
        formTurma.add(Tema.subtitulo("Crie turmas e matricule alunos"), g);
        g.gridwidth = 1; g.gridy = 2;
        formTurma.add(Box.createVerticalStrut(8), g);

        adicionarPar(formTurma, g, 0, 3, "Codigo da turma", codigo, "Disciplina", comboDiscTurma);

        g.gridx = 0; g.gridy = 5; g.weightx = 0; formTurma.add(Tema.rotulo("Turno"), g);
        g.gridy = 6; g.weightx = 0.5; formTurma.add(turno, g);

        JButton addTurma = Tema.botaoPrimario("Criar turma");
        g.gridx = 0; g.gridy = 7; g.gridwidth = 2; g.weightx = 0;
        formTurma.add(addTurma, g);

        // Matricula de alunos
        comboTurmaMatricula = new JComboBox<>();
        comboAlunoMatricula = new JComboBox<>();
        estilizarCombo(comboTurmaMatricula);
        estilizarCombo(comboAlunoMatricula);

        JPanel panMatricula = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panMatricula.setBackground(Tema.SUPERFICIE);
        panMatricula.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
        panMatricula.add(Tema.subtitulo("Matricular:"));
        panMatricula.add(comboAlunoMatricula);
        panMatricula.add(Tema.rotulo("na turma:"));
        panMatricula.add(comboTurmaMatricula);
        JButton btnMatricular = Tema.botaoSecundario("Matricular");
        panMatricula.add(btnMatricular);

        g.gridx = 0; g.gridy = 8; g.gridwidth = 4;
        formTurma.add(Tema.separador(), g);
        g.gridy = 9;
        formTurma.add(panMatricula, g);

        JTable tabela = new JTable(modeloTurma);
        Tema.estilizarTabela(tabela);
        JScrollPane sp = new JScrollPane(tabela);
        sp.getViewport().setBackground(Tema.SUPERFICIE);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDA, 1, true));

        addTurma.addActionListener(e -> {
            try {
                Disciplina d = (Disciplina) comboDiscTurma.getSelectedItem();
                if (d == null) {
                    JOptionPane.showMessageDialog(this, "Selecione uma disciplina para a turma.",
                        "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String codigoStr = codigo.getText().trim().toUpperCase();
                for (Turma existente : repo.getTurmas()) {
                    if (existente.getCodigo().equalsIgnoreCase(codigoStr)) {
                        JOptionPane.showMessageDialog(this, "Ja existe uma turma com o codigo '" + codigoStr + "'.",
                            "Dados invalidos", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                }
                Turno t = (Turno) turno.getSelectedItem();
                Turma turmaObj = new Turma(codigoStr, d, t);
                repo.getTurmas().add(turmaObj);
                repo.getGerenciador().registrarLog("Turma criada: " + turmaObj.getCodigo());
                codigo.setText("");
                recarregarTurmas();
                JOptionPane.showMessageDialog(this, "Turma criada com sucesso!");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dados invalidos", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnMatricular.addActionListener(e -> {
            Turma turmaM = (Turma) comboTurmaMatricula.getSelectedItem();
            Aluno aluno = (Aluno) comboAlunoMatricula.getSelectedItem();
            if (turmaM == null || aluno == null) {
                JOptionPane.showMessageDialog(this, "Selecione aluno e turma.",
                    "Atencao", JOptionPane.WARNING_MESSAGE);
                return;
            }
            turmaM.matricularAluno(aluno);
            repo.getGerenciador().registrarLog("Aluno " + aluno.getMatricula()
                + " matriculado na turma " + turmaM.getCodigo());
            recarregarTurmas();
            JOptionPane.showMessageDialog(this, aluno.getNome() + " matriculado(a) em " + turmaM.getCodigo());
        });

        painel.add(formTurma, BorderLayout.NORTH);
        painel.add(sp, BorderLayout.CENTER);
        recarregarTurmas();
        return painel;
    }

    private void recarregarTurmas() {
        modeloTurma.setRowCount(0);
        for (Turma t : repo.getTurmas()) {
            String disc = t.getDisciplina() != null ? t.getDisciplina().getNome() : "-";
            modeloTurma.addRow(new Object[]{t.getCodigo(), disc, t.getTurno(), t.getQuantidadeAlunos()});
        }
        atualizarCombosTurmas();
    }

    private void atualizarCombosTurmas() {
        if (comboDiscTurma != null) {
            comboDiscTurma.removeAllItems();
            for (Disciplina d : repo.getDisciplinas()) comboDiscTurma.addItem(d);
        }
        if (comboTurmaMatricula != null) {
            comboTurmaMatricula.removeAllItems();
            for (Turma t : repo.getTurmas()) comboTurmaMatricula.addItem(t);
        }
        if (comboAlunoMatricula != null) {
            comboAlunoMatricula.removeAllItems();
            for (Aluno a : gestorAlunos.listarTodos()) comboAlunoMatricula.addItem(a);
        }
    }

    // Util: adiciona par de colunas (label+campo) lado a lado
    private void adicionarPar(JPanel p, GridBagConstraints g,
                               int startCol, int startRow,
                               String r1, JComponent c1, String r2, JComponent c2) {
        g.gridx = startCol; g.gridy = startRow; g.weightx = 0; p.add(Tema.rotulo(r1), g);
        g.gridy = startRow + 1; g.weightx = 0.5; p.add(c1, g);
        g.gridx = startCol + 1; g.gridy = startRow; g.weightx = 0; p.add(Tema.rotulo(r2), g);
        g.gridy = startRow + 1; g.weightx = 0.5; p.add(c2, g);
    }

    private static void estilizarCombo(JComboBox<?> c) {
        c.setBackground(Tema.SUPERFICIE_2);
        c.setForeground(Tema.TEXTO);
        c.setFont(Tema.FONTE_NORMAL);
    }

    public void atualizarReferencias() {
        recarregarProfessores();
        recarregarDisciplinas();
        recarregarTurmas();
    }
}

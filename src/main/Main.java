package main;

import service.Repositorio;
import ui.TelaLogin;
import ui.Tema;

import javax.swing.*;

/**
 * Ponto de entrada do sistema EducaGest.
 * Carrega os dados persistidos e inicializa a tela de login (seleção de perfil).
 */
public class Main {

    public static void main(String[] args) {
        // Aplica o tema visual (Dark Mode) antes de criar qualquer componente
        Tema.aplicarLookAndFeel();

        // Carrega os dados existentes (singleton inicializa o repositório)
        Repositorio.getInstancia();

        // Inicializa a GUI na Event Dispatch Thread (boa prática Swing)
        SwingUtilities.invokeLater(() -> {
            TelaLogin login = new TelaLogin();
            login.setVisible(true);
        });
    }
}

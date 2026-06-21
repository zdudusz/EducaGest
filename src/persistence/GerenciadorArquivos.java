package persistence;

import java.io.*;
import java.util.ArrayList;

/**
 * Responsável pela leitura e escrita de todas as entidades em arquivos .ser
 * usando ObjectOutputStream / ObjectInputStream.
 */
public class GerenciadorArquivos {

    private static final String PASTA = "dados";

    public GerenciadorArquivos() {
        File pasta = new File(PASTA);
        if (!pasta.exists()) {
            pasta.mkdirs();
        }
    }

    private String caminho(String arquivo) {
        return PASTA + File.separator + arquivo;
    }

    /**
     * Salva uma lista de objetos serializáveis no arquivo informado.
     */
    public <T extends Serializable> void salvar(ArrayList<T> lista, String arquivo) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(caminho(arquivo)))) {
            oos.writeObject(lista);
        } catch (IOException e) {
            System.err.println("Erro ao salvar " + arquivo + ": " + e.getMessage());
        }
    }

    /**
     * Carrega uma lista de objetos do arquivo. Retorna lista vazia se o
     * arquivo não existir ou houver erro de leitura (try-catch obrigatório).
     */
    @SuppressWarnings("unchecked")
    public <T extends Serializable> ArrayList<T> carregar(String arquivo) {
        File f = new File(caminho(arquivo));
        if (!f.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            Object obj = ois.readObject();
            if (obj instanceof ArrayList) {
                return (ArrayList<T>) obj;
            }
            return new ArrayList<>();
        } catch (FileNotFoundException e) {
            System.err.println("Arquivo não encontrado: " + arquivo);
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Erro ao carregar " + arquivo + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    /**
     * Acrescenta uma linha a um arquivo de log de texto.
     */
    public void registrarLog(String mensagem) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho("log.txt"), true))) {
            pw.println("[" + java.time.LocalDateTime.now() + "] " + mensagem);
        } catch (IOException e) {
            System.err.println("Erro ao gravar log: " + e.getMessage());
        }
    }

    /**
     * Exporta um texto qualquer (ex.: boletim) para um arquivo .txt.
     */
    public boolean exportarTexto(String conteudo, String nomeArquivo) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(caminho(nomeArquivo)))) {
            pw.print(conteudo);
            return true;
        } catch (IOException e) {
            System.err.println("Erro ao exportar texto: " + e.getMessage());
            return false;
        }
    }

    public String getPasta() {
        return PASTA;
    }
}


import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import javax.imageio.ImageIO;

public class ImagemLivro {

    private static final long TAMANHO_MAXIMO = 5 * 1024 * 1024;

    private static final String PASTA_CAPAS = "imagens/livros";

    public static String salvarImagem(File arquivoOrigem) throws IOException {

        // Verifica se o arquivo existe
        if (arquivoOrigem == null || !arquivoOrigem.isFile()) {
            throw new IOException("Arquivo de imagem não encontrado.");
        }

        // Verifica o tamanho da imagem
        if (Files.size(arquivoOrigem.toPath()) > TAMANHO_MAXIMO) {
            throw new IOException("A imagem não pode ultrapassar 5 MB.");
        }

        // Verifica se o arquivo é uma imagem válida
        BufferedImage imagem = ImageIO.read(arquivoOrigem);

        if (imagem == null) {
            throw new IOException("O arquivo selecionado não é uma imagem válida.");
        }

        // Cria a pasta de destino
        Path pasta = Paths.get(PASTA_CAPAS);
        Files.createDirectories(pasta);

        // Gera um nome único para a imagem
        String nomeArquivo = UUID.randomUUID().toString() + ".png";

        // Define o destino
        Path destino = pasta.resolve(nomeArquivo);

        // Salva a imagem em formato PNG
        boolean salvou = ImageIO.write(imagem, "png", destino.toFile());

        if (!salvou) {
            throw new IOException("Não foi possível salvar a imagem.");
        }

        // Retorna o caminho relativo
        return PASTA_CAPAS + "/" + nomeArquivo;
    }
}

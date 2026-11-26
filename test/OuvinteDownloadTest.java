import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class OuvinteDownloadTest {
    @TempDir Path diretorioTemporario;

    @Test void apenasPremiumBaixaArquivoERecusaSobrescreverDestino() throws IOException {
        Path origem = diretorioTemporario.resolve("faixa.mp3");
        Path destino = diretorioTemporario.resolve("downloads").resolve("musica-1.mp3");
        Files.createDirectories(destino.getParent());
        Files.writeString(origem, "conteudo de teste");
        Musica musica = new Musica(1, "Faixa", 100, "mp3", origem.toString(), "Artista");
        Ouvinte gratuito = criarOuvinte(new Plano("Gratuito", false, 6));
        Ouvinte premium = criarOuvinte(new Plano("Premium", true, 999));

        assertFalse(gratuito.baixar(musica));
        assertFalse(gratuito.baixar(musica, destino));
        assertTrue(premium.baixar(musica, destino));
        assertEquals("conteudo de teste", Files.readString(destino));
        assertThrows(FileAlreadyExistsException.class, () -> premium.baixar(musica, destino));
    }

    private Ouvinte criarOuvinte(Plano plano) {
        return new Ouvinte(1, "Ana", "ana@example.com", PasswordUtils.gerarHash("senha123"), plano);
    }
}

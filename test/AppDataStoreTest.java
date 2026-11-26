import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AppDataStoreTest {
    @TempDir Path diretorioTemporario;

    @Test void preservaRelacionamentosDeSeguimentoDeContasBloqueadas() throws Exception {
        Ouvinte ouvinte = new Ouvinte(1, "Ana", "ana@example.com",
                PasswordUtils.gerarHash("senha123"), new Plano("Gratuito", false, 6));
        Cantor cantor = new Cantor(2, "Caio", "caio@example.com",
                PasswordUtils.gerarHash("senha123"), new Plano("Gratuito", false, 6), "Caio");
        assertTrue(ouvinte.seguir(cantor));
        cantor.setBloqueado(true);

        AppDataStore armazenamento = new AppDataStore(diretorioTemporario.resolve("spotyjs.json"));
        armazenamento.salvar(List.of(ouvinte, cantor), List.of());
        ouvinte.setNome("Ana Maria");
        armazenamento.salvar(List.of(ouvinte, cantor), List.of());
        AppDataStore.Dados dados = armazenamento.carregar();
        Usuario ouvinteCarregado = dados.usuarios.stream().filter(u -> u.getId() == 1).findFirst().orElseThrow();
        Usuario cantorCarregado = dados.usuarios.stream().filter(u -> u.getId() == 2).findFirst().orElseThrow();

        assertEquals("Ana Maria", ouvinteCarregado.getNome());
        assertTrue(cantorCarregado.isBloqueado());
        assertTrue(ouvinteCarregado.getSeguindo().contains(cantorCarregado));
        assertTrue(cantorCarregado.getSeguidores().contains(ouvinteCarregado));
    }
}

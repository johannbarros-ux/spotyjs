import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class FilaDeReproducaoTest {
    @Test void avancaVoltaEReiniciaFila() {
        FilaDeReproducao fila = new FilaDeReproducao();
        Musica primeira = new Musica(1, "Primeira", 100, "mp3");
        Musica segunda = new Musica(2, "Segunda", 120, "mp3");
        fila.adicionar(primeira);
        fila.adicionar(segunda);
        assertEquals(primeira, fila.obterAtual());
        fila.avancar();
        assertEquals(segunda, fila.obterAtual());
        assertEquals(primeira, fila.voltar());
        fila.limpar();
        assertNull(fila.obterAtual());
        assertEquals(-1, fila.getPosicaoAtual());
    }

    @Test void selecionaFaixaNoMeioDaFila() {
        FilaDeReproducao fila = new FilaDeReproducao();
        Musica primeira = new Musica(1, "Primeira", 100, "mp3");
        Musica segunda = new Musica(2, "Segunda", 120, "mp3");
        Musica terceira = new Musica(3, "Terceira", 140, "mp3");
        fila.adicionar(primeira);
        fila.adicionar(segunda);
        fila.adicionar(terceira);

        fila.selecionar(segunda);

        assertEquals(segunda, fila.obterAtual());
        fila.avancar();
        assertEquals(terceira, fila.obterAtual());
        assertEquals(segunda, fila.voltar());
    }
}
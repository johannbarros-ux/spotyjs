import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;

class MusicaTest {
    @Test void aceitaSomenteFormatoMp3() {
        assertTrue(new Musica(1, "Faixa", 100, "mp3").validarFormato());
        assertFalse(new Musica(2, "Faixa", 100, "wav").validarFormato());
        assertFalse(new Musica(3, "Faixa", 100, "ogg").validarFormato());
    }
}

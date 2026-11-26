import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.advanced.AdvancedPlayer;
import javazoom.jl.player.advanced.PlaybackEvent;
import javazoom.jl.player.advanced.PlaybackListener;

/** Player MP3 real usando JLayer. A reproducao ocorre em uma thread separada. */
public class Player implements Reproduzivel {
    private Reproduzivel conteudoAtual;
    private Musica musicaAtual;
    private AdvancedPlayer playerAudio;
    private Thread threadAudio;
    private volatile long geracaoAudio;
    private volatile int quadroAtual;
    private volatile boolean pausado;

    public synchronized void reproduzir(Musica musica) {
        if (musica == null) throw new IllegalArgumentException("A musica nao pode ser nula.");
        pararAudio();
        conteudoAtual = null;
        musicaAtual = musica;
        quadroAtual = 0;
        iniciarArquivo(musica, 0);
    }

    public synchronized void reproduzir(Reproduzivel conteudo) {
        if (conteudo == null) throw new IllegalArgumentException("O conteudo nao pode ser nulo.");
        pararAudio();
        musicaAtual = null;
        conteudoAtual = conteudo;
        conteudoAtual.reproduzir();
    }

    private synchronized void iniciarArquivo(Musica musica, int quadroInicial) {
        String caminho = musica.getCaminhoArquivo();
        if (caminho == null || !Files.isRegularFile(Path.of(caminho))) {
            System.out.println("Arquivo de audio nao encontrado: " + caminho);
            return;
        }
        long geracao = ++geracaoAudio;
        pausado = false;
        threadAudio = new Thread(() -> {
            try (FileInputStream entrada = new FileInputStream(caminho)) {
                TrackingAdvancedPlayer novoPlayer = new TrackingAdvancedPlayer(entrada);
                novoPlayer.setPlayBackListener(new PlaybackListener() {
                    @Override public void playbackFinished(PlaybackEvent evento) {
                        if (geracao == geracaoAudio) quadroAtual = novoPlayer.getQuadrosReproduzidos();
                    }
                });
                synchronized (this) {
                    if (geracao != geracaoAudio || pausado) return;
                    playerAudio = novoPlayer;
                }
                novoPlayer.play(quadroInicial, Integer.MAX_VALUE);
                synchronized (this) {
                    if (geracao == geracaoAudio && !pausado) quadroAtual = 0;
                }
            } catch (Exception ex) {
                System.err.println("Falha ao reproduzir audio: " + ex.getMessage());
            } finally {
                synchronized (this) {
                    if (geracao == geracaoAudio) {
                        playerAudio = null;
                        threadAudio = null;
                    }
                }
            }
        }, "spotyjs-audio");
        threadAudio.setDaemon(true);
        threadAudio.start();
        System.out.println("Reproduzindo: " + musica.getTitulo());
    }

    @Override public synchronized void reproduzir() {
        if (musicaAtual != null) {
            if (pausado) iniciarArquivo(musicaAtual, quadroAtual);
            else if (playerAudio == null) iniciarArquivo(musicaAtual, 0);
        } else if (conteudoAtual != null) conteudoAtual.reproduzir();
    }

    @Override public synchronized void pausar() {
        if (musicaAtual != null && threadAudio != null && threadAudio.isAlive()) {
            pausado = true;
            if (playerAudio != null) playerAudio.stop();
            playerAudio = null;
            System.out.println("Reproducao pausada.");
        } else if (conteudoAtual != null) conteudoAtual.pausar();
    }

    public synchronized void parar() {
        pararAudio();
        quadroAtual = 0;
        pausado = false;
        musicaAtual = null;
        conteudoAtual = null;
    }

    private synchronized void pararAudio() {
        geracaoAudio++;
        if (playerAudio != null) {
            playerAudio.close();
            playerAudio = null;
        }
        threadAudio = null;
        if (conteudoAtual != null) conteudoAtual.pausar();
    }

    public void avancar(FilaDeReproducao fila) {
        if (fila == null) throw new IllegalArgumentException("A fila nao pode ser nula.");
        fila.avancar();
        Musica musica = fila.obterAtual();
        if (musica != null) reproduzir(musica);
    }
    public void retroceder(FilaDeReproducao fila) {
        if (fila == null) throw new IllegalArgumentException("A fila nao pode ser nula.");
        Musica musica = fila.voltar();
        if (musica != null) reproduzir(musica);
    }
    public Reproduzivel getConteudoAtual() { return conteudoAtual; }
    public Musica getMusicaAtual() { return musicaAtual; }
    public boolean isPausado() { return pausado; }

    private static class TrackingAdvancedPlayer extends AdvancedPlayer {
        private volatile int quadrosReproduzidos;

        TrackingAdvancedPlayer(FileInputStream entrada) throws JavaLayerException {
            super(entrada);
        }

        @Override protected boolean decodeFrame() throws JavaLayerException {
            boolean decodificado = super.decodeFrame();
            if (decodificado) quadrosReproduzidos++;
            return decodificado;
        }

        @Override protected boolean skipFrame() throws JavaLayerException {
            boolean ignorado = super.skipFrame();
            if (ignorado) quadrosReproduzidos++;
            return ignorado;
        }

        int getQuadrosReproduzidos() { return quadrosReproduzidos; }
    }
}
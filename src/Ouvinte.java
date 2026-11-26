import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Ouvinte extends Usuario {
    private final List<Musica> curtidas = new ArrayList<>();
    private final List<Playlist> playlists = new ArrayList<>();

    public Ouvinte(int id, String nome, String email, String senhaHash, Plano plano) {
        super(id, nome, email, senhaHash, plano);
    }
    public void curtir(Musica musica) {
        if (musica != null && !curtidas.contains(musica)) curtidas.add(musica);
    }
    public void descurtir(Musica musica) { curtidas.remove(musica); }
    public void removerMusica(Musica musica) {
        descurtir(musica);
        for (Playlist playlist : playlists) playlist.removerMusica(musica);
    }
    public Playlist criarPlaylist(String nome) {
        Playlist playlist = new Playlist(nome, this);
        playlists.add(playlist);
        return playlist;
    }
    public void adicionarPlaylist(Playlist playlist) {
        if (playlist != null && playlist.getProprietario() == this && !playlists.contains(playlist)) playlists.add(playlist);
    }
    public boolean baixar(Musica musica) {
        return musica != null && getPlano() != null && getPlano().permiteDownload()
                && musica.validarFormato() && musica.possuiArquivo();
    }
    public boolean baixar(Musica musica, Path destino) throws IOException {
        if (!baixar(musica)) return false;
        if (destino == null) throw new IllegalArgumentException("Informe o destino do download.");
        Files.copy(Path.of(musica.getCaminhoArquivo()), destino);
        return true;
    }
    public List<Musica> getCurtidas() { return Collections.unmodifiableList(curtidas); }
    public List<Playlist> getPlaylists() { return Collections.unmodifiableList(playlists); }
}
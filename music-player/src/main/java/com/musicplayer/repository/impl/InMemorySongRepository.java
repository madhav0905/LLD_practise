package com.musicplayer.repository.impl;
import com.musicplayer.repository.SongRepository; import com.musicplayer.model.Song; import java.util.*; import com.musicplayer.enums.Genre;
public class InMemorySongRepository implements SongRepository {
 private final Map<Long,Song> songs=new HashMap<>();
 public void save(Song song){songs.put(song.getgetId(),song);}
 public Optional<Song> findById(Long id){return Optional.ofNullable(songs.get(id));}
 public List<Song> findAll(){return List.copyOf(songs.values());} public List<Song> findByArtistId(Long id){return songs.values().stream().filter(s->s.getArtist().getId().equals(id)).toList();} public List<Song> searchByTitle(String q){return songs.values().stream().filter(s->s.getTitle().toLowerCase().contains(q.toLowerCase())).toList();} public List<Song> findByGenre(Genre g){return songs.values().stream().filter(s->s.getGenre()==g).toList();} public List<Song> findByAlbum(String a){return songs.values().stream().filter(s->s.getAlbum().equalsIgnoreCase(a)).toList();}
}

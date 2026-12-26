package com.musicplayer.service;
import com.musicplayer.enums.Genre; import com.musicplayer.model.Song; import com.musicplayer.repository.*; import java.util.*;
public class SearchService {
 private final SongRepository songs; private final ArtistRepository artists;
 public SearchService(SongRepository s,ArtistRepository a){songs=s;artists=a;}
 public List<Song> searchByTitle(String title){return songs.searchByTitle(title);}
 public List<Song> searchByArtist(String name){return artists.findByName(name).stream().flatMap(a->songs.findByArtistId(a.getId()).stream()).toList();}
 public List<Song> searchByGenre(Genre genre){return songs.findByGenre(genre);}
 public List<Song> searchByAlbum(String album){return songs.findByAlbum(album);}
}

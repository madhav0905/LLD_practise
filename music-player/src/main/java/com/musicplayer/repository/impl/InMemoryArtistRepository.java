package com.musicplayer.repository.impl;
import com.musicplayer.repository.ArtistRepository; import com.musicplayer.model.Artist; import java.util.*; 
public class InMemoryArtistRepository implements ArtistRepository {
 private final Map<Long,Artist> artists=new HashMap<>();
 public void save(Artist artist){artists.put(artist.getgetId(),artist);}
 public Optional<Artist> findById(Long id){return Optional.ofNullable(artists.get(id));}
 public List<Artist> findByName(String n){return artists.values().stream().filter(a->a.getName().equalsIgnoreCase(n)).toList();} public List<Artist> findAll(){return List.copyOf(artists.values());}
}

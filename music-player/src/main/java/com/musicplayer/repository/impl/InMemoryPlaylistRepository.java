package com.musicplayer.repository.impl;
import com.musicplayer.repository.PlaylistRepository; import com.musicplayer.model.Playlist; import java.util.*; 
public class InMemoryPlaylistRepository implements PlaylistRepository {
 private final Map<Long,Playlist> playlists=new HashMap<>();
 public void save(Playlist playlist){playlists.put(playlist.getgetId(),playlist);}
 public Optional<Playlist> findById(Long id){return Optional.ofNullable(playlists.get(id));}
 public List<Playlist> findByUserId(Long id){return playlists.values().stream().filter(p->p.getUserId().equals(id)).toList();} public void deleteById(Long id){playlists.remove(id);}
}

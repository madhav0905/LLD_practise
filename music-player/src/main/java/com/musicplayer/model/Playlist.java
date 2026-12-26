package com.musicplayer.model;
import java.util.*;
public class Playlist {
 private final Long id,userId; private String name; private final List<Song> songs=new ArrayList<>();
 public Playlist(Long id,Long userId,String name){if(id==null||userId==null)throw new IllegalArgumentException("Invalid playlist identity");this.id=id;this.userId=userId;rename(name);}
 public Long getId(){return id;} public Long getUserId(){return userId;} public String getName(){return name;} public List<Song> getSongs(){return Collections.unmodifiableList(songs);}
 public void rename(String name){if(name==null||name.isBlank())throw new IllegalArgumentException("Playlist name cannot be blank");this.name=name.trim();}
 public void addSong(Song song){Objects.requireNonNull(song);if(songs.contains(song))throw new IllegalStateException("Song already in playlist");songs.add(song);}
 public void removeSong(Long songId){if(!songs.removeIf(s->s.getId().equals(songId)))throw new IllegalArgumentException("Song not in playlist: "+songId);}
}

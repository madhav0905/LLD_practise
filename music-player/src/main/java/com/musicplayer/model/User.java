package com.musicplayer.model;
import java.util.*;
public class User {
 private final Long id; private final String name; private final Set<Song> likedSongs=new HashSet<>();
 public User(Long id,String name){if(id==null||name==null||name.isBlank())throw new IllegalArgumentException("Invalid user");this.id=id;this.name=name.trim();}
 public Long getId(){return id;} public String getName(){return name;} public Set<Song> getLikedSongs(){return Collections.unmodifiableSet(likedSongs);}
 public boolean like(Song song){return likedSongs.add(Objects.requireNonNull(song));}
 public boolean unlike(Long songId){return likedSongs.removeIf(s->s.getId().equals(songId));}
}

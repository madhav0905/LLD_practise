package com.musicplayer.service;
import com.musicplayer.exception.*; import com.musicplayer.model.*; import com.musicplayer.repository.*; import java.util.Set;
public class UserLibraryService {
 private final UserRepository users; private final SongRepository songs;
 public UserLibraryService(UserRepository u,SongRepository s){users=u;songs=s;}
 public void likeSong(Long uid,Long sid){User u=user(uid);Song s=songs.findById(sid).orElseThrow(()->new SongNotFoundException("Song not found"));u.like(s);users.save(u);}
 public void unlikeSong(Long uid,Long sid){User u=user(uid);u.unlike(sid);users.save(u);}
 public Set<Song> getLikedSongs(Long uid){return user(uid).getLikedSongs();}
 private User user(Long id){return users.findById(id).orElseThrow(()->new UserNotFoundException("User not found"));}
}

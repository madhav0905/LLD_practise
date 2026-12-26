package com.musicplayer.service;
import com.musicplayer.exception.*; import com.musicplayer.model.*; import com.musicplayer.repository.*; import com.musicplayer.util.IdGenerator; import java.util.*;
public class PlaylistService {
 private final PlaylistRepository playlists; private final SongRepository songs; private final UserRepository users;
 public PlaylistService(PlaylistRepository p,SongRepository s,UserRepository u){playlists=p;songs=s;users=u;}
 public Playlist createPlaylist(Long uid,String name){requireUser(uid);Playlist p=new Playlist(IdGenerator.nextId(),uid,name);playlists.save(p);return p;}
 public void renamePlaylist(Long uid,Long pid,String name){Playlist p=owned(uid,pid);p.rename(name);playlists.save(p);}
 public void deletePlaylist(Long uid,Long pid){owned(uid,pid);playlists.deleteById(pid);}
 public void addSong(Long uid,Long pid,Long sid){Playlist p=owned(uid,pid);Song s=songs.findById(sid).orElseThrow(()->new SongNotFoundException("Song not found: "+sid));p.addSong(s);playlists.save(p);}
 public void removeSong(Long uid,Long pid,Long sid){Playlist p=owned(uid,pid);p.removeSong(sid);playlists.save(p);}
 public List<Playlist> getUserPlaylists(Long uid){requireUser(uid);return playlists.findByUserId(uid);}
 public Playlist getPlaylist(Long uid,Long pid){return owned(uid,pid);}
 private void requireUser(Long id){users.findById(id).orElseThrow(()->new UserNotFoundException("User not found: "+id));}
 private Playlist owned(Long uid,Long pid){requireUser(uid);Playlist p=playlists.findById(pid).orElseThrow(()->new PlaylistNotFoundException("Playlist not found: "+pid));if(!p.getUserId().equals(uid))throw new UnauthorizedOperationException("Not playlist owner");return p;}
}

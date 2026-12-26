package com.musicplayer.service;
import com.musicplayer.enums.*; import com.musicplayer.exception.*; import com.musicplayer.model.*; import com.musicplayer.repository.*; import com.musicplayer.util.IdGenerator; import java.util.*;
public class PlaybackService {
 private final PlaybackQueueRepository queues; private final PlaylistRepository playlists; private final SongRepository songs; private final UserRepository users;
 public PlaybackService(PlaybackQueueRepository q,PlaylistRepository p,SongRepository s,UserRepository u){queues=q;playlists=p;songs=s;users=u;}
 public void playSong(Long uid,Long sid){requireUser(uid);Song s=songs.findById(sid).orElseThrow(()->new SongNotFoundException("Song not found"));PlaybackQueue q=getOrCreate(uid);q.replaceSongs(List.of(s));q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}
 public void playPlaylist(Long uid,Long pid){requireUser(uid);Playlist p=playlists.findById(pid).orElseThrow(()->new PlaylistNotFoundException("Playlist not found"));if(!p.getUserId().equals(uid))throw new UnauthorizedOperationException("Not playlist owner");if(p.getSongs().isEmpty())throw new EmptyPlaylistException("Playlist is empty");PlaybackQueue q=getOrCreate(uid);q.replaceSongs(new ArrayList<>(p.getSongs()));q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}
 public void pause(Long uid){PlaybackQueue q=get(uid);if(q.getStatus()!=PlaybackStatus.PLAYING)throw new IllegalStateException("Not playing");q.setStatus(PlaybackStatus.PAUSED);queues.save(q);}
 public void resume(Long uid){PlaybackQueue q=get(uid);ensureNotEmpty(q);if(q.getStatus()!=PlaybackStatus.PAUSED)throw new IllegalStateException("Not paused");q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}
 public void stop(Long uid){PlaybackQueue q=get(uid);q.setStatus(PlaybackStatus.STOPPED);if(!q.getPlaybackOrder().isEmpty())q.setCurrentIndex(0);q.setPlaybackPositionInSeconds(0);queues.save(q);}
 public void next(Long uid){PlaybackQueue q=get(uid);ensureNotEmpty(q);if(q.getRepeatMode()==RepeatMode.ONE)q.setPlaybackPositionInSeconds(0);else if(q.getCurrentIndex()+1<q.getPlaybackOrder().size())q.setCurrentIndex(q.getCurrentIndex()+1);else if(q.getRepeatMode()==RepeatMode.ALL)q.setCurrentIndex(0);else{q.setStatus(PlaybackStatus.STOPPED);q.setPlaybackPositionInSeconds(0);queues.save(q);return;}q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}
 public void previous(Long uid){PlaybackQueue q=get(uid);ensureNotEmpty(q);if(q.getRepeatMode()==RepeatMode.ONE)q.setPlaybackPositionInSeconds(0);else if(q.getCurrentIndex()>0)q.setCurrentIndex(q.getCurrentIndex()-1);else if(q.getRepeatMode()==RepeatMode.ALL)q.setCurrentIndex(q.getPlaybackOrder().size()-1);else q.setPlaybackPositionInSeconds(0);q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}
 public void addToQueue(Long uid,Long sid){requireUser(uid);Song s=songs.findById(sid).orElseThrow(()->new SongNotFoundException("Song not found"));PlaybackQueue q=getOrCreate(uid);q.addSong(s);queues.save(q);}
 public void removeFromQueue(Long uid,Long sid){PlaybackQueue q=get(uid);q.removeUpcomingSong(sid);queues.save(q);}
 public void clearQueue(Long uid){PlaybackQueue q=get(uid);q.clear();queues.save(q);}
 public void setRepeatMode(Long uid,RepeatMode m){PlaybackQueue q=get(uid);q.setRepeatMode(m);queues.save(q);}
 public void toggleShuffle(Long uid){PlaybackQueue q=get(uid);if(q.isShuffleEnabled())q.disableShuffle();else q.enableShuffle();queues.save(q);}
 public void seek(Long uid,int seconds){PlaybackQueue q=get(uid);ensureNotEmpty(q);q.setPlaybackPositionInSeconds(seconds);queues.save(q);}
 public void onSongCompleted(Long uid){PlaybackQueue q=get(uid);ensureNotEmpty(q);if(q.getRepeatMode()==RepeatMode.ONE){q.setPlaybackPositionInSeconds(0);q.setStatus(PlaybackStatus.PLAYING);queues.save(q);}else next(uid);}
 private PlaybackQueue getOrCreate(Long uid){return queues.findByUserId(uid).orElseGet(()->new PlaybackQueue(IdGenerator.nextId(),uid));}
 private PlaybackQueue get(Long uid){requireUser(uid);return queues.findByUserId(uid).orElseThrow(()->new PlaybackQueueNotFoundException("Queue not found"));}
 private void requireUser(Long uid){users.findById(uid).orElseThrow(()->new UserNotFoundException("User not found"));}
 private void ensureNotEmpty(PlaybackQueue q){if(q.getPlaybackOrder().isEmpty())throw new IllegalStateException("Queue empty");}
}

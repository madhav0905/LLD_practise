package com.musicplayer;
import com.musicplayer.enums.*; import com.musicplayer.model.*; import com.musicplayer.repository.impl.*; import com.musicplayer.service.*;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class MusicPlayerTest {
 @Test void playlistPreventsDuplicatesAndPreservesOrder(){
  Artist a=new Artist(1L,"Artist");Song s1=new Song(1L,"One",180,a,"Album",Genre.POP);Song s2=new Song(2L,"Two",200,a,"Album",Genre.ROCK);
  Playlist p=new Playlist(1L,10L,"Mix");p.addSong(s1);p.addSong(s2);assertThrows(IllegalStateException.class,()->p.addSong(s1));assertEquals(java.util.List.of(s1,s2),p.getSongs());p.removeSong(1L);assertEquals(java.util.List.of(s2),p.getSongs());
 }
 @Test void playbackCanPauseResumeAndAdvance(){
  var users=new InMemoryUserRepository();var songs=new InMemorySongRepository();var playlists=new InMemoryPlaylistRepository();var queues=new InMemoryPlaybackQueueRepository();
  Artist a=new Artist(1L,"Artist");songs.save(new Song(1L,"One",180,a,"Album",Genre.POP));songs.save(new Song(2L,"Two",200,a,"Album",Genre.ROCK));users.save(new User(10L,"User"));
  var service=new PlaybackService(queues,playlists,songs,users);service.playSong(10L,1L);service.addToQueue(10L,2L);service.pause(10L);assertEquals(PlaybackStatus.PAUSED,queues.findByUserId(10L).orElseThrow().getStatus());service.resume(10L);service.next(10L);assertEquals(2L,queues.findByUserId(10L).orElseThrow().getCurrentSong().getId());
 }
}

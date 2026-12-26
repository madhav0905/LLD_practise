package com.musicplayer.model;
import com.musicplayer.enums.*; import java.util.*;
public class PlaybackQueue {
 private final Long id,userId; private final List<Song> songs=new ArrayList<>(), playbackOrder=new ArrayList<>();
 private int currentIndex,playbackPositionInSeconds; private PlaybackStatus status=PlaybackStatus.STOPPED; private RepeatMode repeatMode=RepeatMode.OFF; private boolean shuffleEnabled;
 public PlaybackQueue(Long id,Long userId){if(id==null||userId==null)throw new IllegalArgumentException("Invalid queue");this.id=id;this.userId=userId;}
 public Long getId(){return id;} public Long getUserId(){return userId;} public List<Song> getSongs(){return Collections.unmodifiableList(songs);} public List<Song> getPlaybackOrder(){return Collections.unmodifiableList(playbackOrder);}
 public int getCurrentIndex(){return currentIndex;} public int getPlaybackPositionInSeconds(){return playbackPositionInSeconds;} public PlaybackStatus getStatus(){return status;} public RepeatMode getRepeatMode(){return repeatMode;} public boolean isShuffleEnabled(){return shuffleEnabled;}
 public Song getCurrentSong(){if(playbackOrder.isEmpty())throw new IllegalStateException("Queue empty");return playbackOrder.get(currentIndex);}
 public void replaceSongs(List<Song> list){songs.clear();songs.addAll(list);playbackOrder.clear();playbackOrder.addAll(list);currentIndex=0;playbackPositionInSeconds=0;shuffleEnabled=false;}
 public void addSong(Song s){songs.add(Objects.requireNonNull(s));playbackOrder.add(s);}
 public void removeUpcomingSong(Long id){int i=-1;for(int x=currentIndex+1;x<playbackOrder.size();x++)if(playbackOrder.get(x).getId().equals(id)){i=x;break;}if(i<0)throw new IllegalArgumentException("Upcoming song not found");Song removed=playbackOrder.remove(i);for(int x=songs.size()-1;x>=0;x--)if(songs.get(x)==removed){songs.remove(x);break;}}
 public void clear(){songs.clear();playbackOrder.clear();currentIndex=0;playbackPositionInSeconds=0;status=PlaybackStatus.STOPPED;shuffleEnabled=false;}
 public void setCurrentIndex(int i){if(i<0||i>=playbackOrder.size())throw new IllegalArgumentException("Invalid index");currentIndex=i;playbackPositionInSeconds=0;}
 public void setPlaybackPositionInSeconds(int p){if(p<0||(!playbackOrder.isEmpty()&&p>getCurrentSong().getDurationInSeconds()))throw new IllegalArgumentException("Invalid position");playbackPositionInSeconds=p;}
 public void setStatus(PlaybackStatus s){status=Objects.requireNonNull(s);} public void setRepeatMode(RepeatMode m){repeatMode=Objects.requireNonNull(m);}
 public void enableShuffle(){if(playbackOrder.isEmpty()){shuffleEnabled=true;return;}Song current=getCurrentSong();List<Song> rest=new ArrayList<>(playbackOrder);rest.remove(currentIndex);Collections.shuffle(rest);playbackOrder.clear();playbackOrder.add(current);playbackOrder.addAll(rest);currentIndex=0;shuffleEnabled=true;}
 public void disableShuffle(){if(!shuffleEnabled)return;Song current=getCurrentSong();playbackOrder.clear();playbackOrder.addAll(songs);int i=-1;for(int x=0;x<playbackOrder.size();x++)if(playbackOrder.get(x)==current){i=x;break;}if(i<0)throw new IllegalStateException("Current occurrence missing");currentIndex=i;shuffleEnabled=false;}
}

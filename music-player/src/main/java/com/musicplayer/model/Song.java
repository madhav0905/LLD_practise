package com.musicplayer.model;
import com.musicplayer.enums.Genre; import java.util.Objects;
public class Song {
 private final Long id; private final String title; private final int durationInSeconds; private final Artist artist; private final String album; private final Genre genre;
 public Song(Long id,String title,int durationInSeconds,Artist artist,String album,Genre genre){
  if(id==null||title==null||title.isBlank()||durationInSeconds<=0||artist==null||genre==null)throw new IllegalArgumentException("Invalid song");
  this.id=id;this.title=title.trim();this.durationInSeconds=durationInSeconds;this.artist=artist;this.album=album==null?"":album.trim();this.genre=genre;
 }
 public Long getId(){return id;} public String getTitle(){return title;} public int getDurationInSeconds(){return durationInSeconds;} public Artist getArtist(){return artist;} public String getAlbum(){return album;} public Genre getGenre(){return genre;}
 @Override public boolean equals(Object o){return o instanceof Song s&&Objects.equals(id,s.id);}
 @Override public int hashCode(){return Objects.hash(id);}
}

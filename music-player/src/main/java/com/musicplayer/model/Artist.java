package com.musicplayer.model;
import java.util.Objects;
public class Artist {
 private final Long id; private final String name;
 public Artist(Long id,String name){if(id==null||name==null||name.isBlank())throw new IllegalArgumentException("Invalid artist");this.id=id;this.name=name.trim();}
 public Long getId(){return id;} public String getName(){return name;}
 @Override public boolean equals(Object o){return o instanceof Artist a&&Objects.equals(id,a.id);}
 @Override public int hashCode(){return Objects.hash(id);}
}

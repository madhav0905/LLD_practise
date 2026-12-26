package com.example.splitwise.model;
import java.util.Objects;
public class User {
 private final String id; private String name;
 public User(String id,String name){if(id==null||id.isBlank()||name==null||name.isBlank())throw new IllegalArgumentException("id/name required");this.id=id;this.name=name;}
 public String getId(){return id;} public String getName(){return name;}
 @Override public boolean equals(Object o){return o instanceof User u&&id.equals(u.id);}
 @Override public int hashCode(){return Objects.hash(id);}
}

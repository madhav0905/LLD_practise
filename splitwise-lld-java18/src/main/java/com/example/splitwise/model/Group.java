package com.example.splitwise.model;
import java.util.*;
public class Group {
 private final String id; private final String name; private final Map<String,User> members=new LinkedHashMap<>();
 public Group(String id,String name,User creator){if(id==null||name==null)throw new IllegalArgumentException();this.id=id;this.name=name;addMember(creator);}
 public void addMember(User u){members.putIfAbsent(u.getId(),u);}
 public boolean hasMember(String id){return members.containsKey(id);}
 public List<User> getMembers(){return List.copyOf(members.values());}
 public String getId(){return id;} public String getName(){return name;}
}

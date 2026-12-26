package com.musicplayer.repository.impl;
import com.musicplayer.repository.UserRepository; import com.musicplayer.model.User; import java.util.*; 
public class InMemoryUserRepository implements UserRepository {
 private final Map<Long,User> users=new HashMap<>();
 public void save(User user){users.put(user.getgetId(),user);}
 public Optional<User> findById(Long id){return Optional.ofNullable(users.get(id));}

}

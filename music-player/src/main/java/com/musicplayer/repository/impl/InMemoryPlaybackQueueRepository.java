package com.musicplayer.repository.impl;
import com.musicplayer.repository.PlaybackQueueRepository; import com.musicplayer.model.PlaybackQueue; import java.util.*; 
public class InMemoryPlaybackQueueRepository implements PlaybackQueueRepository {
 private final Map<Long,PlaybackQueue> queues=new HashMap<>();
 public void save(PlaybackQueue queue){queues.put(queue.getgetUserId(),queue);}
 public Optional<PlaybackQueue> findByUserId(Long userId){return Optional.ofNullable(queues.get(userId));}
 public void deleteByUserId(Long id){queues.remove(id);}
}

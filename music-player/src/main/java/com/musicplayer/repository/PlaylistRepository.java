package com.musicplayer.repository;

import com.musicplayer.model.Playlist;

import java.util.*;import com.musicplayer.model.Playlist;
public interface PlaylistRepository { void save(Playlist playlist); Optional<Playlist> findById(Long id); List<Playlist> findByUserId(Long userId); void deleteById(Long id); }

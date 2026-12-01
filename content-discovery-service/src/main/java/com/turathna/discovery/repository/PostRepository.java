package com.turathna.discovery.repository;

import java.util.List;

import com.turathna.discovery.model.Post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PostRepository extends JpaRepository<Post, Integer> {

    // Find all posts belonging to a specific place
    Page<Post> findByPlaceId(Integer placeId, Pageable pageable);

    boolean existsBySourceEventId(String sourceEventId);
}

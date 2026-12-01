package com.turathna.discovery.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.turathna.discovery.model.Post;

public interface IPostService {

    Post createPost(int placeId, Post post);

    Post getPostById(Integer id);

    Page<Post> getAllPosts(Pageable pageable);

    Page<Post> getPostsByPlaceId(Integer placeId, Pageable pageable);

    Post updatePost(Integer id, Post updatedPost);

    void deletePost(Integer id);
}

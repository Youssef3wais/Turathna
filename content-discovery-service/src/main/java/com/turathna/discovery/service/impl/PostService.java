package com.turathna.discovery.service.impl;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Place;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.repository.PlaceRepository;
import com.turathna.discovery.repository.PostRepository;
import com.turathna.discovery.service.IPostService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService implements IPostService {

    private final PostRepository postRepository;
    private final PlaceRepository placeRepository;

    @Override
    @Transactional
    public Post createPost(int placeId, Post post) {

        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Place not found with id: " + placeId));
        
        post.setPlace(place);
        

        return postRepository.save(post);
    }

    @Override
    public Post getPostById(Integer id) {

        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + id));
    }

    @Override
    public Page<Post> getAllPosts(Pageable pageable) {

        return postRepository.findAll(pageable);
    }

    @Override
    public Page<Post> getPostsByPlaceId(
            Integer placeId, Pageable pageable) {

        if (!placeRepository.existsById(placeId)) {
            throw new ResourceNotFoundException(
                    "Place not found with id: " + placeId);
        }

        return postRepository.findByPlaceId(placeId, pageable);
    }

    @Override
    @Transactional
    public Post updatePost(Integer id, Post updatedPost) {

        Post existingPost = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + id));

        existingPost.setTitle(updatedPost.getTitle());
        existingPost.setBody(updatedPost.getBody());

        return postRepository.save(existingPost);
    }

    @Override
    @Transactional
    public void deletePost(Integer id) {

        Post post = postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + id));

        postRepository.delete(post);
    }
}

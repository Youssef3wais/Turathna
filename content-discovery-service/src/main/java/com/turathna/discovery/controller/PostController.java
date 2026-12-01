package com.turathna.discovery.controller;

import com.turathna.discovery.dto.post.PostRequest;
import com.turathna.discovery.dto.post.PostResponse;
import com.turathna.discovery.mapper.PostMapper;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.service.IPostService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {
    private final IPostService postService;
    private final PostMapper postMapper;

    // Create a new post
    @PostMapping("/create")
    public ResponseEntity<PostResponse> createPost(
            @Valid @RequestBody PostRequest request) {

        Post post = postMapper.toEntity(request);

        Post createdPost = postService.createPost(request.getPlaceId(), post);

        PostResponse response = postMapper.toResponse(createdPost);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a post by its ID
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPostById(
            @PathVariable Integer id) {

        Post post = postService.getPostById(id);

        return ResponseEntity.ok(postMapper.toResponse(post));
    }

    // Get all posts with pagination
    @GetMapping
    public ResponseEntity<Page<PostResponse>> getAllPosts(
            Pageable pageable) {

        Page<PostResponse> response = postService
                .getAllPosts(pageable)
                .map(postMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    // Get posts belonging to a specific place
    @GetMapping("/place/{placeId}")
    public ResponseEntity<Page<PostResponse>> getPostsByPlaceId(
            @PathVariable Integer placeId,
            Pageable pageable) {

        Page<PostResponse> response = postService
                .getPostsByPlaceId(placeId, pageable)
                .map(postMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    // Update an existing post
    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable Integer id,
            @Valid @RequestBody PostRequest request) {

        Post updatedPost = postMapper.toEntity(request);

        Post savedPost = postService.updatePost(id, updatedPost);

        return ResponseEntity.ok(postMapper.toResponse(savedPost));
    }

    // Delete a post
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable Integer id) {

        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}

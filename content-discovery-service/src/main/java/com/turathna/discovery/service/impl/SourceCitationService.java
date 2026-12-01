package com.turathna.discovery.service.impl;

import com.turathna.discovery.exception.ResourceNotFoundException;
import com.turathna.discovery.model.Post;
import com.turathna.discovery.model.SourceCitation;
import com.turathna.discovery.repository.PostRepository;
import com.turathna.discovery.repository.SourceCitationRepository;
import com.turathna.discovery.service.ISourceCitationService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SourceCitationService implements ISourceCitationService {

    private final SourceCitationRepository sourceCitationRepository;
    private final PostRepository postRepository;

    @Override
    @Transactional
    public SourceCitation createSourceCitation(Integer postId, SourceCitation sourceCitation) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Post not found with id: " + postId));
                        
        sourceCitation.setPost(post);

        return sourceCitationRepository.save(sourceCitation);
    }

    @Override
    public SourceCitation getSourceCitationById(Integer id) {

        return sourceCitationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source citation not found with id: " + id));
    }

    @Override
    public Page<SourceCitation> getSourceCitationsByPostId(
            Integer postId, Pageable pageable) {

        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException(
                    "Post not found with id: " + postId);
        }

        return sourceCitationRepository.findByPostId(postId, pageable);
    }

    @Override
    @Transactional
    public SourceCitation updateSourceCitation(
            Integer id, SourceCitation updatedSourceCitation) {

        SourceCitation existingCitation = sourceCitationRepository
                .findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source citation not found with id: " + id));

        existingCitation.setReferenceText(
                updatedSourceCitation.getReferenceText());

        existingCitation.setUrl(updatedSourceCitation.getUrl());

        return sourceCitationRepository.save(existingCitation);
    }

    @Override
    @Transactional
    public void deleteSourceCitation(Integer id) {

        SourceCitation citation = sourceCitationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Source citation not found with id: " + id));

        sourceCitationRepository.delete(citation);
    }
}

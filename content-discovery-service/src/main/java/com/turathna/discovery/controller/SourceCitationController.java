
package com.turathna.discovery.controller;

import com.turathna.discovery.dto.sourcecitation.SourceCitationRequest;
import com.turathna.discovery.dto.sourcecitation.SourceCitationResponse;
import com.turathna.discovery.mapper.SourceCitationMapper;
import com.turathna.discovery.model.SourceCitation;
import com.turathna.discovery.service.ISourceCitationService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SourceCitationController {

    private final ISourceCitationService sourceCitationService;
    private final SourceCitationMapper sourceCitationMapper;

    // Create a citation for a specific post
    @PostMapping("/posts/{postId}/citations/create")
    public ResponseEntity<SourceCitationResponse> createSourceCitation(
            @PathVariable Integer postId,
            @Valid @RequestBody SourceCitationRequest request) {

        SourceCitation citation = sourceCitationMapper.toEntity(request);

        SourceCitation createdCitation =
                sourceCitationService.createSourceCitation(postId, citation);

        SourceCitationResponse response =
                sourceCitationMapper.toResponse(createdCitation);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get a citation by its ID
    @GetMapping("/citations/{id}")
    public ResponseEntity<SourceCitationResponse> getSourceCitationById(
            @PathVariable Integer id) {

        SourceCitation citation =
                sourceCitationService.getSourceCitationById(id);

        return ResponseEntity.ok(sourceCitationMapper.toResponse(citation));
    }

    // Get all citations belonging to a specific post
    @GetMapping("/posts/{postId}/citations")
    public ResponseEntity<Page<SourceCitationResponse>> getSourceCitationsByPostId(
            @PathVariable Integer postId,
            Pageable pageable) {

        Page<SourceCitationResponse> response = sourceCitationService
                .getSourceCitationsByPostId(postId, pageable)
                .map(sourceCitationMapper::toResponse);

        return ResponseEntity.ok(response);
    }

    // Update an existing citation
    @PutMapping("/citations/{id}")
    public ResponseEntity<SourceCitationResponse> updateSourceCitation(
            @PathVariable Integer id,
            @Valid @RequestBody SourceCitationRequest request) {

        SourceCitation updatedCitation =
                sourceCitationMapper.toEntity(request);

        SourceCitation savedCitation =
                sourceCitationService.updateSourceCitation(id, updatedCitation);

        return ResponseEntity.ok(
                sourceCitationMapper.toResponse(savedCitation));
    }

    // Delete a citation
    @DeleteMapping("/citations/{id}")
    public ResponseEntity<Void> deleteSourceCitation(
            @PathVariable Integer id) {

        sourceCitationService.deleteSourceCitation(id);

        return ResponseEntity.noContent().build();
    }
}

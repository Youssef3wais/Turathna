package com.turathna.discovery.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import com.turathna.discovery.model.SourceCitation;

public interface ISourceCitationService {

    SourceCitation createSourceCitation(Integer postId, SourceCitation sourceCitation);

    SourceCitation getSourceCitationById(Integer id);

    Page<SourceCitation> getSourceCitationsByPostId(Integer postId, Pageable pageable);

    SourceCitation updateSourceCitation(Integer id, SourceCitation updatedSourceCitation);

    void deleteSourceCitation(Integer id);
}

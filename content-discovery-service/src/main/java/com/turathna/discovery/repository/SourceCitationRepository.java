package com.turathna.discovery.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.turathna.discovery.model.SourceCitation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SourceCitationRepository extends JpaRepository<SourceCitation, Integer>{
    Page<SourceCitation> findByPostId(Integer postId, Pageable pageable);
}

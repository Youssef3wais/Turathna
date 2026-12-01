package com.turathna.publishing.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "post_submissions", indexes = {
        @Index(name = "idx_submission_author", columnList = "author_id"),
        @Index(name = "idx_submission_status", columnList = "status, submitted_at")
})
@Getter
@Setter
@NoArgsConstructor
public class PostSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String body;

    @Column(name = "author_id", nullable = false)
    private Integer authorId;

    @Column(name = "place_id", nullable = false)
    private Integer placeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private SubmissionStatus status;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    private LocalDateTime reviewedAt;

    private Integer reviewerId;

    @Column(length = 1000)
    private String reviewNote;

    @Version
    private Long version;

    @OneToMany(mappedBy = "submission", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubmissionCitation> citations = new ArrayList<>();

    public void addCitation(SubmissionCitation citation) {
        citation.setSubmission(this);
        citations.add(citation);
    }
}

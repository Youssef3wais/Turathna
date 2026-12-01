package com.turathna.publishing.dto.submission;

import java.time.LocalDateTime;
import java.util.List;

import com.turathna.publishing.model.SubmissionStatus;
import lombok.Data;

@Data
public class SubmissionResponse {

    private Integer id;
    private String title;
    private String body;
    private Integer authorId;
    private Integer placeId;
    private SubmissionStatus status;
    private LocalDateTime submittedAt;
    private LocalDateTime reviewedAt;
    private Integer reviewerId;
    private String reviewNote;
    private List<SubmissionCitationDto> citations;
}

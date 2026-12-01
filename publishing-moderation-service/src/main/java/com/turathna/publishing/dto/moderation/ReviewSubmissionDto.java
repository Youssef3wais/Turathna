package com.turathna.publishing.dto.moderation;

import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReviewSubmissionDto {

    @Size(max = 1000)
    private String reviewNote;
}

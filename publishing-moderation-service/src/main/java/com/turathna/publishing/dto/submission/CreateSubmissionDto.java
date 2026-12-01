package com.turathna.publishing.dto.submission;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateSubmissionDto {

    @NotBlank(message = "Title is required")
    @Size(max = 255)
    private String title;

    @NotBlank(message = "Body is required")
    private String body;

    @NotNull(message = "Place ID is required")
    @Positive(message = "Place ID must be positive")
    private Integer placeId;

    private List<@NotNull @Valid SubmissionCitationDto> citations;
}

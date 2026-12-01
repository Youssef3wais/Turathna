package com.turathna.publishing.dto.submission;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.URL;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionCitationDto {

    @NotBlank(message = "Citation reference text is required")
    @Size(max = 2000)
    private String referenceText;

    @NotBlank(message = "Citation URL is required")
    @URL(message = "Citation URL must be a valid URL")
    @Pattern(
            regexp = "^https?://\\S+$",
            message = "Citation URL must start with http:// or https://")
    @Size(max = 2048)
    private String url;
}

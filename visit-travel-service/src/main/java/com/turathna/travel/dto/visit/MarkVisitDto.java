package com.turathna.travel.dto.visit;

import java.util.List;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class MarkVisitDto {

    @NotNull(message = "Place ID is required")
    @Positive(message = "Place ID must be positive")
    private Integer placeId;

    
}

package com.turathna.travel.dto.program;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class TravelProgramResponse {

    private Integer id;

    private String title;

    private String description;

    private Integer creatorUserId;

    private LocalDateTime createdAt;

    private List<Integer> placeIds;
}

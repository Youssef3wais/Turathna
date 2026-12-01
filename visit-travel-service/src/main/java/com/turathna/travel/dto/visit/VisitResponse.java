package com.turathna.travel.dto.visit;

import java.time.LocalDateTime;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class VisitResponse {

    private Integer id;

    private Integer userId;

    private Integer placeId;

    private LocalDateTime visitDate;
}

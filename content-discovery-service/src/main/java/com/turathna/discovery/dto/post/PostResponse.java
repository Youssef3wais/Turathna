package com.turathna.discovery.dto.post;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class PostResponse {

    private Integer id;
    private String title;
    private String body;
    private Integer placeId;
}

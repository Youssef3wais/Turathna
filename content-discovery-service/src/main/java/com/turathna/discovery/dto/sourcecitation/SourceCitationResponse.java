package com.turathna.discovery.dto.sourcecitation;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class SourceCitationResponse {

    private Integer id;
    private String referenceText;
    private String url;
    private Integer postId;
}

package com.turathna.discovery.dto.place;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class PlaceResponse {

    private Integer id;
    private String title;
    private String description;
    private String location;
}

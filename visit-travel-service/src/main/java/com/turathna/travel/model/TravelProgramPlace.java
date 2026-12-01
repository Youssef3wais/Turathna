package com.turathna.travel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "travel_program_places")
@Getter
@Setter
@NoArgsConstructor
public class TravelProgramPlace {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_program_id", nullable = false)
    private TravelProgram travelProgram;

    @Column(name = "place_id", nullable = false)
    private Integer placeId;

    @Column(nullable = false)
    private Integer position;
}

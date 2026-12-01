package com.turathna.travel.controller;

import java.net.URI;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turathna.travel.dto.program.CreateProgramDto;
import com.turathna.travel.dto.program.TravelProgramResponse;
import com.turathna.travel.service.ITravelProgramService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/travel-programs")
@RequiredArgsConstructor
public class TravelProgramController {

    private final ITravelProgramService travelProgramService;

    @PostMapping
    public ResponseEntity<TravelProgramResponse> createProgram(
            @RequestParam Integer userId,
            @Valid @RequestBody CreateProgramDto request) {

        TravelProgramResponse response =
                travelProgramService.createProgram(userId, request);

        URI location = URI.create(
                "/api/travel-programs/" + response.getId()
        );

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<TravelProgramResponse>> getAllPrograms(
            Pageable pageable) {

        Page<TravelProgramResponse> programs =
                travelProgramService.getAllPrograms(pageable);

        return ResponseEntity.ok(programs);
    }

    @GetMapping("/my")
    public ResponseEntity<Page<TravelProgramResponse>> getMyPrograms(
            @RequestParam Integer userId,
            Pageable pageable) {

        Page<TravelProgramResponse> programs =
                travelProgramService.getProgramsByCreator(userId, pageable);

        return ResponseEntity.ok(programs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TravelProgramResponse> getProgramById(
            @PathVariable Integer id) {

        TravelProgramResponse response =
                travelProgramService.getProgramById(id);

        return ResponseEntity.ok(response);
    }
}

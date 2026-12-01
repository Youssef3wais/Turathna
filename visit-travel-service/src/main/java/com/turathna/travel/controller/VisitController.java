package com.turathna.travel.controller;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.turathna.travel.dto.visit.MarkVisitDto;
import com.turathna.travel.dto.visit.VisitResponse;
import com.turathna.travel.service.IVisitService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/visits")
@RequiredArgsConstructor
public class VisitController {

    private final IVisitService visitService;

    @PostMapping
    public ResponseEntity<VisitResponse> markPlaceAsVisited(
            @RequestParam Integer userId,
            @Valid @RequestBody MarkVisitDto request) {

        VisitResponse response =
                visitService.markPlaceAsVisited(userId, request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<VisitResponse>> getVisitHistory(
            @RequestParam Integer userId,
            Pageable pageable) {

        List<VisitResponse> visits =
                visitService.getVisitHistory(userId, pageable);

        return ResponseEntity.ok(visits);
    }
}

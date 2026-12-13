package com.soonaemyoback.domain.stamp.vacation.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.soonaemyoback.domain.stamp.vacation.dto.VacationCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.dto.VacationResponse;
import com.soonaemyoback.domain.stamp.vacation.service.VacationService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class VacationController {

    private final VacationService vacationService;

    // 방학 회차 생성
    @PostMapping("/vacations")
    public ResponseEntity<VacationResponse> createVacation(@RequestBody VacationCreateRequest request) {
        return ResponseEntity.status(201).body(vacationService.createVacation(request));
    }

    // 방학 회차 목록 (최신 연도 순)
    @GetMapping("/vacations")
    public ResponseEntity<List<VacationResponse>> getVacations() {
        return ResponseEntity.ok(vacationService.getVacations());
    }
}

package com.soonaemyoback.domain.stamp.vacationStamp.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.soonaemyoback.domain.stamp.vacationStamp.dto.MemberVacationStampResponse;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampAddRequest;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampResponse;
import com.soonaemyoback.domain.stamp.vacationStamp.service.VacationStampService;
import com.soonaemyoback.global.security.AdminUserDetails;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class VacationStampController {

    private final VacationStampService vacationStampService;

    // 방학 회차에 참여자 추가 (새로 추가된 인원 수 반환)
    @PostMapping("/vacations/{vacationId}/stamps")
    public ResponseEntity<Integer> addParticipants(
            @PathVariable Long vacationId, @RequestBody VacationStampAddRequest request) {
        return ResponseEntity.ok(vacationStampService.addParticipants(vacationId, request));
    }

    // 방학 회차의 스탬프판 목록
    @GetMapping("/vacations/{vacationId}/stamps")
    public ResponseEntity<List<VacationStampResponse>> getVacationStamps(@PathVariable Long vacationId) {
        return ResponseEntity.ok(vacationStampService.getVacationStamps(vacationId));
    }

    // 봉사자의 방학 스탬프판 조회 (이름, 학번 필요 / 로그인 불필요)
    @GetMapping("/member/vacation-stamps")
    public ResponseEntity<List<MemberVacationStampResponse>> getMemberVacationStamps(
            @RequestParam String name, @RequestParam String studentNum) {
        return ResponseEntity.ok(vacationStampService.getMemberVacationStamps(name, studentNum));
    }

    // 방학 스탬프 부여
    @PostMapping("/vacation-stamps/{vacationStampId}/give")
    public ResponseEntity<VacationStampResponse> giveStamp(
            @PathVariable Long vacationStampId, @AuthenticationPrincipal AdminUserDetails adminUserDetails) {
        return ResponseEntity.ok(vacationStampService.giveStamp(vacationStampId, adminUserDetails.getAdminId()));
    }

    // 방학 스탬프 박탈
    @PostMapping("/vacation-stamps/{vacationStampId}/revoke")
    public ResponseEntity<VacationStampResponse> revokeStamp(
            @PathVariable Long vacationStampId, @AuthenticationPrincipal AdminUserDetails adminUserDetails) {
        return ResponseEntity.ok(vacationStampService.revokeStamp(vacationStampId, adminUserDetails.getAdminId()));
    }
}

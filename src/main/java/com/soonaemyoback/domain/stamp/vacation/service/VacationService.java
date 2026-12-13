package com.soonaemyoback.domain.stamp.vacation.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soonaemyoback.domain.stamp.vacation.dto.VacationCreateRequest;
import com.soonaemyoback.domain.stamp.vacation.dto.VacationResponse;
import com.soonaemyoback.domain.stamp.vacation.entity.Vacation;
import com.soonaemyoback.domain.stamp.vacation.repository.VacationRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VacationService {

    private final VacationRepository vacationRepository;

    @Transactional
    public VacationResponse createVacation(VacationCreateRequest request) {
        if (request.year() == null || request.season() == null || request.maxStamp() == null) {
            throw new IllegalArgumentException("연도, 방학 시기, 최대 스탬프 수를 모두 입력해주세요.");
        }
        if (request.maxStamp() < 1) {
            throw new IllegalArgumentException("최대 스탬프 수는 1 이상이어야 합니다.");
        }
        if (vacationRepository.existsByYearAndSeason(request.year(), request.season())) {
            throw new IllegalArgumentException("이미 등록된 방학 회차입니다.");
        }

        Vacation vacation =
                vacationRepository.save(Vacation.create(request.year(), request.season(), request.maxStamp()));
        return VacationResponse.from(vacation);
    }

    public List<VacationResponse> getVacations() {
        return vacationRepository.findAllByOrderByYearDescSeasonDesc().stream()
                .map(VacationResponse::from)
                .toList();
    }
}

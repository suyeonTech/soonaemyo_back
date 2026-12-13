package com.soonaemyoback.domain.stamp.vacation.dto;

import com.soonaemyoback.domain.stamp.vacation.entity.Vacation;
import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;

public record VacationResponse(Long id, Integer year, VacationSeason season, Integer maxStamp) {

    public static VacationResponse from(Vacation vacation) {
        return new VacationResponse(vacation.getId(), vacation.getYear(), vacation.getSeason(), vacation.getMaxStamp());
    }
}

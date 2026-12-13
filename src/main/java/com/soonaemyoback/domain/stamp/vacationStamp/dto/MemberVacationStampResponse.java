package com.soonaemyoback.domain.stamp.vacationStamp.dto;

import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;
import com.soonaemyoback.domain.stamp.vacationStamp.entity.VacationStamp;

/** 봉사자 본인 조회용 방학 스탬프판. 부원 정보는 담지 않는다. */
public record MemberVacationStampResponse(Integer year, VacationSeason season, Integer maxStamp, Integer stampNum) {

    public static MemberVacationStampResponse from(VacationStamp vacationStamp) {
        return new MemberVacationStampResponse(
                vacationStamp.getVacation().getYear(),
                vacationStamp.getVacation().getSeason(),
                vacationStamp.getVacation().getMaxStamp(),
                vacationStamp.getStampNum());
    }
}

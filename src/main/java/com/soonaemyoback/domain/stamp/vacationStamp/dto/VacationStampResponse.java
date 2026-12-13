package com.soonaemyoback.domain.stamp.vacationStamp.dto;

import com.soonaemyoback.domain.stamp.vacationStamp.entity.VacationStamp;

public record VacationStampResponse(
        Long vacationStampId, Long memberId, String memberName, String studentNum, Integer stampNum) {

    public static VacationStampResponse from(VacationStamp vacationStamp) {
        return new VacationStampResponse(
                vacationStamp.getId(),
                vacationStamp.getMember().getId(),
                vacationStamp.getMember().getName(),
                vacationStamp.getMember().getStudentNum(),
                vacationStamp.getStampNum());
    }
}

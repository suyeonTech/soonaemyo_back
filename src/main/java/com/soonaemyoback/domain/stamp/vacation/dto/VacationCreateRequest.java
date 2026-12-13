package com.soonaemyoback.domain.stamp.vacation.dto;

import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;

public record VacationCreateRequest(Integer year, VacationSeason season, Integer maxStamp) {}

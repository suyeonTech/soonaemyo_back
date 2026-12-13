package com.soonaemyoback.domain.stamp.vacation.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.soonaemyoback.domain.stamp.vacation.entity.Vacation;
import com.soonaemyoback.domain.stamp.vacation.entity.VacationSeason;

public interface VacationRepository extends JpaRepository<Vacation, Long> {
    boolean existsByYearAndSeason(Integer year, VacationSeason season);

    List<Vacation> findAllByOrderByYearDescSeasonDesc();
}

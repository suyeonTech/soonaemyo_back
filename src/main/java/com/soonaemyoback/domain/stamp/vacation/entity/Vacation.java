package com.soonaemyoback.domain.stamp.vacation.entity;

import com.soonaemyoback.global.jpa.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 방학 회차. 같은 연도·시기는 하나만 존재한다. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_vacation_year_season",
                        columnNames = {"vacation_year", "season"}))
public class Vacation extends BaseEntity {

    @Column(name = "vacation_year", nullable = false)
    private Integer year;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VacationSeason season;

    /** 이 방학의 최대 스탬프 수 */
    @Column(nullable = false)
    private Integer maxStamp;

    public static Vacation create(Integer year, VacationSeason season, Integer maxStamp) {
        Vacation vacation = new Vacation();
        vacation.year = year;
        vacation.season = season;
        vacation.maxStamp = maxStamp;
        return vacation;
    }
}

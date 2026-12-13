package com.soonaemyoback.domain.stamp.vacationStamp.entity;

import com.soonaemyoback.domain.member.member.entity.Member;
import com.soonaemyoback.domain.stamp.vacation.entity.Vacation;
import com.soonaemyoback.global.jpa.entity.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 방학 스탬프판. 한 사람은 한 방학 회차에 한 장만 가진다. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
        uniqueConstraints =
                @UniqueConstraint(
                        name = "uk_vacation_stamp_member_vacation",
                        columnNames = {"member_id", "vacation_id"}))
public class VacationStamp extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vacation_id", nullable = false)
    private Vacation vacation;

    /** 방학 스탬프는 종류를 나누지 않는다. */
    @Column(nullable = false)
    private Integer stampNum = 0;

    public static VacationStamp create(Member member, Vacation vacation) {
        VacationStamp vacationStamp = new VacationStamp();
        vacationStamp.member = member;
        vacationStamp.vacation = vacation;
        vacationStamp.stampNum = 0;
        return vacationStamp;
    }

    public void incrementStampNum() {
        this.stampNum++;
    }

    public void decrementStampNum() {
        if (this.stampNum <= 0) {
            throw new IllegalStateException("방학 스탬프 수가 이미 0입니다.");
        }
        this.stampNum--;
    }
}

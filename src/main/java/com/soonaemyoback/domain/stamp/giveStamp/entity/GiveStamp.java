package com.soonaemyoback.domain.stamp.giveStamp.entity;

import com.soonaemyoback.domain.member.admin.entity.Admin;
import com.soonaemyoback.domain.member.member.entity.Member;
import com.soonaemyoback.domain.stamp.stamp.entity.Stamp;
import com.soonaemyoback.domain.stamp.stamp.entity.StampKind;
import com.soonaemyoback.global.jpa.entity.BaseEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class GiveStamp extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private Admin admin;

    /** 변동이 일어난 스탬프판. 이 칼럼이 생기기 전의 이력은 null */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "stamp_id")
    private Stamp stamp;

    @Enumerated(EnumType.STRING)
    private StampKind stampKind;

    /** 스탬프 변동 수 : 부여 +1, 삭제 -1 */
    private Integer delta;

    public static GiveStamp create(Stamp stamp, Admin admin, StampKind stampKind, int delta) {
        GiveStamp giveStamp = new GiveStamp();
        giveStamp.member = stamp.getMember();
        giveStamp.admin = admin;
        giveStamp.stamp = stamp;
        giveStamp.stampKind = stampKind;
        giveStamp.delta = delta;
        return giveStamp;
    }
}

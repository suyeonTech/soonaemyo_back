package com.soonaemyoback.domain.stamp.vacationStamp.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.soonaemyoback.domain.stamp.vacationStamp.entity.VacationStamp;

public interface VacationStampRepository extends JpaRepository<VacationStamp, Long> {

    @Query("SELECT vs FROM VacationStamp vs JOIN FETCH vs.member WHERE vs.id = :id")
    Optional<VacationStamp> findByIdWithMember(@Param("id") Long id);

    @Query("SELECT vs FROM VacationStamp vs JOIN FETCH vs.member m "
            + "WHERE vs.vacation.id = :vacationId ORDER BY m.name")
    List<VacationStamp> findAllByVacationIdWithMember(@Param("vacationId") Long vacationId);

    // 주어진 부원 중 이미 해당 회차의 스탬프판을 가진 부원의 id
    @Query("SELECT vs.member.id FROM VacationStamp vs "
            + "WHERE vs.vacation.id = :vacationId AND vs.member.id IN :memberIds")
    List<Long> findMemberIdsByVacationIdAndMemberIdIn(
            @Param("vacationId") Long vacationId, @Param("memberIds") Collection<Long> memberIds);

    // 이름과 학번이 모두 정확히 일치하는 부원의 방학 스탬프판 (최신 회차 순)
    @Query("SELECT vs FROM VacationStamp vs JOIN FETCH vs.vacation v JOIN vs.member m "
            + "WHERE m.name = :name AND m.studentNum = :studentNum "
            + "ORDER BY v.year DESC, v.season DESC")
    List<VacationStamp> findAllByMemberNameAndStudentNum(
            @Param("name") String name, @Param("studentNum") String studentNum);
}

package com.soonaemyoback.domain.stamp.vacationStamp.service;

import java.util.HashSet;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.soonaemyoback.domain.member.member.entity.Member;
import com.soonaemyoback.domain.member.member.repository.MemberRepository;
import com.soonaemyoback.domain.stamp.vacation.entity.Vacation;
import com.soonaemyoback.domain.stamp.vacation.repository.VacationRepository;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampAddRequest;
import com.soonaemyoback.domain.stamp.vacationStamp.dto.VacationStampResponse;
import com.soonaemyoback.domain.stamp.vacationStamp.entity.VacationStamp;
import com.soonaemyoback.domain.stamp.vacationStamp.repository.VacationStampRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VacationStampService {

    private final VacationStampRepository vacationStampRepository;
    private final VacationRepository vacationRepository;
    private final MemberRepository memberRepository;

    /**
     * 방학 회차에 참여자를 추가한다(방학 스탬프판 생성).
     * 등록되지 않은 부원이 섞여 있으면 아무도 추가하지 않고, 이미 추가된 부원은 건너뛴다.
     *
     * @return 새로 추가된 참여자 수
     */
    @Transactional
    public Integer addParticipants(Long vacationId, VacationStampAddRequest request) {
        Vacation vacation = findVacation(vacationId);

        if (request.memberIds() == null || request.memberIds().isEmpty()) {
            throw new IllegalArgumentException("추가할 부원을 1명 이상 선택해주세요.");
        }
        if (request.memberIds().contains(null)) {
            throw new IllegalArgumentException("부원 id가 비어 있는 항목이 있습니다.");
        }

        Set<Long> memberIds = new HashSet<>(request.memberIds());
        List<Member> members = memberRepository.findAllById(memberIds);
        if (members.size() != memberIds.size()) {
            Set<Long> unknownIds = new HashSet<>(memberIds);
            members.forEach(member -> unknownIds.remove(member.getId()));
            throw new IllegalArgumentException("등록되지 않은 부원이 포함되어 있습니다: " + unknownIds);
        }

        Set<Long> alreadyAddedIds =
                new HashSet<>(vacationStampRepository.findMemberIdsByVacationIdAndMemberIdIn(vacationId, memberIds));

        List<VacationStamp> newStamps = members.stream()
                .filter(member -> !alreadyAddedIds.contains(member.getId()))
                .map(member -> VacationStamp.create(member, vacation))
                .toList();
        vacationStampRepository.saveAll(newStamps);

        return newStamps.size();
    }

    public List<VacationStampResponse> getVacationStamps(Long vacationId) {
        findVacation(vacationId);

        return vacationStampRepository.findAllByVacationIdWithMember(vacationId).stream()
                .map(VacationStampResponse::from)
                .toList();
    }

    private Vacation findVacation(Long vacationId) {
        return vacationRepository
                .findById(vacationId)
                .orElseThrow(() -> new NoSuchElementException("방학 회차를 찾을 수 없습니다: " + vacationId));
    }
}

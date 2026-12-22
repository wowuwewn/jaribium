package com.jaribium.removal;

import com.jaribium.global.exception.GlobalException;
import com.jaribium.member.MemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RemovalService {
    // 학습과 시연을 위한 임시 기준
    private static final int CANDIDATE_COUNT = 3;

    private final RemovalRequestRepository requestRepository;
    private final RemovalSlotRepository slotRepository;
    private final MemberRepository memberRepository;

    // 후보 여부는 저장하지 않고 조회할 때 신청 건수로 계산한다.
    public List<SlotResponse> findSlots() {
        return requestRepository.countActiveBySlot(LocalDate.now()).stream()
                .sorted(Comparator.comparing(SlotCount::removalDate)
                        .thenComparing(SlotCount::timeSlot)
                        .thenComparing(SlotCount::area))
                .map(slot -> SlotResponse.of(slot, CANDIDATE_COUNT))
                .toList();
    }

    public List<RemovalRequestResponse> findMine(long memberId) {
        return requestRepository.findByMemberIdOrderByIdDesc(memberId).stream()
                .map(RemovalRequestResponse::from)
                .toList();
    }

    @Transactional
    public RemovalRequestResponse apply(long memberId, Area area, LocalDate date, TimeSlot timeSlot, String furniture) {
        if (date.isBefore(LocalDate.now())) {
            throw new GlobalException("400-3", "지난 날짜는 신청할 수 없습니다.");
        }

        RemovalSlot slot = slotRepository.findByAreaAndRemovalDateAndTimeSlot(area, date, timeSlot)
                .orElseGet(() -> slotRepository.save(new RemovalSlot(area, date, timeSlot)));

        if (requestRepository.existsByMemberIdAndSlotIdAndStatus(memberId, slot.getId(), RequestStatus.ACTIVE)) {
            throw new GlobalException("409-2", "같은 일정에 이미 신청했습니다.");
        }

        RemovalRequest request = requestRepository.save(
                new RemovalRequest(memberRepository.getReferenceById(memberId), slot, furniture));
        return RemovalRequestResponse.from(request);
    }

    @Transactional
    public void cancel(long memberId, long requestId) {
        requestRepository.findById(requestId)
                .orElseThrow(() -> new GlobalException("404-1", "신청을 찾을 수 없습니다."))
                .cancel(memberId);
    }
}

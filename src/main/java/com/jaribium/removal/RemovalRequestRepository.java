package com.jaribium.removal;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface RemovalRequestRepository extends JpaRepository<RemovalRequest, Long> {
    boolean existsByMemberIdAndSlotIdAndStatus(long memberId, long slotId, RequestStatus status);

    @EntityGraph(attributePaths = "slot")
    List<RemovalRequest> findByMemberIdOrderByIdDesc(long memberId);

    // 취소된 신청은 세지 않는다.
    @Query("""
            select new com.jaribium.removal.SlotCount(s.area, s.removalDate, s.timeSlot, count(r))
            from RemovalRequest r
            join r.slot s
            where r.status = com.jaribium.removal.RequestStatus.ACTIVE
              and s.removalDate >= :from
            group by s.area, s.removalDate, s.timeSlot
            """)
    List<SlotCount> countActiveBySlot(LocalDate from);
}

package com.jaribium.removal;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDate;
import java.util.Optional;

public interface RemovalSlotRepository extends JpaRepository<RemovalSlot, Long> {
    // 같은 일정의 신청을 한 건씩 처리해 중복 신청 검사가 어긋나지 않게 한다.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<RemovalSlot> findByAreaAndRemovalDateAndTimeSlot(Area area, LocalDate removalDate, TimeSlot timeSlot);
}

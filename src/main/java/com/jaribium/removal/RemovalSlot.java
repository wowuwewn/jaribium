package com.jaribium.removal;

import com.jaribium.global.jpa.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

// 지역, 날짜, 시간대가 같은 신청을 하나로 묶는 단위
@Entity
@Getter
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"area", "removal_date", "time_slot"}))
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RemovalSlot extends BaseEntity {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Area area;

    @Column(name = "removal_date", nullable = false)
    private LocalDate removalDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "time_slot", nullable = false)
    private TimeSlot timeSlot;

    public RemovalSlot(Area area, LocalDate removalDate, TimeSlot timeSlot) {
        this.area = area;
        this.removalDate = removalDate;
        this.timeSlot = timeSlot;
    }
}

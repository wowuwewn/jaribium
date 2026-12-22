package com.jaribium.removal;

import com.jaribium.global.exception.GlobalException;
import com.jaribium.global.jpa.BaseEntity;
import com.jaribium.member.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RemovalRequest extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Member member;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private RemovalSlot slot;

    @Column(nullable = false, length = 50)
    private String furniture;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RequestStatus status = RequestStatus.ACTIVE;

    public RemovalRequest(Member member, RemovalSlot slot, String furniture) {
        this.member = member;
        this.slot = slot;
        this.furniture = furniture;
    }

    public void cancel(long memberId) {
        if (member.getId() != memberId) {
            throw new GlobalException("403-1", "본인의 신청만 취소할 수 있습니다.");
        }
        if (status == RequestStatus.CANCELED) {
            throw new GlobalException("409-3", "이미 취소한 신청입니다.");
        }
        status = RequestStatus.CANCELED;
    }
}

package com.tenco.blog.payment;

import com.tenco.blog.user.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.springframework.data.annotation.CreatedDate;

import java.sql.Timestamp;


/**
 * 결제 내역 엔티티 (포트원 PG 연동)
 * 포인트 충전 시 발생할 실제 결제 1건을 기록한다.
 * - paymentId : 우리 서버가 발급한 결제 건 식별자 (PG 전달)
 * - pgTxId : PG사 거래 번호(포트원 단건 조회에서 응답 받을 예정)
 * - amount : 결제 금액
 * - status : PAID (결제 완료), CANCEL(취소), ...
 * - createdAt
 */

@Data
@NoArgsConstructor
@Entity
@Table(name = "payment_tb")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // 결제 식별자
    @Column(nullable = false, unique = true)
    private String paymentId;

    // PG사 거래번호 (NULL 값이 들어올 수도 있음)
    private String pgTxId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false)
    private Integer amount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    @CreationTimestamp
    private Timestamp createdAt;

    @Builder
    public Payment(String paymentId, String pgTxId, User user,
                   Integer amount, Status status, Timestamp createdAt) {
        this.paymentId = paymentId;
        this.pgTxId = pgTxId;
        this.user = user;
        this.amount = amount;
        this.status = status;
        this.createdAt = createdAt;
    }
}

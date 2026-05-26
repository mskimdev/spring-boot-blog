package com.tenco.blog.purchase;

import com.tenco.blog.board.Board;
import com.tenco.blog.user.User;
import jakarta.persistence.*;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.sql.Timestamp;

/**
 * 구매 내약 엔티티
 * User와 Board의 구매 이력 관계를 표현 함
 *
 * 한 사람의 사용자는 여러 게시글을 구매할 수 있다.
 * 한 게시글은 여러 사용자에게 구매 될 수 있다.
 * User : Board - N:N 관계로 표현이 되기 대문에 중간 테이블 생성이 필요함
 * Purchase : User --> @ManyToOne --> join column 이름 지정
 * Purchase : Board --> @ManyToOne -->
 */

@Data
@Entity
@NoArgsConstructor
@Table(name = "purchase_tb",
        uniqueConstraints = {
        @UniqueConstraint(name = "uk_purchase", columnNames = {"user_id", "board_id"})
})
public class Purchase {

    // 복합키.. DB 물리적 구조 유니크 설정 필요
    // id 추가
    // 누가 구매를 했는지 정보 저장
    // 어떤 게시글을 구매했는지 정보 저장
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "board_id")
    private Board board;

    // 게시글 구매 금액 (500 포인트 고정 예정) 지불한 포인트를 이력 관리
    @Column(nullable = false)
    private Integer price;

    @CreationTimestamp
    private Timestamp createdAt;

    @Builder
    public Purchase(User user, Board board, Integer price) {
        this.user = user;
        this.board = board;
        this.price = price;
    }

    public Purchase buyBoard(User user, Board board, Integer price){

        return Purchase.builder()
                .user(user)
                .board(board)
                .price(price)
                .build();
    }
}

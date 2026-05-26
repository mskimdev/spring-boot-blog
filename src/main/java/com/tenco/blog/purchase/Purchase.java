package com.tenco.blog.purchase;

import jakarta.persistence.Table;

/**
 * 구매 내약 엔티티
 * User와 Board의 구매 이력 관계를 표현 함
 *
 * 한 사람의 사용자는 여러 게시글을 구매할 수 있다.
 * 한 게시글은 여러 사용자에게 구매 될 수 있다.
 * User : Board - N:N 관계로 표현이 되기 대문에 중간 테이블 생성이 필요함
 */

@Table(name = "purchase_tb")
public class Purchase {
}

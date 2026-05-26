package com.tenco.blog.purchase;

import com.tenco.blog._core.errors.Exception400;
import com.tenco.blog._core.errors.Exception404;
import com.tenco.blog.board.Board;
import com.tenco.blog.board.BoardRepository;
import com.tenco.blog.user.User;
import com.tenco.blog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PurchaseService {

    private final PurchaseRepository purchaseRepository;
    private final BoardRepository boardRepository;
    private final UserRepository userRepository;

    // 유료 게시글 기본 가격 설정
    private static final Integer PREMIUM_BOARD_PRICE = 500;

    /**
     * 유료 게시글 구매 로직
     *
     * 트랜잭션처리 : 포인트 차감과 구매 내역(저장)을 하나의 트랜잭션으로 묶어준다.
     *
     */
    @Transactional
    public User 구매하기(Integer userId, Integer boardId){

        // 1. 게시글 조회
        Board boardEntity = boardRepository.findById(boardId).orElseThrow(
                () -> new Exception404("게시물을 찾을 수 없습니다.")
        );

        // 2. 유료 게시글 여부 확인


        // 3. 작성자가 자신의 게시글을 구매하려는 경우 방지
        if(boardEntity.getUser() != null && boardEntity.getUser().getId().equals(userId)){
            throw new Exception400("자신이 작성한 게시글을 구매할 수 없습니다.");
        }

        // 4. 이미 구매한 게시글인지 확인
        if(purchaseRepository.existsByUserIdAndBoardId(userId, boardId)){
            throw new Exception400("이미 구매한 게시글입니다.");
        }

        // 5. 사용자 조회
        User userEntity = userRepository.findById(userId).orElseThrow(
                () -> new Exception404("사용자를 찾을 수 없습니다.")
        );

        userEntity.deductPoint(PREMIUM_BOARD_PRICE);

        Purchase purchase = Purchase
                .builder()
                .user(userEntity)
                .board(boardEntity)
                .price(PREMIUM_BOARD_PRICE)
                .build();

        purchaseRepository.save(purchase);


        // 세션 동기화를 위한 User 반환 + 차감된 포인트 update
        return userRepository.save(userEntity);
    }


    // 상세 보기 진입시 (유료 게시글이라면)
    // 구매 여부 확인
    public boolean 구매여부확인(Integer userId, Integer boardId){
        if(userId == null || boardId == null){
            return false;
        }
        return purchaseRepository.existsByUserIdAndBoardId(userId, boardId);
    }

}

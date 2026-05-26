package com.tenco.blog.user;

import com.tenco.blog._core.util.Define;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserApiController {

    private final MailService mailService;
    private final UserService userService;

    // 주소 설계 : POST http://localhost:8080/api/email/send
    // @RequestBody : 클라이언트 단에서 application/json 형식으로 요청을 준다.
    // 생성된 HTTP 요청 메시지에서 요청 본문(body) 값을 추출해서 객체로 전환해라.
    @PostMapping("/api/email/send")
    public ResponseEntity<?> sendEmail(@RequestBody UserRequest.EmailCheckDTO reqDTO){
        reqDTO.validate();

        mailService.인증번호발송(reqDTO.getEmail());

        return ResponseEntity.ok(Map.of("message", "인증번호 발송 됨"));
    }

    @PostMapping("/api/email/verify")
    public ResponseEntity<?> checkEmail(@RequestBody UserRequest.EmailCheckDTO reqDTO, HttpSession session){
        reqDTO.validate();

        if(mailService.인증번호검증(reqDTO)){
            return ResponseEntity.ok(Map.of("message", "이메일 인증이 완료되었습니다."));
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("message", "인증번호가 일치하지 않습니다."));
    }

    @PostMapping("/api/point/charge")
    public ResponseEntity<?>  chargePont(@RequestBody UserRequest.PointChargeDTO reqDTO, HttpSession session){
        // 1. 유효성 검사
        reqDTO.validate();

        // 2. 세션에서 사용자 정보 추출
        User sessionUser = (User) session.getAttribute(Define.SESSION_USER);
        if(sessionUser == null){
            return ResponseEntity.status(401).body(Map.of("message", "로그인이 필요합니다."));
        }

        // 3. 포인트 충전 처리
        User updatedUser = userService.포인트충전(sessionUser.getId(), reqDTO.getAmount());
        // 4. 세션 동기화 처리
        session.setAttribute(Define.SESSION_USER, updatedUser);

        return ResponseEntity.ok().body(Map.of(
                "message", "포인트가 충전되었습니다.",
                "point", updatedUser.getPoint()));

    }

}

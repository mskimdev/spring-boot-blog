package com.tenco.blog.user;

import com.tenco.blog._core.util.MailUtil;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

/**
 * 메일 발송 서비스
 * - 비즈니스 로직
 *  1. 인증 번호 생성
 *  2. 이메일 발송
 *  3. 세션에 인증번호 저장(검증용)
 */
@Service
@RequiredArgsConstructor
public class MailService {

    // 스프링 부트가 제공하는 메일 발송 객체
    // application-dev.yml에 설정된 STMP 정보를 사용하여 메일 발송
    private final JavaMailSender javaMailSender;
    private final HttpSession session;

    public void 인증번호발송(String email){
        // 1. 인증 번호 생성
        String code = MailUtil.generateRandomCode();
        System.out.println("생성된 인증 번호 : " + code);

        // 2. 이메일 발송 메시지 생성
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();

        try {
            // true 멀티파트 허용 (파일 사용도 허용)
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true , "UTF-8");

            helper.setTo(email); // 받는 사람 설정
            helper.setSubject("[m-blog 회원가입 인증 번호]"); // 메일의 제목 설정
            helper.setText("<h3>인증 번호는 " + code +"입니다.</h3>", true);
            javaMailSender.send(mimeMessage);

            // 세션에 인증번호 임시 저장
            session.setAttribute("code_" + email, code);
            System.out.println("인증번호 발송 완료 : " + code); // TODO - 추후 삭제

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean 인증번호검증(UserRequest.EmailCheckDTO reqDTO) {
        if(reqDTO.getCode().equals(session.getAttribute("code_" + reqDTO.getEmail()))){
            session.removeAttribute("code_" + reqDTO.getEmail());
            session.setAttribute("verified_email", reqDTO.getEmail());

            return true;
        }
        return false;
    }
}

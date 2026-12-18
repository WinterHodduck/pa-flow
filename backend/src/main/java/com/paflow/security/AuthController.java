package com.paflow.security;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final LoginAttemptService loginAttemptService;

    // SecurityConfig에서 @Bean으로 등록한 두 객체를 생성자 주입으로 받음
    public AuthController(AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            LoginAttemptService loginAttemptService) {
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.loginAttemptService = loginAttemptService;
    }

    // POST /api/auth/login
    // @RequestBody: 요청 본문의 JSON을 LoginRequest 객체로 바꿔서 받음 (Jackson이 변환)
    // @Valid: LoginRequest 안의 @NotBlank, @Email 규칙을 검사하라는 표시
    // (3-6의 @RequestParam 검증과 달리, 본문 객체 안을 검사하려면 @Valid가 꼭 필요)
    // HttpServletRequest / HttpServletResponse: 이번 요청과 응답 객체. 세션을 다루려고 받음
    // (매개변수에 적어 두기만 하면 Spring이 알아서 넣어 줌)
    @PostMapping("/auth/login")
    public MeResponse login(@RequestBody @Valid LoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        // ① 로그인 "시도서": 아직 확인 안 된(unauthenticated) 이메일 + 비밀번호 묶음
        UsernamePasswordAuthenticationToken attempt = UsernamePasswordAuthenticationToken
                .unauthenticated(request.email(), request.password());

        // ② 인증 + 결과 기록 (4-6)
        // 변수를 try 밖에서 먼저 선언: try { } 안에서 선언하면 try 블록이 끝날 때 변수도 사라져서
        // 아래 ③④⑤에서 쓸 수 없음 (03 문서 12번: 지역 변수는 선언한 블록 안에서만)
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(attempt);
        } catch (BadCredentialsException e) {
            // 비밀번호가 틀렸거나 없는 이메일일 때만 여기로 옴
            // (잠긴 계정은 LockedException, 퇴사자는 DisabledException이라 여기로 안 옴 → 카운트도 안 늘어남)
            loginAttemptService.recordFailure(request.email()); // 별도 트랜잭션에서 +1 후 커밋
            throw e; // 다시 던짐 → GlobalExceptionHandler가 401 LOGIN_FAILED로 응답 (03 문서 47번)
        }

        // 여기까지 왔다면 인증 성공 → 실패 횟수 초기화
        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        loginAttemptService.recordSuccess(user.getEmployeeId());

        // ③ 세션 고정 공격 방어: 로그인 전에 쓰던 세션이 있다면 세션 번호(JSESSIONID)를 새로 바꿈
        // 해커가 미리 심어 둔 세션 번호로 피해자가 로그인하면, 해커도 그 번호로 로그인 상태가 되는 공격을 막음
        // getSession(false): 세션이 있으면 가져오고, 없으면 새로 만들지 말고 null
        HttpSession existing = httpRequest.getSession(false);
        if (existing != null) {
            httpRequest.changeSessionId();
        }

        // ④ 로그인 결과를 "이번 요청"과 "다음 요청들" 모두에서 쓸 수 있게 저장
        // SecurityContext: 로그인 정보(Authentication)를 담는 상자
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        // SecurityContextHolder: "이번 요청"이 끝날 때까지 쓰는 보관소 → 요청이 끝나면 비워짐
        SecurityContextHolder.setContext(context);
        // securityContextRepository.save: "세션"에 저장 → 다음 요청에서 필터가 꺼내 씀
        // ⚠️ 이 줄이 없으면 로그인 API는 200인데, 바로 다음 /api/me 요청은 401이 됨
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        // ⑤ 응답: 위에서 이미 user를 꺼냈으니 그 변수를 그대로 사용
        return MeResponse.from(user);
    }

    @GetMapping("/me")
    public MeResponse me(@AuthenticationPrincipal CustomUserDetails user) {
        return MeResponse.from(user);
    }

}

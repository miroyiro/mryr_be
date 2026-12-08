package com.miroyiro.backend.global.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import static org.springframework.security.test.web.servlet.request
        .SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.security.test.web.servlet.setup
        .SecurityMockMvcConfigurers.springSecurity;

import static org.springframework.test.web.servlet.request
        .MockMvcRequestBuilders.*;

import static org.springframework.test.web.servlet.result
        .MockMvcResultMatchers.*;

import java.util.List;
import java.util.Optional;

import com.miroyiro.backend.domain.auth.entity.User;
import com.miroyiro.backend.domain.auth.repository.AuthRepository;
import com.miroyiro.backend.global.security.internal.InternalKeyFilter;
import com.miroyiro.backend.global.security.jwt.JwtAuthenticationFilter;
import com.miroyiro.backend.global.security.jwt.JwtProvider;

import io.jsonwebtoken.JwtException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.web.servlet.FilterRegistrationBean;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import org.springframework.security.config.annotation.web.configuration
        .EnableWebSecurity;

import org.springframework.test.context.junit.jupiter.web.SpringJUnitWebConfig;

import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

/**
 * 실제 SecurityConfig와 SecurityFilterChain을 사용하는 인증 테스트.
 * DB, Flyway 및 외부 API 연결 없이 실행한다.
 */
@SpringJUnitWebConfig(SecurityConfigTest.TestConfig.class)
class SecurityConfigTest {

    private static final String INTERNAL_KEY = "test-internal-key";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private JwtProvider jwtProvider;

    @Autowired
    private AuthRepository authRepository;

    @Autowired
    @Qualifier("jwtFilterRegistration")
    private FilterRegistrationBean<JwtAuthenticationFilter>
            jwtFilterRegistration;

    @Autowired
    @Qualifier("internalKeyFilterRegistration")
    private FilterRegistrationBean<InternalKeyFilter>
            internalKeyFilterRegistration;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(context)
                .apply(springSecurity())
                .build();
    }

    /**
     * 테스트에 필요한 Spring Bean만 등록한다.
     */
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    @Import({
            SecurityConfig.class,
            InternalKeyFilter.class,
            JwtAuthenticationFilter.class,
            TestController.class
    })
    static class TestConfig {

        @Bean
        MiroyiroProperties miroyiroProperties() {
            return new MiroyiroProperties(
                    new MiroyiroProperties.Internal(INTERNAL_KEY),
                    null,
                    null,
                    new MiroyiroProperties.Cors(
                            List.of("http://localhost:5173")
                    )
            );
        }

        @Bean
        JwtProvider jwtProvider() {
            return mock(JwtProvider.class);
        }

        @Bean
        AuthRepository authRepository() {
            return mock(AuthRepository.class);
        }
    }

    /**
     * 인증을 통과하면 200을 반환하는 테스트 전용 Controller.
     * 실제 서비스 및 DB 로직은 실행하지 않는다.
     */
    @RestController
    static class TestController {

        @RequestMapping({
                "/api/health",
                "/api/auth/signup",
                "/api/auth/login",
                "/api/auth/refresh",
                "/api/auth/me",
                "/api/auth/logout",
                "/api/auth/google",
                "/api/auth/google/callback",
                "/api/auth/unknown",
                "/api/artists/{id}",
                "/api/artists/{id}/follow",
                "/api/anime/{id}/follow",
                "/api/calendar",
                "/api/calendar/{id}",
                "/api/home/feed",
                "/api/home/feed/guest",
                "/api/home/onboarding/follow",
                "/api/admin/artists",
                "/internal",
                "/internal/pipeline/events",
                "/unknown"
        })
        String ok() {
            return "OK";
        }
    }

    // 1. Health Check 공개
    @Test
    void healthIsPublic() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk());
    }

    // 2. 회원가입 및 로그인 공개
    @Test
    void signupAndLoginArePublic() throws Exception {
        mockMvc.perform(post("/api/auth/signup"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isOk());
    }

    // 3. Refresh Token 재발급 공개
    @Test
    void refreshIsPublic() throws Exception {
        mockMvc.perform(post("/api/auth/refresh"))
                .andExpect(status().isOk());
    }

    // 4. OAuth 로그인 및 콜백 공개
    @Test
    void oauthEndpointsArePublic() throws Exception {
        mockMvc.perform(get("/api/auth/google"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/auth/google/callback"))
                .andExpect(status().isOk());
    }

    // 5. 아티스트 상세 조회 공개
    @Test
    void artistDetailIsPublic() throws Exception {
        mockMvc.perform(get("/api/artists/1"))
                .andExpect(status().isOk());
    }

    // 6. 게스트 피드 공개
    @Test
    void guestFeedIsPublic() throws Exception {
        mockMvc.perform(get("/api/home/feed/guest"))
                .andExpect(status().isOk());
    }

    // 7. 내 정보 조회 로그인 필수
    @Test
    void meRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    // 8. 로그아웃 로그인 필수
    @Test
    void logoutRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/auth/logout"))
                .andExpect(status().isUnauthorized());
    }

    // 9. 캘린더 API 로그인 필수
    @Test
    void calendarRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/calendar"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/api/calendar"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/calendar/1"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/calendar/1"))
                .andExpect(status().isUnauthorized());
    }

    // 10. 아티스트 팔로우 및 언팔로우 로그인 필수
    @Test
    void artistFollowRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/artists/1/follow"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/artists/1/follow"))
                .andExpect(status().isUnauthorized());
    }

    // 11. 애니 팔로우 및 언팔로우 로그인 필수
    @Test
    void animeFollowRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/anime/1/follow"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/anime/1/follow"))
                .andExpect(status().isUnauthorized());
    }

    // 12. 홈 피드 로그인 필수
    @Test
    void homeFeedRequiresAuthentication() throws Exception {
        mockMvc.perform(get("/api/home/feed"))
                .andExpect(status().isUnauthorized());
    }

    // 13. 최초 시작 관심사 저장 로그인 필수
    @Test
    void onboardingRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/home/onboarding/follow"))
                .andExpect(status().isUnauthorized());
    }

    // 14. 로그인한 사용자의 인증 필수 API 접근 허용
    @Test
    void authenticatedUserCanAccessProtectedEndpoints()
            throws Exception {

        mockMvc.perform(
                get("/api/auth/me")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/calendar")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/artists/1/follow")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                delete("/api/artists/1/follow")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/anime/1/follow")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                delete("/api/anime/1/follow")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                get("/api/home/feed")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());

        mockMvc.perform(
                post("/api/home/onboarding/follow")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isOk());
    }

    // 15. 비로그인 관리자 API 접근 차단
    @Test
    void adminEndpointRequiresAuthentication() throws Exception {
        mockMvc.perform(post("/api/admin/artists"))
                .andExpect(status().isUnauthorized());
    }

    // 16. 일반 사용자의 관리자 API 접근 차단
    @Test
    void normalUserCannotAccessAdminEndpoint() throws Exception {
        mockMvc.perform(
                post("/api/admin/artists")
                        .with(user("1").roles("USER"))
        )
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code")
                        .value("FORBIDDEN"))
                .andExpect(jsonPath("$.error.message")
                        .value("접근 권한이 없습니다."));
    }

    // 17. 관리자의 관리자 API 접근 허용
    @Test
    void adminCanAccessAdminEndpoint() throws Exception {
        mockMvc.perform(
                post("/api/admin/artists")
                        .with(user("2").roles("ADMIN"))
        ).andExpect(status().isOk());
    }

    // 18. 내부 인증키 미전달 차단
    @Test
    void internalEndpointWithoutKeyIs401() throws Exception {
        mockMvc.perform(post("/internal/pipeline/events"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code")
                        .value("INVALID_INTERNAL_KEY"));
    }

    // 19. 잘못된 내부 인증키 차단
    @Test
    void internalEndpointWithWrongKeyIs401() throws Exception {
        mockMvc.perform(
                post("/internal/pipeline/events")
                        .header(InternalKeyFilter.HEADER, "wrong-key")
        )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code")
                        .value("INVALID_INTERNAL_KEY"));
    }

    // 20. 정상 내부 인증키 접근 허용
    @Test
    void internalEndpointWithRightKeyIsAllowed() throws Exception {
        mockMvc.perform(
                post("/internal/pipeline/events")
                        .header(InternalKeyFilter.HEADER, INTERNAL_KEY)
        ).andExpect(status().isOk());
    }

    // 21. /internal 경로 자체도 인증키 검사
    @Test
    void internalRootRequiresKey() throws Exception {
        mockMvc.perform(get("/internal"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code")
                        .value("INVALID_INTERNAL_KEY"));
    }

    // 22. 사용자 JWT 인증만으로 내부 API 접근 불가
    @Test
    void authenticatedUserCannotBypassInternalKey()
            throws Exception {

        mockMvc.perform(
                post("/internal/pipeline/events")
                        .with(user("2").roles("ADMIN"))
        ).andExpect(status().isUnauthorized());
    }

    // 23. 잘못된 JWT 차단
    @Test
    void invalidJwtIsRejected() throws Exception {
        when(jwtProvider.getUserId("invalid-token"))
                .thenThrow(new JwtException("Invalid token"));

        mockMvc.perform(
                get("/api/auth/me")
                        .header(
                                "Authorization",
                                "Bearer invalid-token"
                        )
        ).andExpect(status().isUnauthorized());
    }

    // 24. 정상 JWT 및 사용자 조회 성공
    @Test
    void validJwtIsAccepted() throws Exception {
        User account = mock(User.class);

        when(account.getId()).thenReturn(1L);
        when(account.getRole()).thenReturn("user");

        when(jwtProvider.getUserId("valid-token"))
                .thenReturn(1L);

        when(authRepository.findByIdAndDeletedAtIsNull(1L))
                .thenReturn(Optional.of(account));

        mockMvc.perform(
                get("/api/auth/me")
                        .header(
                                "Authorization",
                                "Bearer valid-token"
                        )
        ).andExpect(status().isOk());
    }

    // 25. JWT가 유효해도 사용자가 없으면 차단
    @Test
    void jwtWithMissingUserIsRejected() throws Exception {
        when(jwtProvider.getUserId("missing-user-token"))
                .thenReturn(999999L);

        when(authRepository.findByIdAndDeletedAtIsNull(999999L))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                get("/api/auth/me")
                        .header(
                                "Authorization",
                                "Bearer missing-user-token"
                        )
        ).andExpect(status().isUnauthorized());
    }

    // 26. 정의되지 않은 인증 API 차단
    @Test
    void unknownAuthEndpointIsDenied() throws Exception {
        mockMvc.perform(
                get("/api/auth/unknown")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isForbidden());
    }

    // 27. 허용되지 않은 일반 경로 차단
    @Test
    void unknownEndpointIsDenied() throws Exception {
        mockMvc.perform(get("/unknown"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(
                get("/unknown")
                        .with(user("1").roles("USER"))
        ).andExpect(status().isForbidden());
    }

    // 28. 필터 서블릿 자동 등록 비활성화 확인
    @Test
    void servletFilterRegistrationIsDisabled() {
        assertThat(jwtFilterRegistration.isEnabled())
                .isFalse();

        assertThat(internalKeyFilterRegistration.isEnabled())
                .isFalse();
    }
}

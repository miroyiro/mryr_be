package com.miroyiro.backend.global.security.internal;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import com.miroyiro.backend.global.config.MiroyiroProperties;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

/** DB·스프링 컨텍스트 없이 도는 단위 테스트. */
class InternalKeyFilterTest {

    private static InternalKeyFilter filter(String key) {
        return new InternalKeyFilter(
                new MiroyiroProperties(
                        new MiroyiroProperties.Internal(key),
                        null,
                        null,
                        new MiroyiroProperties.Cors(List.of())
                )
        );
    }

    private static int run(
            InternalKeyFilter f,
            String uri,
            String header
    ) throws Exception {

        return run(f, uri, "", header);
    }

    private static int run(
            InternalKeyFilter f,
            String uri,
            String contextPath,
            String header
    ) throws Exception {

        MockHttpServletRequest req =
                new MockHttpServletRequest("POST", uri);

        req.setContextPath(contextPath);

        if (header != null) {
            req.addHeader(InternalKeyFilter.HEADER, header);
        }

        MockHttpServletResponse res =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        f.doFilter(req, res, chain);

        // 인증 성공 또는 검사 제외 시 필터 체인 통과 확인
        if (res.getStatus() == 200) {
            assertThat(chain.getRequest()).isSameAs(req);
        }

        return res.getStatus();
    }

    // 기존 테스트 1: 정상 인증키 통과
    @Test
    void rightKeyPasses() throws Exception {
        assertThat(
                run(filter("k1"), "/internal/pipeline/events", "k1")
        ).isEqualTo(200);
    }

    // 기존 테스트 2: 잘못된 인증키 및 인증키 미전달 차단
    @Test
    void wrongOrMissingKeyIs401() throws Exception {
        assertThat(
                run(filter("k1"), "/internal/pipeline/events", "nope")
        ).isEqualTo(401);

        assertThat(
                run(filter("k1"), "/internal/pipeline/events", null)
        ).isEqualTo(401);
    }

    // 기존 테스트 3: 인증키 설정값이 비어 있으면 차단
    @Test
    void emptyConfiguredKeyRejectsAll() throws Exception {
        assertThat(
                run(filter(""), "/internal/catalog/names", "")
        ).isEqualTo(401);
    }

    // 기존 테스트 4: 내부 API가 아닌 경로는 검사 제외
    @Test
    void nonInternalPathIsIgnored() throws Exception {
        assertThat(
                run(filter("k1"), "/api/health", null)
        ).isEqualTo(200);
    }

    // 추가 테스트 1: /internal 경로 인증키 미전달
    @Test
    void internalRootWithoutKeyIs401() throws Exception {
        assertThat(
                run(filter("k1"), "/internal", null)
        ).isEqualTo(401);
    }

    // 추가 테스트 2: /internal 경로 정상 인증키 전달
    @Test
    void internalRootWithRightKeyPasses() throws Exception {
        assertThat(
                run(filter("k1"), "/internal", "k1")
        ).isEqualTo(200);
    }

    // 추가 테스트 3: /internal/ 경로 인증키 미전달
    @Test
    void internalTrailingSlashWithoutKeyIs401() throws Exception {
        assertThat(
                run(filter("k1"), "/internal/", null)
        ).isEqualTo(401);
    }

    // 추가 테스트 4: context path가 있는 내부 API 인증 실패
    @Test
    void internalPathWithContextPathWithoutKeyIs401()
            throws Exception {

        assertThat(
                run(
                        filter("k1"),
                        "/backend/internal/pipeline/events",
                        "/backend",
                        null
                )
        ).isEqualTo(401);

        assertThat(
                run(
                        filter("k1"),
                        "/backend/internal/pipeline/events",
                        "/backend",
                        "nope"
                )
        ).isEqualTo(401);
    }

    // 추가 테스트 5: context path가 있는 내부 API 인증 성공
    @Test
    void internalPathWithContextPathAndRightKeyPasses()
            throws Exception {

        assertThat(
                run(
                        filter("k1"),
                        "/backend/internal/pipeline/events",
                        "/backend",
                        "k1"
                )
        ).isEqualTo(200);
    }

    // 추가 테스트 6: 유사 경로는 내부 API로 판단하지 않음
    @Test
    void similarInternalPathIsIgnored() throws Exception {
        assertThat(
                run(filter("k1"), "/internal-test", null)
        ).isEqualTo(200);

        assertThat(
                run(filter("k1"), "/internalized", null)
        ).isEqualTo(200);

        assertThat(
                run(
                        filter("k1"),
                        "/backend/api/health",
                        "/backend",
                        null
                )
        ).isEqualTo(200);
    }

    // 추가 테스트 7: 인증키 설정값이 null이면 차단
    @Test
    void nullConfiguredKeyRejectsAll() throws Exception {
        assertThat(
                run(filter(null), "/internal/pipeline/events", "k1")
        ).isEqualTo(401);

        assertThat(
                run(filter(null), "/internal/pipeline/events", null)
        ).isEqualTo(401);
    }

    // 추가 테스트 8: 인증 실패 응답 및 필터 체인 차단 검증
    @Test
    void invalidKeyReturnsExpectedJsonResponse() throws Exception {

        MockHttpServletRequest req =
                new MockHttpServletRequest(
                        "POST",
                        "/internal/pipeline/events"
                );

        req.addHeader(InternalKeyFilter.HEADER, "nope");

        MockHttpServletResponse res =
                new MockHttpServletResponse();

        MockFilterChain chain = new MockFilterChain();

        filter("k1").doFilter(req, res, chain);

        assertThat(res.getStatus()).isEqualTo(401);

        assertThat(res.getContentType())
                .startsWith("application/json");

        assertThat(res.getCharacterEncoding())
                .isEqualTo("UTF-8");

        assertThat(res.getContentAsString())
                .isEqualTo(
                        "{\"error\":{\"code\":\"INVALID_INTERNAL_KEY\","
                        + "\"message\":\"invalid internal key\"}}"
                );

        assertThat(chain.getRequest()).isNull();
    }
}

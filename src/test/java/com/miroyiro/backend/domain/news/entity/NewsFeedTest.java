package com.miroyiro.backend.domain.news.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;

/** DB·스프링 컨텍스트 없이 도는 소식 본문 단위 테스트. */
class NewsFeedTest {

    private static NewsFeed news(String source) {
        return new NewsFeed(
                source,
                "https://example.com/test/news"
        );
    }

    @Test
    void manualNewsAllowsContent() {
        NewsFeed n = news("manual");

        n.setContent("관리자가 직접 작성한 본문");

        assertThat(n.getContent())
                .isEqualTo("관리자가 직접 작성한 본문");
    }

    @Test
    void manualNewsAllowsContentUpdate() {
        NewsFeed n = news("manual");

        n.setContent("기존 본문");
        n.setContent("수정된 본문");

        assertThat(n.getContent())
                .isEqualTo("수정된 본문");
    }

    @Test
    void manualNewsAllowsContentRemoval() {
        NewsFeed n = news("manual");

        n.setContent("기존 본문");
        n.setContent(null);

        assertThat(n.getContent()).isNull();
    }

    @Test
    void xNewsRejectsContent() {
        NewsFeed n = news("x");

        assertThatThrownBy(() -> n.setContent("외부 소식 본문"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(n.getContent()).isNull();
    }

    @Test
    void umjNewsRejectsContent() {
        NewsFeed n = news("umj");

        assertThatThrownBy(() -> n.setContent("외부 소식 본문"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(n.getContent()).isNull();
    }

    @Test
    void aniplusNewsRejectsContent() {
        NewsFeed n = news("aniplus");

        assertThatThrownBy(() -> n.setContent("외부 소식 본문"))
                .isInstanceOf(IllegalArgumentException.class);

        assertThat(n.getContent()).isNull();
    }

    @Test
    void externalNewsAllowsNullContent() {
        for (String source : List.of("x", "umj", "aniplus")) {
            NewsFeed n = news(source);

            n.setContent(null);

            assertThat(n.getContent()).isNull();
        }
    }

    @Test
    void newNewsHasNullContentByDefault() {
        for (String source : List.of("manual", "x", "umj", "aniplus")) {
            assertThat(news(source).getContent()).isNull();
        }
    }
}

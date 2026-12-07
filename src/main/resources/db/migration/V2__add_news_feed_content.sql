ALTER TABLE miroyiro_main.news_feed
    ADD COLUMN content TEXT;

ALTER TABLE miroyiro_main.news_feed
    ADD CONSTRAINT ck_news_content_manual
    CHECK (source = 'manual' OR content IS NULL);

COMMENT ON COLUMN miroyiro_main.news_feed.content
    IS '관리자 직접 작성 소식 본문 (manual 전용)';

-- 스탬프 변동 이력이 방학 스탬프판의 것일 때 그 스탬프판을 기록한다.
ALTER TABLE give_stamp
    ADD COLUMN vacation_stamp_id BIGINT REFERENCES vacation_stamp (id);

-- 이력 한 행은 학기 스탬프판과 방학 스탬프판 중 하나만 가리킨다.
-- 둘 다 NULL인 행은 stamp_id 칼럼이 생기기 전의 이력이다.
ALTER TABLE give_stamp
    ADD CONSTRAINT ck_give_stamp_single_board
    CHECK (stamp_id IS NULL OR vacation_stamp_id IS NULL);

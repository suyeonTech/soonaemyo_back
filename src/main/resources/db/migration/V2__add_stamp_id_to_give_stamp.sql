-- 스탬프 변동 이력이 어느 스탬프판의 것인지 기록한다.
-- 기존 행은 어느 스탬프판의 것인지 되짚을 수 없어 NULL로 둔다.
ALTER TABLE give_stamp
    ADD COLUMN stamp_id BIGINT REFERENCES stamp (id);

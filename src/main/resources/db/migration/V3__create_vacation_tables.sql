-- 방학 회차: 방학마다 최대 스탬프 수가 다르다.
CREATE TABLE vacation (
    id            BIGSERIAL PRIMARY KEY,
    vacation_year INTEGER   NOT NULL,
    season        VARCHAR   NOT NULL,
    max_stamp     INTEGER   NOT NULL,
    created_at    TIMESTAMP,
    modified_at   TIMESTAMP,
    CONSTRAINT uk_vacation_year_season UNIQUE (vacation_year, season)
);

-- 방학 스탬프판: 한 사람은 한 회차에 한 장만 가진다.
CREATE TABLE vacation_stamp (
    id          BIGSERIAL PRIMARY KEY,
    member_id   BIGINT    NOT NULL REFERENCES member (id),
    vacation_id BIGINT    NOT NULL REFERENCES vacation (id),
    stamp_num   INTEGER   NOT NULL DEFAULT 0,
    created_at  TIMESTAMP,
    modified_at TIMESTAMP,
    CONSTRAINT uk_vacation_stamp_member_vacation UNIQUE (member_id, vacation_id)
);

-- =====================================================================
-- 00. 테이블 생성 (wine 계정에서 F5 '스크립트 실행')
--  1) 1학기 DDL (14조 최종보고서 8.1 그대로)
--  2) 1학기 트리거 TRG_보조품종_중복방지
--  3) 2학기 스키마 변경 (1차 보고서 2.3)
-- 실행 순서: 00 → 01~03 → 04~08 → 10 → 11 → 12 (데이터는 10·11, 관리자 지정은 12)
-- 다시 처음부터 만들고 싶으면 맨 아래 '전체 삭제' 주석 부분을 먼저 실행
-- =====================================================================

-- ---------- 1) 1학기 DDL ----------
CREATE TABLE 지역 (
    지역ID    NUMBER PRIMARY KEY,
    국가      VARCHAR2(100) NOT NULL,
    주도      VARCHAR2(100),
    세부지역  VARCHAR2(100),
    CONSTRAINT uq_지역 UNIQUE (국가, 주도, 세부지역)
);
CREATE TABLE 양조장 (
    양조장ID  NUMBER PRIMARY KEY,
    지역ID    NUMBER NOT NULL,
    양조장명  VARCHAR2(200) NOT NULL,
    CONSTRAINT fk_양조장_지역 FOREIGN KEY (지역ID) REFERENCES 지역(지역ID),
    CONSTRAINT uq_양조장 UNIQUE (지역ID, 양조장명)
);
CREATE TABLE 품종 (
    품종ID  NUMBER PRIMARY KEY,
    품종명  VARCHAR2(100) NOT NULL UNIQUE
);
CREATE TABLE 향 (
    향ID      NUMBER PRIMARY KEY,
    향이름    VARCHAR2(100) NOT NULL UNIQUE,
    향미분류  VARCHAR2(20) NOT NULL,
    CONSTRAINT chk_향미분류 CHECK (향미분류 IN ('과일향','꽃향','허브향','오크향','향신료향','기타'))
);
CREATE TABLE 와인 (
    와인ID    NUMBER PRIMARY KEY,
    양조장ID  NUMBER NOT NULL,
    주품종ID  NUMBER NOT NULL,
    이름      VARCHAR2(200) NOT NULL,
    빈티지    NUMBER(4) CHECK (빈티지 >= 1900),
    가격      NUMBER CHECK (가격 > 0),
    외부평점  NUMBER(3) CHECK (외부평점 BETWEEN 80 AND 100),
    와인종류  VARCHAR2(20) NOT NULL,
    산미      NUMBER(1) CHECK (산미 BETWEEN 1 AND 5),
    당도      NUMBER(1) CHECK (당도 BETWEEN 1 AND 5),
    바디감    NUMBER(1) CHECK (바디감 BETWEEN 1 AND 5),
    탄닌      NUMBER(1) CHECK (탄닌 BETWEEN 1 AND 5),
    CONSTRAINT fk_와인_양조장 FOREIGN KEY (양조장ID) REFERENCES 양조장(양조장ID),
    CONSTRAINT fk_와인_주품종 FOREIGN KEY (주품종ID) REFERENCES 품종(품종ID),
    CONSTRAINT chk_와인종류 CHECK (와인종류 IN ('Red','White','Rose','Sparkling')),
    CONSTRAINT uq_와인 UNIQUE (양조장ID, 이름, 빈티지)
);
CREATE TABLE 와인_보조품종 (
    와인ID  NUMBER NOT NULL,
    품종ID  NUMBER NOT NULL,
    CONSTRAINT pk_와인_보조품종 PRIMARY KEY (와인ID, 품종ID),
    CONSTRAINT fk_보조품종_와인 FOREIGN KEY (와인ID) REFERENCES 와인(와인ID),
    CONSTRAINT fk_보조품종_품종 FOREIGN KEY (품종ID) REFERENCES 품종(품종ID)
);
CREATE TABLE 회원 (
    회원ID      VARCHAR2(50) PRIMARY KEY,
    비밀번호    VARCHAR2(200) NOT NULL,
    이름        VARCHAR2(50) NOT NULL,
    생년월일    DATE NOT NULL,
    성별        VARCHAR2(10) CHECK (성별 IN ('남','여')),
    회원가입일자 DATE DEFAULT SYSDATE
);
CREATE TABLE 시음노트 (
    시음노트ID  NUMBER PRIMARY KEY,
    회원ID      VARCHAR2(50) NOT NULL,
    와인ID      NUMBER NOT NULL,
    작성일시    TIMESTAMP DEFAULT SYSTIMESTAMP,
    당도        NUMBER(1) CHECK (당도 BETWEEN 1 AND 5),
    산미        NUMBER(1) CHECK (산미 BETWEEN 1 AND 5),
    바디감      NUMBER(1) CHECK (바디감 BETWEEN 1 AND 5),
    탄닌        NUMBER(1) CHECK (탄닌 BETWEEN 1 AND 5),
    별점        NUMBER(1) CHECK (별점 BETWEEN 1 AND 5),
    한줄평      VARCHAR2(500),
    CONSTRAINT fk_시음노트_회원 FOREIGN KEY (회원ID) REFERENCES 회원(회원ID),
    CONSTRAINT fk_시음노트_와인 FOREIGN KEY (와인ID) REFERENCES 와인(와인ID)
);
CREATE TABLE 시음노트_향 (
    시음노트ID  NUMBER NOT NULL,
    향ID        NUMBER NOT NULL,
    CONSTRAINT pk_시음노트_향 PRIMARY KEY (시음노트ID, 향ID),
    CONSTRAINT fk_노트향_시음노트 FOREIGN KEY (시음노트ID) REFERENCES 시음노트(시음노트ID),
    CONSTRAINT fk_노트향_향 FOREIGN KEY (향ID) REFERENCES 향(향ID)
);

-- ---------- 2) 1학기 트리거 ----------
CREATE OR REPLACE TRIGGER TRG_보조품종_중복방지
BEFORE INSERT OR UPDATE ON 와인_보조품종
FOR EACH ROW
DECLARE
    v_주품종ID 와인.주품종ID%TYPE;
BEGIN
    SELECT 주품종ID INTO v_주품종ID
    FROM 와인
    WHERE 와인ID = :NEW.와인ID;
    IF :NEW.품종ID = v_주품종ID THEN
        RAISE_APPLICATION_ERROR(-20001,
            '동일 품종을 주품종과 보조품종으로 동시에 등록할 수 없습니다.');
    END IF;
END;
/

-- ---------- 3) 2학기 스키마 변경 (1차 보고서 2.3) ----------
ALTER TABLE 회원 ADD (권한 VARCHAR2(10) DEFAULT '회원');
ALTER TABLE 회원 ADD CONSTRAINT chk_회원_권한 CHECK (권한 IN ('회원', '관리자'));

-- 11/25 별점 필수 (행 트리거로 평균별점을 맞게 유지하려고)
ALTER TABLE 시음노트 MODIFY (별점 NOT NULL);

-- 12/01 연쇄 트리거용 (남은 추천 수, 추천 갱신 필요)
ALTER TABLE 회원 ADD (
    남은추천수   NUMBER(3) DEFAULT 0   NOT NULL,
    추천갱신필요 CHAR(1)   DEFAULT 'N' NOT NULL
        CONSTRAINT CK_회원_추천갱신필요 CHECK (추천갱신필요 IN ('Y','N'))
);

ALTER TABLE 와인 ADD (
    시음노트수 NUMBER DEFAULT 0,
    별점합계   NUMBER DEFAULT 0,
    평균별점   NUMBER(3,2)
);

CREATE TABLE 추천결과 (
    회원ID    VARCHAR2(50) NOT NULL,
    와인ID    NUMBER       NOT NULL,
    순위      NUMBER,
    차이점수  NUMBER,
    추천일시  DATE DEFAULT SYSDATE,
    CONSTRAINT pk_추천결과 PRIMARY KEY (회원ID, 와인ID),
    CONSTRAINT fk_추천_회원 FOREIGN KEY (회원ID) REFERENCES 회원(회원ID),
    CONSTRAINT fk_추천_와인 FOREIGN KEY (와인ID) REFERENCES 와인(와인ID)
);

CREATE TABLE 시음노트_삭제이력 (
    시음노트ID NUMBER PRIMARY KEY,
    회원ID     VARCHAR2(50),
    와인ID     NUMBER,
    별점       NUMBER(1),
    작성일시   TIMESTAMP,
    삭제일시   DATE,
    삭제자     VARCHAR2(30)
);

-- 실데이터 시음노트ID가 1~300이므로 새 노트는 301부터
CREATE SEQUENCE 시음노트SEQ START WITH 301;

/* ---------- 전체 삭제 (처음부터 다시 만들 때만 이 부분을 실행) ----------
DROP SEQUENCE 시음노트SEQ;
DROP TABLE 시음노트_삭제이력;
DROP TABLE 추천결과;
DROP TABLE 시음노트_향;
DROP TABLE 시음노트;
DROP TABLE 회원;
DROP TABLE 와인_보조품종;
DROP TABLE 와인;
DROP TABLE 향;
DROP TABLE 품종;
DROP TABLE 양조장;
DROP TABLE 지역;
*/

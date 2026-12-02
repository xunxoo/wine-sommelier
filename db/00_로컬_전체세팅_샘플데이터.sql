-- =====================================================================
-- 로컬 개발용 전체 세팅 (wine 계정에서 F5 '스크립트 실행')
--  1) 1학기 DDL (14조 최종보고서 8.1 그대로)
--  2) 1학기 트리거 TRG_보조품종_중복방지
--  3) 테스트용 샘플 데이터 (실제 데이터 아님! 조장 INSERT 파일 받으면 교체)
--  4) 2학기 스키마 변경 (1차 보고서 2.3)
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

-- ---------- 3) 테스트용 샘플 데이터 ----------

INSERT INTO 지역 VALUES (1, 'France', 'Bordeaux', 'Pauillac');
INSERT INTO 지역 VALUES (2, 'France', 'Burgundy', 'Cote de Nuits');
INSERT INTO 지역 VALUES (3, 'France', 'Champagne', 'Reims');
INSERT INTO 지역 VALUES (4, 'France', 'Rhone Valley', 'Northern Rhone');
INSERT INTO 지역 VALUES (5, 'Italy', 'Tuscany', 'Chianti Classico');
INSERT INTO 지역 VALUES (6, 'Italy', 'Piedmont', 'Barolo');
INSERT INTO 지역 VALUES (7, 'Spain', 'Northern Spain', 'Rioja');
INSERT INTO 지역 VALUES (8, 'US', 'California', 'Napa Valley');
INSERT INTO 지역 VALUES (9, 'US', 'Oregon', 'Willamette Valley');
INSERT INTO 지역 VALUES (10, 'Australia', 'South Australia', 'Barossa Valley');
INSERT INTO 지역 VALUES (11, 'Chile', 'Central Valley', 'Maipo Valley');
INSERT INTO 지역 VALUES (12, 'Argentina', 'Mendoza Province', 'Mendoza');
INSERT INTO 지역 VALUES (13, 'New Zealand', 'Marlborough', 'Marlborough');
INSERT INTO 지역 VALUES (14, 'Germany', 'Mosel', 'Mosel');
INSERT INTO 지역 VALUES (15, 'Portugal', 'Douro', 'Douro');
INSERT INTO 양조장 VALUES (1, 1, 'Chateau Lafleur');
INSERT INTO 양조장 VALUES (2, 2, 'Domaine Rousseau');
INSERT INTO 양조장 VALUES (3, 3, 'Maison Dupont');
INSERT INTO 양조장 VALUES (4, 4, 'Cave de Tain');
INSERT INTO 양조장 VALUES (5, 5, 'Castello Verde');
INSERT INTO 양조장 VALUES (6, 6, 'Cantina Rossi');
INSERT INTO 양조장 VALUES (7, 7, 'Bodega Alta');
INSERT INTO 양조장 VALUES (8, 8, 'Oak Ridge Cellars');
INSERT INTO 양조장 VALUES (9, 9, 'Willow Hill');
INSERT INTO 양조장 VALUES (10, 10, 'Barossa Estate');
INSERT INTO 양조장 VALUES (11, 11, 'Vina del Sol');
INSERT INTO 양조장 VALUES (12, 12, 'Andes Peak');
INSERT INTO 양조장 VALUES (13, 13, 'Kiwi Bay');
INSERT INTO 양조장 VALUES (14, 14, 'Weingut Sonne');
INSERT INTO 양조장 VALUES (15, 15, 'Quinta do Rio');
INSERT INTO 양조장 VALUES (16, 8, 'Golden Gate Vineyards');
INSERT INTO 양조장 VALUES (17, 7, 'Bodega Luna');
INSERT INTO 양조장 VALUES (18, 2, 'Domaine Clair');
INSERT INTO 품종 VALUES (1, 'Cabernet Sauvignon');
INSERT INTO 품종 VALUES (2, 'Merlot');
INSERT INTO 품종 VALUES (3, 'Pinot Noir');
INSERT INTO 품종 VALUES (4, 'Syrah');
INSERT INTO 품종 VALUES (5, 'Sangiovese');
INSERT INTO 품종 VALUES (6, 'Nebbiolo');
INSERT INTO 품종 VALUES (7, 'Tempranillo');
INSERT INTO 품종 VALUES (8, 'Malbec');
INSERT INTO 품종 VALUES (9, 'Chardonnay');
INSERT INTO 품종 VALUES (10, 'Sauvignon Blanc');
INSERT INTO 품종 VALUES (11, 'Riesling');
INSERT INTO 품종 VALUES (12, 'Moscato');
INSERT INTO 품종 VALUES (13, 'Grenache');
INSERT INTO 품종 VALUES (14, 'Cabernet Franc');
INSERT INTO 품종 VALUES (15, 'Touriga Nacional');
INSERT INTO 향 VALUES (1, '체리', '과일향');
INSERT INTO 향 VALUES (2, '블랙베리', '과일향');
INSERT INTO 향 VALUES (3, '라즈베리', '과일향');
INSERT INTO 향 VALUES (4, '자두', '과일향');
INSERT INTO 향 VALUES (5, '시트러스', '과일향');
INSERT INTO 향 VALUES (6, '사과', '과일향');
INSERT INTO 향 VALUES (7, '복숭아', '과일향');
INSERT INTO 향 VALUES (8, '열대과일', '과일향');
INSERT INTO 향 VALUES (9, '장미', '꽃향');
INSERT INTO 향 VALUES (10, '제비꽃', '꽃향');
INSERT INTO 향 VALUES (11, '아카시아', '꽃향');
INSERT INTO 향 VALUES (12, '민트', '허브향');
INSERT INTO 향 VALUES (13, '유칼립투스', '허브향');
INSERT INTO 향 VALUES (14, '오크', '오크향');
INSERT INTO 향 VALUES (15, '바닐라', '오크향');
INSERT INTO 향 VALUES (16, '토스트', '오크향');
INSERT INTO 향 VALUES (17, '후추', '향신료향');
INSERT INTO 향 VALUES (18, '시나몬', '향신료향');
INSERT INTO 향 VALUES (19, '감초', '향신료향');
INSERT INTO 향 VALUES (20, '가죽', '기타');
INSERT INTO 향 VALUES (21, '흙', '기타');
INSERT INTO 향 VALUES (22, '미네랄', '기타');
INSERT INTO 와인 VALUES (1, 1, 1, 'Lafleur Reserve Cabernet', 2013, 120, 92, 'Red', 2, 2, 5, 3);
INSERT INTO 와인 VALUES (2, 1, 1, 'Lafleur Heritage Cabernet', 2018, 15, 87, 'Red', 2, 2, 3, 5);
INSERT INTO 와인 VALUES (3, 1, 1, 'Lafleur Selection Cabernet', 2012, 55, 93, 'Red', 3, 1, 3, 3);
INSERT INTO 와인 VALUES (4, 2, 9, 'Rousseau Heritage Chardonnay', 2014, 48, 85, 'White', 5, 3, 2, 1);
INSERT INTO 와인 VALUES (5, 2, 3, 'Rousseau Single Vineyard Pinot', 2013, 55, 84, 'Red', 4, 1, 4, 5);
INSERT INTO 와인 VALUES (6, 3, 3, 'Dupont Selection Pinot', 2019, 30, 88, 'Sparkling', 4, 1, 2, 1);
INSERT INTO 와인 VALUES (7, 3, 9, 'Dupont Grand Cru Chardonnay', 2021, 25, 92, 'Sparkling', 5, 2, 2, 1);
INSERT INTO 와인 VALUES (8, 3, 3, 'Dupont Selection Pinot', 2013, 15, 92, 'Sparkling', 5, 1, 2, 1);
INSERT INTO 와인 VALUES (9, 4, 13, 'Tain Grand Cru Grenache', 2020, 55, 96, 'Red', 3, 2, 5, 4);
INSERT INTO 와인 VALUES (10, 4, 13, 'Tain Grand Cru Grenache', 2016, 40, 95, 'Red', 4, 1, 3, 5);
INSERT INTO 와인 VALUES (11, 5, 2, 'Verde Heritage Merlot', 2022, 30, 84, 'Red', 3, 2, 3, 5);
INSERT INTO 와인 VALUES (12, 5, 5, 'Verde Estate Sangiovese', 2014, 80, 87, 'Red', 3, 2, 4, 3);
INSERT INTO 와인 VALUES (13, 5, 2, 'Verde Classic Merlot', 2018, 120, 92, 'Red', 3, 2, 4, 5);
INSERT INTO 와인 VALUES (14, 5, 5, 'Verde Classic Sangiovese', 2014, 22, 94, 'Red', 2, 1, 4, 5);
INSERT INTO 와인 VALUES (15, 6, 6, 'Rossi Single Vineyard Nebbiolo', 2017, 55, 93, 'Red', 3, 1, 5, 5);
INSERT INTO 와인 VALUES (16, 6, 6, 'Rossi Single Vineyard Nebbiolo', 2018, 35, 90, 'Red', 3, 1, 4, 5);
INSERT INTO 와인 VALUES (17, 6, 6, 'Rossi Old Vines Nebbiolo', 2019, 18, 85, 'Red', 3, 1, 3, 3);
INSERT INTO 와인 VALUES (18, 7, 7, 'Alta Selection Tempranillo', 2012, 15, 97, 'Rose', 3, 3, 2, 1);
INSERT INTO 와인 VALUES (19, 7, 13, 'Alta Cuvee Prestige Grenache', 2013, 15, 97, 'Red', 3, 2, 4, 4);
INSERT INTO 와인 VALUES (20, 7, 7, 'Alta Signature Tempranillo', 2016, 40, 97, 'Red', 4, 1, 5, 3);
INSERT INTO 와인 VALUES (21, 7, 13, 'Alta Single Vineyard Grenache', 2012, 95, 92, 'Red', 3, 1, 5, 4);
INSERT INTO 와인 VALUES (22, 8, 9, 'Cellars Old Vines Chardonnay', 2020, 48, 96, 'White', 5, 3, 2, 1);
INSERT INTO 와인 VALUES (23, 8, 1, 'Cellars Heritage Cabernet', 2015, 22, 92, 'Red', 3, 2, 5, 3);
INSERT INTO 와인 VALUES (24, 9, 9, 'Hill Estate Chardonnay', 2015, 80, 93, 'White', 4, 4, 3, 1);
INSERT INTO 와인 VALUES (25, 9, 9, 'Hill Grand Cru Chardonnay', 2015, 15, 87, 'White', 4, 2, 3, 1);
INSERT INTO 와인 VALUES (26, 9, 3, 'Hill Signature Pinot', 2022, 15, 97, 'Red', 4, 1, 4, 5);
INSERT INTO 와인 VALUES (27, 10, 4, 'Estate Signature Syrah', 2013, 95, 95, 'Red', 3, 2, 4, 5);
INSERT INTO 와인 VALUES (28, 10, 4, 'Estate Classic Syrah', 2012, 18, 93, 'Red', 3, 1, 5, 5);
INSERT INTO 와인 VALUES (29, 10, 1, 'Estate Single Vineyard Cabernet', 2014, 12, 84, 'Red', 4, 1, 5, 5);
INSERT INTO 와인 VALUES (30, 11, 1, 'Sol Old Vines Cabernet', 2012, 25, 87, 'Red', 3, 1, 5, 4);
INSERT INTO 와인 VALUES (31, 11, 2, 'Sol Reserve Merlot', 2017, 40, 94, 'Red', 4, 2, 5, 3);
INSERT INTO 와인 VALUES (32, 11, 1, 'Sol Classic Cabernet', 2021, 12, 96, 'Red', 2, 1, 3, 4);
INSERT INTO 와인 VALUES (33, 12, 8, 'Peak Single Vineyard Malbec', 2020, 48, 91, 'Red', 2, 1, 3, 3);
INSERT INTO 와인 VALUES (34, 12, 8, 'Peak Single Vineyard Malbec', 2012, 95, 98, 'Red', 2, 2, 4, 5);
INSERT INTO 와인 VALUES (35, 13, 10, 'Bay Estate Sauvignon', 2019, 48, 92, 'White', 4, 2, 3, 1);
INSERT INTO 와인 VALUES (36, 13, 10, 'Bay Cuvee Prestige Sauvignon', 2014, 35, 85, 'White', 4, 4, 3, 1);
INSERT INTO 와인 VALUES (37, 13, 10, 'Bay Heritage Sauvignon', 2013, 22, 94, 'White', 4, 1, 2, 1);
INSERT INTO 와인 VALUES (38, 13, 3, 'Bay Classic Pinot', 2019, 22, 95, 'Red', 2, 2, 4, 3);
INSERT INTO 와인 VALUES (39, 14, 11, 'Sonne Heritage Riesling', 2020, 35, 89, 'White', 4, 2, 3, 1);
INSERT INTO 와인 VALUES (40, 14, 11, 'Sonne Reserve Riesling', 2017, 48, 91, 'White', 4, 1, 3, 1);
INSERT INTO 와인 VALUES (41, 15, 4, 'Rio Grand Cru Syrah', 2013, 95, 87, 'Red', NULL, NULL, NULL, NULL);
INSERT INTO 와인 VALUES (42, 15, 15, 'Rio Classic Touriga', 2018, 120, 98, 'Red', 4, 2, 4, 3);
INSERT INTO 와인 VALUES (43, 15, 4, 'Rio Grand Cru Syrah', 2016, 12, 96, 'Red', 4, 1, 4, 3);
INSERT INTO 와인 VALUES (44, 15, 15, 'Rio Estate Touriga', 2013, 55, 97, 'Red', 2, 1, 4, 3);
INSERT INTO 와인 VALUES (45, 16, 9, 'Vineyards Estate Chardonnay', 2021, 18, 84, 'White', 5, 2, 2, 1);
INSERT INTO 와인 VALUES (46, 16, 9, 'Vineyards Reserve Chardonnay', 2014, 22, 98, 'White', 4, 3, 2, 1);
INSERT INTO 와인 VALUES (47, 16, 1, 'Vineyards Reserve Cabernet', 2016, 12, 84, 'Red', 2, 1, 5, 4);
INSERT INTO 와인 VALUES (48, 17, 7, 'Luna Heritage Tempranillo', 2022, 40, 92, 'Red', 3, 2, 5, 3);
INSERT INTO 와인 VALUES (49, 17, 7, 'Luna Classic Tempranillo', 2018, 30, 84, 'Red', 2, 1, 3, 5);
INSERT INTO 와인 VALUES (50, 17, 7, 'Luna Reserve Tempranillo', 2013, 65, 97, 'Red', 3, 2, 5, 3);
INSERT INTO 와인 VALUES (51, 18, 9, 'Clair Classic Chardonnay', 2014, 25, 91, 'White', 3, 3, 3, 1);
INSERT INTO 와인 VALUES (52, 18, 9, 'Clair Old Vines Chardonnay', 2012, 25, 87, 'White', 4, 2, 2, 1);
INSERT INTO 와인_보조품종 VALUES (1, 13);
INSERT INTO 와인_보조품종 VALUES (1, 14);
INSERT INTO 와인_보조품종 VALUES (2, 2);
INSERT INTO 와인_보조품종 VALUES (3, 14);
INSERT INTO 와인_보조품종 VALUES (4, 13);
INSERT INTO 와인_보조품종 VALUES (5, 2);
INSERT INTO 와인_보조품종 VALUES (5, 9);
INSERT INTO 와인_보조품종 VALUES (12, 2);
INSERT INTO 와인_보조품종 VALUES (12, 13);
INSERT INTO 와인_보조품종 VALUES (13, 5);
INSERT INTO 와인_보조품종 VALUES (17, 13);
INSERT INTO 와인_보조품종 VALUES (21, 7);
INSERT INTO 와인_보조품종 VALUES (22, 2);
INSERT INTO 와인_보조품종 VALUES (24, 3);
INSERT INTO 와인_보조품종 VALUES (24, 14);
INSERT INTO 와인_보조품종 VALUES (25, 13);
INSERT INTO 와인_보조품종 VALUES (26, 9);
INSERT INTO 와인_보조품종 VALUES (26, 14);
INSERT INTO 와인_보조품종 VALUES (29, 13);
INSERT INTO 와인_보조품종 VALUES (30, 14);
INSERT INTO 와인_보조품종 VALUES (31, 1);
INSERT INTO 와인_보조품종 VALUES (35, 3);
INSERT INTO 와인_보조품종 VALUES (35, 14);
INSERT INTO 와인_보조품종 VALUES (38, 14);
INSERT INTO 와인_보조품종 VALUES (39, 2);
INSERT INTO 와인_보조품종 VALUES (39, 13);
INSERT INTO 와인_보조품종 VALUES (40, 14);
INSERT INTO 와인_보조품종 VALUES (41, 2);
INSERT INTO 와인_보조품종 VALUES (43, 2);
INSERT INTO 와인_보조품종 VALUES (43, 13);
INSERT INTO 와인_보조품종 VALUES (45, 14);
INSERT INTO 와인_보조품종 VALUES (48, 2);
INSERT INTO 와인_보조품종 VALUES (48, 14);
INSERT INTO 와인_보조품종 VALUES (50, 2);
INSERT INTO 와인_보조품종 VALUES (52, 3);
INSERT INTO 와인_보조품종 VALUES (52, 14);
INSERT INTO 회원 VALUES ('user001', '1234', '정민준', DATE '2002-02-23', '여', DATE '2025-04-16');
INSERT INTO 회원 VALUES ('user002', '1234', '조서연', DATE '2001-01-06', '남', DATE '2025-08-22');
INSERT INTO 회원 VALUES ('user003', '1234', '조지호', DATE '1998-05-24', '남', DATE '2025-07-12');
INSERT INTO 회원 VALUES ('user004', '1234', '강하은', DATE '1994-02-27', '여', DATE '2025-01-11');
INSERT INTO 회원 VALUES ('user005', '1234', '신도윤', DATE '1991-07-04', '남', DATE '2025-12-01');
INSERT INTO 회원 VALUES ('user006', '1234', '정수아', DATE '1988-06-03', '여', DATE '2025-07-28');
INSERT INTO 회원 VALUES ('user007', '1234', '강예준', DATE '1974-07-25', '여', DATE '2025-01-09');
INSERT INTO 회원 VALUES ('user008', '1234', '김지우', DATE '1976-11-10', '남', DATE '2025-04-09');
INSERT INTO 회원 VALUES ('user009', '1234', '장시우', DATE '1997-06-07', '여', DATE '2025-07-01');
INSERT INTO 회원 VALUES ('user010', '1234', '권서윤', DATE '1995-09-18', '남', DATE '2025-12-03');
INSERT INTO 회원 VALUES ('user011', '1234', '권주원', DATE '1973-12-14', '여', DATE '2025-10-25');
INSERT INTO 회원 VALUES ('user012', '1234', '한하린', DATE '1978-05-16', '남', DATE '2025-09-05');
INSERT INTO 회원 VALUES ('user013', '1234', '윤건우', DATE '1980-07-11', '여', DATE '2025-05-09');
INSERT INTO 회원 VALUES ('user014', '1234', '조지아', DATE '1986-11-08', '여', DATE '2025-08-18');
INSERT INTO 회원 VALUES ('user015', '1234', '이현우', DATE '1995-03-21', '남', DATE '2025-02-07');
INSERT INTO 회원 VALUES ('user016', '1234', '권유나', DATE '2002-08-18', '남', DATE '2025-08-11');
INSERT INTO 회원 VALUES ('user017', '1234', '조준서', DATE '1998-03-18', '남', DATE '2025-04-03');
INSERT INTO 회원 VALUES ('user018', '1234', '강채원', DATE '1981-09-03', '여', DATE '2025-04-12');
INSERT INTO 회원 VALUES ('user019', '1234', '서은우', DATE '1986-10-07', '남', DATE '2025-12-28');
INSERT INTO 회원 VALUES ('user020', '1234', '조다은', DATE '1996-07-24', '남', DATE '2025-07-09');
INSERT INTO 회원 VALUES ('user021', '1234', '서선우', DATE '1991-01-16', '여', DATE '2025-10-12');
INSERT INTO 회원 VALUES ('user022', '1234', '한소율', DATE '1978-09-17', '남', DATE '2025-02-09');
INSERT INTO 회원 VALUES ('user023', '1234', '조연우', DATE '1985-07-21', '여', DATE '2025-07-10');
INSERT INTO 회원 VALUES ('user024', '1234', '박예린', DATE '1971-01-14', '여', DATE '2025-10-16');
INSERT INTO 회원 VALUES ('user025', '1234', '이정우', DATE '1970-07-27', '여', DATE '2025-08-08');
INSERT INTO 시음노트 VALUES (1, 'user004', 15, TIMESTAMP '2026-07-19 06:58:08', 1, 3, 4, 5, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (1, 8);
INSERT INTO 시음노트 VALUES (2, 'user019', 3, TIMESTAMP '2025-07-30 15:42:36', 1, 3, 3, 4, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (2, 17);
INSERT INTO 시음노트_향 VALUES (2, 19);
INSERT INTO 시음노트 VALUES (3, 'user007', 25, TIMESTAMP '2026-11-13 01:42:14', 2, 4, 2, 1, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (3, 8);
INSERT INTO 시음노트_향 VALUES (3, 21);
INSERT INTO 시음노트 VALUES (4, 'user016', 34, TIMESTAMP '2025-11-11 12:51:19', 2, 2, 3, 5, 5, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (4, 16);
INSERT INTO 시음노트 VALUES (5, 'user022', 42, TIMESTAMP '2026-10-06 04:27:12', 1, 5, 4, 3, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (5, 2);
INSERT INTO 시음노트_향 VALUES (5, 11);
INSERT INTO 시음노트 VALUES (6, 'user023', 27, TIMESTAMP '2026-06-29 05:12:06', 3, 3, 4, 4, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (6, 7);
INSERT INTO 시음노트 VALUES (7, 'user016', 13, TIMESTAMP '2026-07-10 13:41:25', 2, 3, 4, 5, 3, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (7, 20);
INSERT INTO 시음노트 VALUES (8, 'user016', 40, TIMESTAMP '2025-07-01 00:19:59', 1, 4, 4, 2, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (8, 13);
INSERT INTO 시음노트 VALUES (9, 'user002', 14, TIMESTAMP '2025-09-06 22:39:01', 1, 1, 5, 4, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (9, 3);
INSERT INTO 시음노트_향 VALUES (9, 4);
INSERT INTO 시음노트_향 VALUES (9, 11);
INSERT INTO 시음노트 VALUES (10, 'user006', 22, TIMESTAMP '2026-06-21 21:37:03', 3, 5, 3, 1, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (10, 6);
INSERT INTO 시음노트_향 VALUES (10, 15);
INSERT INTO 시음노트 VALUES (11, 'user004', 1, TIMESTAMP '2026-09-14 21:53:04', 2, 1, 4, 3, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (11, 13);
INSERT INTO 시음노트 VALUES (12, 'user012', 50, TIMESTAMP '2025-09-13 02:53:59', 3, 3, 4, 2, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (12, 7);
INSERT INTO 시음노트_향 VALUES (12, 11);
INSERT INTO 시음노트 VALUES (13, 'user012', 48, TIMESTAMP '2026-07-13 20:49:01', 1, 4, 5, 3, 5, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (13, 2);
INSERT INTO 시음노트_향 VALUES (13, 15);
INSERT INTO 시음노트 VALUES (14, 'user003', 52, TIMESTAMP '2025-11-28 09:14:23', 2, 3, 2, 1, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (14, 2);
INSERT INTO 시음노트_향 VALUES (14, 20);
INSERT INTO 시음노트 VALUES (15, 'user009', 48, TIMESTAMP '2026-04-13 20:12:51', 2, 3, 5, 2, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (15, 8);
INSERT INTO 시음노트 VALUES (16, 'user004', 31, TIMESTAMP '2025-08-10 14:24:23', 3, 5, 5, 4, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (16, 1);
INSERT INTO 시음노트 VALUES (17, 'user024', 20, TIMESTAMP '2026-07-22 23:58:48', 1, 4, 5, 3, 4, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (17, 17);
INSERT INTO 시음노트 VALUES (18, 'user007', 26, TIMESTAMP '2026-02-12 06:13:00', 1, 4, 5, 4, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (18, 6);
INSERT INTO 시음노트_향 VALUES (18, 14);
INSERT INTO 시음노트 VALUES (19, 'user004', 5, TIMESTAMP '2026-11-08 20:18:05', 1, 4, 4, 4, 4, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (19, 8);
INSERT INTO 시음노트 VALUES (20, 'user005', 27, TIMESTAMP '2026-03-29 13:58:39', 2, 4, 3, 5, 3, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (20, 7);
INSERT INTO 시음노트_향 VALUES (20, 9);
INSERT INTO 시음노트 VALUES (21, 'user015', 16, TIMESTAMP '2026-09-26 19:49:52', 1, 3, 4, 5, 3, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (21, 3);
INSERT INTO 시음노트_향 VALUES (21, 13);
INSERT INTO 시음노트 VALUES (22, 'user009', 16, TIMESTAMP '2026-02-08 13:46:15', 1, 3, 5, 4, 3, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (22, 2);
INSERT INTO 시음노트_향 VALUES (22, 12);
INSERT INTO 시음노트 VALUES (23, 'user010', 15, TIMESTAMP '2025-12-16 00:43:17', 1, 2, 5, 5, 5, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (23, 9);
INSERT INTO 시음노트_향 VALUES (23, 20);
INSERT INTO 시음노트 VALUES (24, 'user025', 50, TIMESTAMP '2025-11-28 21:19:53', 1, 2, 5, 3, 2, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (24, 9);
INSERT INTO 시음노트 VALUES (25, 'user002', 39, TIMESTAMP '2025-09-07 11:55:57', 1, 4, 3, 2, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (25, 7);
INSERT INTO 시음노트 VALUES (26, 'user002', 51, TIMESTAMP '2025-12-28 07:08:54', 4, 4, 2, 2, 3, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (26, 21);
INSERT INTO 시음노트 VALUES (27, 'user018', 6, TIMESTAMP '2026-05-22 06:36:36', 2, 4, 2, 2, 5, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (27, 10);
INSERT INTO 시음노트 VALUES (28, 'user024', 37, TIMESTAMP '2026-11-13 04:50:55', 2, 4, 3, 1, 5, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (28, 1);
INSERT INTO 시음노트_향 VALUES (28, 7);
INSERT INTO 시음노트_향 VALUES (28, 13);
INSERT INTO 시음노트 VALUES (29, 'user014', 11, TIMESTAMP '2025-12-12 00:50:09', 1, 4, 2, 5, 4, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (29, 1);
INSERT INTO 시음노트 VALUES (30, 'user002', 36, TIMESTAMP '2025-08-31 08:04:57', 5, 4, 2, 1, 5, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (30, 6);
INSERT INTO 시음노트_향 VALUES (30, 17);
INSERT INTO 시음노트 VALUES (31, 'user006', 5, TIMESTAMP '2026-08-20 10:32:52', 2, 3, 5, 5, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (31, 2);
INSERT INTO 시음노트_향 VALUES (31, 11);
INSERT INTO 시음노트 VALUES (32, 'user020', 41, TIMESTAMP '2026-04-24 00:51:40', 2, 4, 3, 3, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (32, 6);
INSERT INTO 시음노트_향 VALUES (32, 19);
INSERT INTO 시음노트 VALUES (33, 'user007', 3, TIMESTAMP '2025-10-10 10:26:52', 1, 4, 4, 3, 3, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (33, 18);
INSERT INTO 시음노트 VALUES (34, 'user025', 44, TIMESTAMP '2026-03-20 15:03:42', 1, 1, 3, 4, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (34, 10);
INSERT INTO 시음노트_향 VALUES (34, 14);
INSERT INTO 시음노트_향 VALUES (34, 19);
INSERT INTO 시음노트 VALUES (35, 'user008', 28, TIMESTAMP '2025-06-02 20:47:28', 1, 4, 5, 5, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (35, 8);
INSERT INTO 시음노트_향 VALUES (35, 15);
INSERT INTO 시음노트 VALUES (36, 'user025', 40, TIMESTAMP '2025-08-08 08:07:28', 1, 5, 4, 2, 3, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (36, 3);
INSERT INTO 시음노트_향 VALUES (36, 15);
INSERT INTO 시음노트 VALUES (37, 'user017', 33, TIMESTAMP '2025-11-14 21:39:05', 1, 1, 3, 2, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (37, 2);
INSERT INTO 시음노트 VALUES (38, 'user025', 33, TIMESTAMP '2026-06-25 11:15:12', 1, 3, 2, 2, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (38, 5);
INSERT INTO 시음노트 VALUES (39, 'user016', 19, TIMESTAMP '2025-10-13 04:21:17', 2, 3, 3, 4, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (39, 5);
INSERT INTO 시음노트_향 VALUES (39, 9);
INSERT INTO 시음노트_향 VALUES (39, 15);
INSERT INTO 시음노트 VALUES (40, 'user009', 33, TIMESTAMP '2025-06-20 14:17:04', 1, 3, 3, 3, 4, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (40, 6);
INSERT INTO 시음노트_향 VALUES (40, 21);
INSERT INTO 시음노트 VALUES (41, 'user009', 44, TIMESTAMP '2026-03-10 08:14:55', 2, 2, 4, 3, 3, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (41, 17);
INSERT INTO 시음노트_향 VALUES (41, 18);
INSERT INTO 시음노트 VALUES (42, 'user019', 45, TIMESTAMP '2026-11-09 22:40:53', 2, 4, 3, 1, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (42, 12);
INSERT INTO 시음노트 VALUES (43, 'user011', 49, TIMESTAMP '2026-10-23 15:29:15', 2, 1, 3, 5, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (43, 9);
INSERT INTO 시음노트_향 VALUES (43, 10);
INSERT INTO 시음노트_향 VALUES (43, 21);
INSERT INTO 시음노트 VALUES (44, 'user019', 43, TIMESTAMP '2026-04-24 17:45:09', 1, 4, 3, 3, 3, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (44, 12);
INSERT INTO 시음노트_향 VALUES (44, 17);
INSERT INTO 시음노트 VALUES (45, 'user002', 9, TIMESTAMP '2026-03-29 17:00:10', 2, 4, 4, 3, 2, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (45, 17);
INSERT INTO 시음노트 VALUES (46, 'user012', 35, TIMESTAMP '2026-04-28 22:19:57', 3, 4, 3, 1, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (46, 5);
INSERT INTO 시음노트 VALUES (47, 'user001', 52, TIMESTAMP '2025-08-16 23:25:21', 2, 4, 3, 1, 2, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (47, 1);
INSERT INTO 시음노트_향 VALUES (47, 9);
INSERT INTO 시음노트 VALUES (48, 'user002', 42, TIMESTAMP '2025-06-01 05:06:06', 3, 4, 5, 3, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (48, 1);
INSERT INTO 시음노트_향 VALUES (48, 6);
INSERT INTO 시음노트_향 VALUES (48, 13);
INSERT INTO 시음노트 VALUES (49, 'user008', 11, TIMESTAMP '2025-09-15 03:26:57', 1, 2, 2, 5, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (49, 14);
INSERT INTO 시음노트_향 VALUES (49, 17);
INSERT INTO 시음노트_향 VALUES (49, 21);
INSERT INTO 시음노트 VALUES (50, 'user020', 12, TIMESTAMP '2026-06-21 07:56:23', 1, 3, 4, 2, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (50, 1);
INSERT INTO 시음노트_향 VALUES (50, 13);
INSERT INTO 시음노트_향 VALUES (50, 18);
INSERT INTO 시음노트 VALUES (51, 'user014', 48, TIMESTAMP '2025-07-27 00:14:11', 1, 4, 5, 3, 3, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (51, 2);
INSERT INTO 시음노트_향 VALUES (51, 4);
INSERT INTO 시음노트_향 VALUES (51, 11);
INSERT INTO 시음노트 VALUES (52, 'user024', 45, TIMESTAMP '2026-10-01 23:46:10', 1, 5, 2, 2, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (52, 7);
INSERT INTO 시음노트_향 VALUES (52, 21);
INSERT INTO 시음노트 VALUES (53, 'user003', 33, TIMESTAMP '2025-09-16 21:02:56', 1, 1, 3, 3, 5, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (53, 7);
INSERT INTO 시음노트_향 VALUES (53, 11);
INSERT INTO 시음노트_향 VALUES (53, 13);
INSERT INTO 시음노트 VALUES (54, 'user011', 39, TIMESTAMP '2026-06-07 03:11:21', 3, 4, 4, 2, 5, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (54, 8);
INSERT INTO 시음노트_향 VALUES (54, 19);
INSERT INTO 시음노트 VALUES (55, 'user010', 51, TIMESTAMP '2025-06-15 07:29:30', 4, 3, 2, 1, 3, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (55, 5);
INSERT INTO 시음노트_향 VALUES (55, 6);
INSERT INTO 시음노트_향 VALUES (55, 12);
INSERT INTO 시음노트 VALUES (56, 'user023', 2, TIMESTAMP '2026-06-27 23:16:27', 1, 1, 3, 4, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (56, 7);
INSERT INTO 시음노트_향 VALUES (56, 12);
INSERT INTO 시음노트_향 VALUES (56, 18);
INSERT INTO 시음노트 VALUES (57, 'user022', 5, TIMESTAMP '2025-06-19 00:19:56', 1, 5, 4, 5, 3, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (57, 10);
INSERT INTO 시음노트_향 VALUES (57, 16);
INSERT INTO 시음노트_향 VALUES (57, 21);
INSERT INTO 시음노트 VALUES (58, 'user004', 9, TIMESTAMP '2025-10-17 22:29:09', 2, 2, 5, 4, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (58, 2);
INSERT INTO 시음노트_향 VALUES (58, 10);
INSERT INTO 시음노트 VALUES (59, 'user023', 49, TIMESTAMP '2025-06-17 11:34:12', 1, 2, 4, 5, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (59, 14);
INSERT INTO 시음노트 VALUES (60, 'user017', 50, TIMESTAMP '2025-09-24 05:13:12', 2, 2, 5, 2, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (60, 6);
INSERT INTO 시음노트_향 VALUES (60, 10);
INSERT INTO 시음노트_향 VALUES (60, 14);
INSERT INTO 시음노트 VALUES (61, 'user001', 34, TIMESTAMP '2025-07-21 21:45:26', 2, 2, 3, 4, 4, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (61, 12);
INSERT INTO 시음노트_향 VALUES (61, 19);
INSERT INTO 시음노트 VALUES (62, 'user017', 17, TIMESTAMP '2025-07-29 11:29:59', 1, 3, 3, 3, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (62, 4);
INSERT INTO 시음노트_향 VALUES (62, 18);
INSERT INTO 시음노트 VALUES (63, 'user021', 21, TIMESTAMP '2026-07-02 10:57:54', 1, 3, 5, 5, 5, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (63, 1);
INSERT INTO 시음노트_향 VALUES (63, 7);
INSERT INTO 시음노트_향 VALUES (63, 12);
INSERT INTO 시음노트 VALUES (64, 'user010', 17, TIMESTAMP '2025-08-07 12:00:37', 1, 4, 4, 3, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (64, 2);
INSERT INTO 시음노트_향 VALUES (64, 20);
INSERT INTO 시음노트_향 VALUES (64, 21);
INSERT INTO 시음노트 VALUES (65, 'user012', 38, TIMESTAMP '2026-01-20 10:34:23', 2, 2, 5, 3, 3, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (65, 5);
INSERT INTO 시음노트_향 VALUES (65, 8);
INSERT INTO 시음노트_향 VALUES (65, 11);
INSERT INTO 시음노트 VALUES (66, 'user015', 42, TIMESTAMP '2026-08-14 17:03:32', 2, 4, 4, 3, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (66, 5);
INSERT INTO 시음노트 VALUES (67, 'user008', 47, TIMESTAMP '2025-09-09 16:38:34', 1, 2, 5, 4, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (67, 22);
INSERT INTO 시음노트 VALUES (68, 'user004', 13, TIMESTAMP '2026-01-18 09:05:48', 2, 4, 4, 5, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (68, 21);
INSERT INTO 시음노트 VALUES (69, 'user004', 18, TIMESTAMP '2026-08-29 12:03:18', 4, 3, 3, 1, 2, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (69, 8);
INSERT INTO 시음노트_향 VALUES (69, 17);
INSERT INTO 시음노트_향 VALUES (69, 21);
INSERT INTO 시음노트 VALUES (70, 'user010', 30, TIMESTAMP '2025-10-07 21:29:06', 1, 2, 5, 5, 2, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (70, 14);
INSERT INTO 시음노트_향 VALUES (70, 19);
INSERT INTO 시음노트_향 VALUES (70, 21);
INSERT INTO 시음노트 VALUES (71, 'user008', 43, TIMESTAMP '2025-10-17 05:13:46', 1, 4, 3, 4, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (71, 8);
INSERT INTO 시음노트_향 VALUES (71, 13);
INSERT INTO 시음노트 VALUES (72, 'user023', 46, TIMESTAMP '2026-04-27 16:11:24', 3, 4, 3, 2, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (72, 6);
INSERT INTO 시음노트_향 VALUES (72, 21);
INSERT INTO 시음노트_향 VALUES (72, 22);
INSERT INTO 시음노트 VALUES (73, 'user011', 50, TIMESTAMP '2026-03-17 01:37:09', 3, 2, 5, 2, 2, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (73, 7);
INSERT INTO 시음노트_향 VALUES (73, 12);
INSERT INTO 시음노트_향 VALUES (73, 17);
INSERT INTO 시음노트 VALUES (74, 'user004', 37, TIMESTAMP '2026-08-16 00:29:04', 1, 5, 3, 1, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (74, 14);
INSERT INTO 시음노트_향 VALUES (74, 15);
INSERT INTO 시음노트 VALUES (75, 'user007', 44, TIMESTAMP '2025-10-13 07:22:48', 2, 2, 3, 3, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (75, 1);
INSERT INTO 시음노트_향 VALUES (75, 2);
INSERT INTO 시음노트 VALUES (76, 'user003', 27, TIMESTAMP '2026-06-30 11:05:48', 2, 4, 4, 4, 3, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (76, 13);
INSERT INTO 시음노트 VALUES (77, 'user015', 14, TIMESTAMP '2026-03-27 00:18:15', 1, 2, 3, 5, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (77, 12);
INSERT INTO 시음노트 VALUES (78, 'user022', 41, TIMESTAMP '2026-02-05 17:19:11', 4, 4, 3, 3, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (78, 13);
INSERT INTO 시음노트_향 VALUES (78, 22);
INSERT INTO 시음노트 VALUES (79, 'user009', 28, TIMESTAMP '2026-05-15 03:24:50', 2, 3, 4, 5, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (79, 14);
INSERT INTO 시음노트_향 VALUES (79, 16);
INSERT INTO 시음노트 VALUES (80, 'user020', 41, TIMESTAMP '2025-07-01 08:34:43', 3, 2, 3, 3, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (80, 5);
INSERT INTO 시음노트_향 VALUES (80, 17);
INSERT INTO 시음노트 VALUES (81, 'user012', 41, TIMESTAMP '2025-10-12 00:20:20', 2, 2, 3, 2, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (81, 5);
INSERT INTO 시음노트_향 VALUES (81, 6);
INSERT INTO 시음노트_향 VALUES (81, 8);
INSERT INTO 시음노트 VALUES (82, 'user025', 29, TIMESTAMP '2025-08-29 07:54:36', 1, 4, 5, 5, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (82, 22);
INSERT INTO 시음노트 VALUES (83, 'user018', 51, TIMESTAMP '2026-06-30 16:43:53', 3, 3, 4, 1, 4, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (83, 4);
INSERT INTO 시음노트_향 VALUES (83, 9);
INSERT INTO 시음노트_향 VALUES (83, 18);
INSERT INTO 시음노트 VALUES (84, 'user014', 15, TIMESTAMP '2026-09-25 16:57:21', 2, 3, 5, 4, 4, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (84, 16);
INSERT INTO 시음노트 VALUES (85, 'user006', 35, TIMESTAMP '2026-02-20 17:26:23', 2, 3, 3, 2, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (85, 12);
INSERT INTO 시음노트_향 VALUES (85, 14);
INSERT INTO 시음노트 VALUES (86, 'user014', 44, TIMESTAMP '2025-06-25 09:40:18', 1, 1, 4, 2, 2, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (86, 17);
INSERT INTO 시음노트 VALUES (87, 'user016', 32, TIMESTAMP '2025-11-28 03:19:42', 1, 2, 3, 5, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (87, 16);
INSERT INTO 시음노트_향 VALUES (87, 17);
INSERT INTO 시음노트 VALUES (88, 'user018', 50, TIMESTAMP '2026-03-22 17:49:28', 2, 3, 5, 3, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (88, 12);
INSERT INTO 시음노트_향 VALUES (88, 16);
INSERT INTO 시음노트 VALUES (89, 'user013', 22, TIMESTAMP '2025-11-24 00:53:00', 3, 5, 2, 2, 5, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (89, 5);
INSERT INTO 시음노트_향 VALUES (89, 10);
INSERT INTO 시음노트_향 VALUES (89, 19);
INSERT INTO 시음노트 VALUES (90, 'user021', 6, TIMESTAMP '2025-07-28 17:20:04', 2, 3, 3, 1, 4, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (90, 16);
INSERT INTO 시음노트 VALUES (91, 'user020', 50, TIMESTAMP '2026-05-21 20:17:01', 3, 2, 5, 2, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (91, 4);
INSERT INTO 시음노트_향 VALUES (91, 6);
INSERT INTO 시음노트_향 VALUES (91, 22);
INSERT INTO 시음노트 VALUES (92, 'user006', 3, TIMESTAMP '2025-08-13 18:52:06', 1, 4, 2, 3, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (92, 6);
INSERT INTO 시음노트_향 VALUES (92, 9);
INSERT INTO 시음노트_향 VALUES (92, 10);
INSERT INTO 시음노트 VALUES (93, 'user014', 3, TIMESTAMP '2026-03-05 18:51:45', 1, 3, 4, 2, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (93, 13);
INSERT INTO 시음노트_향 VALUES (93, 19);
INSERT INTO 시음노트 VALUES (94, 'user015', 5, TIMESTAMP '2026-03-19 23:08:45', 2, 3, 4, 5, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (94, 5);
INSERT INTO 시음노트_향 VALUES (94, 7);
INSERT INTO 시음노트_향 VALUES (94, 16);
INSERT INTO 시음노트 VALUES (95, 'user021', 1, TIMESTAMP '2026-08-31 16:54:23', 1, 3, 4, 2, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (95, 5);
INSERT INTO 시음노트 VALUES (96, 'user016', 2, TIMESTAMP '2025-12-12 15:28:30', 2, 2, 4, 5, 5, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (96, 3);
INSERT INTO 시음노트_향 VALUES (96, 10);
INSERT INTO 시음노트_향 VALUES (96, 21);
INSERT INTO 시음노트 VALUES (97, 'user018', 46, TIMESTAMP '2025-06-07 01:34:03', 4, 5, 2, 1, 5, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (97, 3);
INSERT INTO 시음노트_향 VALUES (97, 20);
INSERT INTO 시음노트_향 VALUES (97, 22);
INSERT INTO 시음노트 VALUES (98, 'user013', 20, TIMESTAMP '2026-10-18 17:46:01', 1, 4, 5, 2, 4, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (98, 6);
INSERT INTO 시음노트_향 VALUES (98, 22);
INSERT INTO 시음노트 VALUES (99, 'user005', 52, TIMESTAMP '2026-07-19 22:41:44', 2, 3, 2, 2, 4, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (99, 11);
INSERT INTO 시음노트_향 VALUES (99, 19);
INSERT INTO 시음노트 VALUES (100, 'user010', 18, TIMESTAMP '2025-11-12 04:10:33', 3, 2, 1, 1, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (100, 13);
INSERT INTO 시음노트 VALUES (101, 'user013', 44, TIMESTAMP '2025-11-19 01:14:32', 1, 3, 5, 3, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (101, 6);
INSERT INTO 시음노트_향 VALUES (101, 19);
INSERT INTO 시음노트 VALUES (102, 'user025', 51, TIMESTAMP '2026-08-27 19:53:55', 3, 2, 3, 1, 3, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (102, 12);
INSERT INTO 시음노트_향 VALUES (102, 16);
INSERT INTO 시음노트_향 VALUES (102, 18);
INSERT INTO 시음노트 VALUES (103, 'user003', 35, TIMESTAMP '2025-07-01 14:56:05', 3, 5, 3, 1, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (103, 7);
INSERT INTO 시음노트_향 VALUES (103, 9);
INSERT INTO 시음노트 VALUES (104, 'user019', 49, TIMESTAMP '2025-12-06 21:58:55', 2, 1, 4, 4, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (104, 13);
INSERT INTO 시음노트 VALUES (105, 'user019', 34, TIMESTAMP '2025-09-11 07:27:56', 2, 2, 5, 5, 3, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (105, 10);
INSERT INTO 시음노트_향 VALUES (105, 12);
INSERT INTO 시음노트_향 VALUES (105, 19);
INSERT INTO 시음노트 VALUES (106, 'user019', 23, TIMESTAMP '2026-02-18 10:03:13', 2, 4, 5, 2, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (106, 15);
INSERT INTO 시음노트_향 VALUES (106, 21);
INSERT INTO 시음노트 VALUES (107, 'user003', 10, TIMESTAMP '2025-06-11 22:38:20', 1, 4, 3, 5, 4, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (107, 19);
INSERT INTO 시음노트 VALUES (108, 'user016', 38, TIMESTAMP '2026-01-24 17:31:51', 2, 2, 4, 4, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (108, 2);
INSERT INTO 시음노트_향 VALUES (108, 5);
INSERT INTO 시음노트_향 VALUES (108, 9);
INSERT INTO 시음노트 VALUES (109, 'user011', 13, TIMESTAMP '2026-03-24 12:37:51', 3, 3, 3, 4, 2, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (109, 3);
INSERT INTO 시음노트_향 VALUES (109, 20);
INSERT INTO 시음노트 VALUES (110, 'user021', 26, TIMESTAMP '2026-05-07 19:36:06', 1, 3, 4, 5, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (110, 6);
INSERT INTO 시음노트_향 VALUES (110, 15);
INSERT INTO 시음노트 VALUES (111, 'user006', 24, TIMESTAMP '2026-10-14 16:49:31', 4, 4, 3, 1, 5, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (111, 1);
INSERT INTO 시음노트_향 VALUES (111, 2);
INSERT INTO 시음노트_향 VALUES (111, 9);
INSERT INTO 시음노트 VALUES (112, 'user017', 46, TIMESTAMP '2025-06-04 01:46:02', 2, 5, 1, 1, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (112, 10);
INSERT INTO 시음노트_향 VALUES (112, 15);
INSERT INTO 시음노트_향 VALUES (112, 19);
INSERT INTO 시음노트 VALUES (113, 'user025', 42, TIMESTAMP '2025-08-06 01:03:54', 3, 3, 4, 3, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (113, 6);
INSERT INTO 시음노트_향 VALUES (113, 15);
INSERT INTO 시음노트 VALUES (114, 'user008', 52, TIMESTAMP '2025-08-23 12:00:59', 1, 4, 3, 1, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (114, 20);
INSERT INTO 시음노트 VALUES (115, 'user012', 48, TIMESTAMP '2026-05-01 07:02:10', 3, 3, 4, 4, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (115, 8);
INSERT INTO 시음노트_향 VALUES (115, 11);
INSERT INTO 시음노트 VALUES (116, 'user016', 8, TIMESTAMP '2025-09-04 21:18:00', 1, 5, 2, 1, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (116, 5);
INSERT INTO 시음노트_향 VALUES (116, 9);
INSERT INTO 시음노트_향 VALUES (116, 15);
INSERT INTO 시음노트 VALUES (117, 'user014', 27, TIMESTAMP '2025-11-05 18:21:49', 2, 3, 3, 5, 4, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (117, 4);
INSERT INTO 시음노트_향 VALUES (117, 16);
INSERT INTO 시음노트 VALUES (118, 'user011', 30, TIMESTAMP '2026-07-25 00:08:07', 1, 4, 5, 3, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (118, 4);
INSERT INTO 시음노트_향 VALUES (118, 10);
INSERT INTO 시음노트_향 VALUES (118, 16);
INSERT INTO 시음노트 VALUES (119, 'user009', 49, TIMESTAMP '2026-10-06 03:25:06', 1, 2, 4, 5, 5, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (119, 10);
INSERT INTO 시음노트_향 VALUES (119, 14);
INSERT INTO 시음노트 VALUES (120, 'user006', 4, TIMESTAMP '2025-11-29 08:41:14', 3, 5, 1, 2, 5, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (120, 1);
INSERT INTO 시음노트_향 VALUES (120, 17);
INSERT INTO 시음노트 VALUES (121, 'user010', 12, TIMESTAMP '2026-03-31 22:52:01', 3, 3, 3, 4, 3, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (121, 17);
INSERT INTO 시음노트 VALUES (122, 'user025', 15, TIMESTAMP '2026-06-24 19:29:04', 1, 3, 4, 4, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (122, 7);
INSERT INTO 시음노트 VALUES (123, 'user005', 40, TIMESTAMP '2026-06-25 19:18:30', 1, 4, 3, 1, 2, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (123, 2);
INSERT INTO 시음노트_향 VALUES (123, 12);
INSERT INTO 시음노트_향 VALUES (123, 17);
INSERT INTO 시음노트 VALUES (124, 'user011', 19, TIMESTAMP '2026-02-09 13:24:42', 1, 4, 3, 5, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (124, 6);
INSERT INTO 시음노트 VALUES (125, 'user019', 24, TIMESTAMP '2026-10-09 21:17:39', 4, 3, 3, 1, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (125, 4);
INSERT INTO 시음노트 VALUES (126, 'user012', 46, TIMESTAMP '2025-07-28 06:58:02', 3, 4, 3, 1, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (126, 1);
INSERT INTO 시음노트_향 VALUES (126, 17);
INSERT INTO 시음노트 VALUES (127, 'user017', 52, TIMESTAMP '2025-09-06 00:48:15', 1, 4, 2, 1, 3, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (127, 9);
INSERT INTO 시음노트_향 VALUES (127, 18);
INSERT INTO 시음노트 VALUES (128, 'user001', 2, TIMESTAMP '2026-05-05 19:08:14', 2, 1, 3, 4, 5, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (128, 4);
INSERT INTO 시음노트_향 VALUES (128, 8);
INSERT INTO 시음노트_향 VALUES (128, 15);
INSERT INTO 시음노트 VALUES (129, 'user012', 7, TIMESTAMP '2026-04-08 16:47:52', 1, 5, 2, 1, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (129, 4);
INSERT INTO 시음노트 VALUES (130, 'user004', 26, TIMESTAMP '2026-02-01 19:30:52', 1, 4, 4, 5, 4, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (130, 1);
INSERT INTO 시음노트 VALUES (131, 'user021', 25, TIMESTAMP '2025-11-28 02:35:16', 1, 5, 4, 1, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (131, 14);
INSERT INTO 시음노트_향 VALUES (131, 19);
INSERT INTO 시음노트 VALUES (132, 'user011', 26, TIMESTAMP '2026-01-11 13:50:03', 1, 3, 4, 5, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (132, 4);
INSERT INTO 시음노트_향 VALUES (132, 17);
INSERT INTO 시음노트 VALUES (133, 'user006', 5, TIMESTAMP '2026-01-10 19:51:16', 2, 4, 4, 4, 3, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (133, 2);
INSERT INTO 시음노트_향 VALUES (133, 21);
INSERT INTO 시음노트 VALUES (134, 'user002', 3, TIMESTAMP '2026-03-04 19:15:15', 1, 3, 2, 2, 3, '여운이 길고 복합적임');
INSERT INTO 시음노트_향 VALUES (134, 2);
INSERT INTO 시음노트 VALUES (135, 'user010', 8, TIMESTAMP '2026-10-24 05:33:27', 1, 5, 2, 1, 2, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (135, 3);
INSERT INTO 시음노트_향 VALUES (135, 15);
INSERT INTO 시음노트 VALUES (136, 'user019', 35, TIMESTAMP '2026-10-01 02:13:47', 3, 4, 2, 1, 5, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (136, 8);
INSERT INTO 시음노트_향 VALUES (136, 9);
INSERT INTO 시음노트 VALUES (137, 'user024', 6, TIMESTAMP '2026-06-13 21:52:27', 2, 4, 2, 2, 3, '기대보다 평범했음');
INSERT INTO 시음노트_향 VALUES (137, 10);
INSERT INTO 시음노트_향 VALUES (137, 16);
INSERT INTO 시음노트_향 VALUES (137, 20);
INSERT INTO 시음노트 VALUES (138, 'user016', 20, TIMESTAMP '2026-03-18 10:15:01', 1, 3, 5, 3, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (138, 1);
INSERT INTO 시음노트_향 VALUES (138, 12);
INSERT INTO 시음노트 VALUES (139, 'user006', 16, TIMESTAMP '2026-11-08 08:32:03', 1, 3, 5, 5, 3, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (139, 1);
INSERT INTO 시음노트 VALUES (140, 'user006', 36, TIMESTAMP '2026-08-18 20:43:32', 4, 3, 4, 1, 4, '가볍게 마시기 좋음');
INSERT INTO 시음노트_향 VALUES (140, 4);
INSERT INTO 시음노트_향 VALUES (140, 8);
INSERT INTO 시음노트_향 VALUES (140, 17);
INSERT INTO 시음노트 VALUES (141, 'user022', 48, TIMESTAMP '2025-09-16 17:25:29', 3, 3, 5, 3, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (141, 4);
INSERT INTO 시음노트_향 VALUES (141, 17);
INSERT INTO 시음노트 VALUES (142, 'user024', 48, TIMESTAMP '2025-06-03 07:12:22', 2, 4, 5, 4, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (142, 4);
INSERT INTO 시음노트_향 VALUES (142, 13);
INSERT INTO 시음노트_향 VALUES (142, 16);
INSERT INTO 시음노트 VALUES (143, 'user019', 10, TIMESTAMP '2026-06-04 11:40:15', 1, 5, 2, 5, 5, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (143, 10);
INSERT INTO 시음노트_향 VALUES (143, 12);
INSERT INTO 시음노트_향 VALUES (143, 13);
INSERT INTO 시음노트 VALUES (144, 'user017', 36, TIMESTAMP '2025-11-07 14:41:25', 4, 5, 2, 2, 4, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (144, 5);
INSERT INTO 시음노트_향 VALUES (144, 14);
INSERT INTO 시음노트 VALUES (145, 'user019', 25, TIMESTAMP '2026-04-20 12:01:58', 1, 4, 3, 1, 5, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (145, 7);
INSERT INTO 시음노트_향 VALUES (145, 14);
INSERT INTO 시음노트 VALUES (146, 'user001', 2, TIMESTAMP '2026-07-17 11:48:46', 2, 1, 4, 5, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (146, 14);
INSERT INTO 시음노트_향 VALUES (146, 17);
INSERT INTO 시음노트_향 VALUES (146, 22);
INSERT INTO 시음노트 VALUES (147, 'user014', 25, TIMESTAMP '2025-06-06 12:31:34', 2, 5, 2, 1, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (147, 4);
INSERT INTO 시음노트_향 VALUES (147, 8);
INSERT INTO 시음노트_향 VALUES (147, 14);
INSERT INTO 시음노트 VALUES (148, 'user012', 33, TIMESTAMP '2026-01-21 04:00:21', 1, 3, 3, 4, 4, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (148, 3);
INSERT INTO 시음노트_향 VALUES (148, 11);
INSERT INTO 시음노트_향 VALUES (148, 17);
INSERT INTO 시음노트 VALUES (149, 'user006', 24, TIMESTAMP '2025-07-29 19:00:49', 4, 4, 2, 1, 4, '바디감이 묵직해서 고기와 잘 어울림');
INSERT INTO 시음노트_향 VALUES (149, 11);
INSERT INTO 시음노트_향 VALUES (149, 14);
INSERT INTO 시음노트_향 VALUES (149, 17);
INSERT INTO 시음노트 VALUES (150, 'user021', 11, TIMESTAMP '2026-05-02 05:05:37', 2, 3, 3, 5, 3, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (150, 12);
INSERT INTO 시음노트 VALUES (151, 'user019', 41, TIMESTAMP '2026-06-03 10:49:49', 4, 2, 2, 2, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (151, 4);
INSERT INTO 시음노트_향 VALUES (151, 13);
INSERT INTO 시음노트 VALUES (152, 'user019', 1, TIMESTAMP '2026-03-29 15:47:45', 2, 1, 5, 4, 5, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (152, 5);
INSERT INTO 시음노트_향 VALUES (152, 7);
INSERT INTO 시음노트_향 VALUES (152, 19);
INSERT INTO 시음노트 VALUES (153, 'user014', 39, TIMESTAMP '2025-07-11 12:01:43', 2, 3, 3, 1, 2, '향신료 향이 인상적');
INSERT INTO 시음노트_향 VALUES (153, 15);
INSERT INTO 시음노트_향 VALUES (153, 20);
INSERT INTO 시음노트 VALUES (154, 'user014', 52, TIMESTAMP '2025-12-06 05:53:25', 1, 3, 2, 1, 5, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (154, 9);
INSERT INTO 시음노트 VALUES (155, 'user021', 7, TIMESTAMP '2025-06-11 09:35:35', 2, 4, 2, 2, 4, '과일향이 풍부하고 달콤함');
INSERT INTO 시음노트_향 VALUES (155, 2);
INSERT INTO 시음노트_향 VALUES (155, 19);
INSERT INTO 시음노트 VALUES (156, 'user015', 4, TIMESTAMP '2026-04-09 06:46:52', 3, 5, 2, 1, 3, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (156, 1);
INSERT INTO 시음노트_향 VALUES (156, 15);
INSERT INTO 시음노트 VALUES (157, 'user010', 27, TIMESTAMP '2026-05-26 01:15:05', 3, 3, 3, 5, 4, '가격 대비 훌륭함');
INSERT INTO 시음노트_향 VALUES (157, 14);
INSERT INTO 시음노트 VALUES (158, 'user010', 26, TIMESTAMP '2025-12-08 16:00:02', 1, 5, 4, 4, 3, '탄닌이 부드럽고 균형이 좋음');
INSERT INTO 시음노트_향 VALUES (158, 10);
INSERT INTO 시음노트 VALUES (159, 'user013', 36, TIMESTAMP '2026-05-13 11:33:57', 3, 4, 3, 2, 4, '산미가 깔끔하고 상쾌함');
INSERT INTO 시음노트_향 VALUES (159, 12);
INSERT INTO 시음노트_향 VALUES (159, 18);
INSERT INTO 시음노트 VALUES (160, 'user008', 25, TIMESTAMP '2025-06-19 13:48:19', 3, 4, 3, 1, 3, '오크와 바닐라 향이 진함');
INSERT INTO 시음노트_향 VALUES (160, 5);
INSERT INTO 시음노트_향 VALUES (160, 8);
COMMIT;

-- ---------- 4) 2학기 스키마 변경 (1차 보고서 2.3) ----------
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

CREATE SEQUENCE 시음노트SEQ START WITH 161;

-- 기존 시음노트를 집계 컬럼에 반영 (원래는 SP_와인통계_재계산(NULL, ...) 실행)
UPDATE 와인 w
   SET w.시음노트수 = (SELECT COUNT(*) FROM 시음노트 s WHERE s.와인ID = w.와인ID),
       w.별점합계   = (SELECT NVL(SUM(별점), 0) FROM 시음노트 s WHERE s.와인ID = w.와인ID),
       w.평균별점   = (SELECT ROUND(AVG(별점), 2) FROM 시음노트 s WHERE s.와인ID = w.와인ID);

-- 테스트 계정: 모두 비밀번호 1234, user001 은 관리자
UPDATE 회원 SET 권한 = '관리자' WHERE 회원ID = 'user001';

COMMIT;

-- 확인
SELECT COUNT(*) AS 와인수 FROM 와인;
SELECT COUNT(*) AS 시음노트수 FROM 시음노트;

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

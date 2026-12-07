-- =====================================================================
-- 12. 마무리 (10·11 실데이터를 넣은 다음 마지막에 F5 '스크립트 실행')
--  1) user001을 관리자로 지정 (관리자 화면: 통계 재계산, 보조품종 일괄 등록, 삭제이력)
--  2) 와인 집계 재계산 (트리거로 이미 맞지만 한 번 더 맞춤)
--  3) 결과 확인
-- =====================================================================
SET SERVEROUTPUT ON
COLUMN 테이블 FORMAT A16
COLUMN 회원ID FORMAT A10
COLUMN 권한 FORMAT A6

-- 1) 관리자 지정
UPDATE 회원 SET 권한 = '관리자' WHERE 회원ID = 'user001';

-- 2) 와인 집계 재계산
DECLARE
    v_갱신수 NUMBER;
BEGIN
    SP_와인통계_재계산(NULL, v_갱신수);
    DBMS_OUTPUT.PUT_LINE('집계 재계산 와인 수: ' || v_갱신수);
END;
/

COMMIT;

-- 3) 결과 확인
-- 테이블 건수 (기대: 지역 330, 양조장 915, 품종 136, 와인 998, 와인_보조품종 648, 향 22,
--              회원 300, 시음노트 300, 시음노트_향 300, 추천결과 0, 시음노트_삭제이력 0)
SELECT '지역' AS 테이블, COUNT(*) AS 건수 FROM 지역
UNION ALL SELECT '양조장', COUNT(*) FROM 양조장
UNION ALL SELECT '품종', COUNT(*) FROM 품종
UNION ALL SELECT '와인', COUNT(*) FROM 와인
UNION ALL SELECT '와인_보조품종', COUNT(*) FROM 와인_보조품종
UNION ALL SELECT '향', COUNT(*) FROM 향
UNION ALL SELECT '회원', COUNT(*) FROM 회원
UNION ALL SELECT '시음노트', COUNT(*) FROM 시음노트
UNION ALL SELECT '시음노트_향', COUNT(*) FROM 시음노트_향
UNION ALL SELECT '추천결과', COUNT(*) FROM 추천결과
UNION ALL SELECT '시음노트_삭제이력', COUNT(*) FROM 시음노트_삭제이력;

-- 집계와 실제 시음노트가 다른 와인 수 (기대: 0)
SELECT COUNT(*) AS 집계불일치와인수
  FROM 와인 w
 WHERE w.시음노트수 <> (SELECT COUNT(*)            FROM 시음노트 s WHERE s.와인ID = w.와인ID)
    OR w.별점합계   <> (SELECT NVL(SUM(s.별점), 0) FROM 시음노트 s WHERE s.와인ID = w.와인ID)
    OR NVL(w.평균별점, -1)
                    <> NVL((SELECT ROUND(AVG(s.별점), 2) FROM 시음노트 s WHERE s.와인ID = w.와인ID), -1);

-- 관리자 계정 (기대: user001)
SELECT 회원ID, 권한 FROM 회원 WHERE 권한 = '관리자';

-- 새 시음노트 번호 (기대: 301)
SELECT LAST_NUMBER AS 다음시음노트번호 FROM USER_SEQUENCES WHERE SEQUENCE_NAME = '시음노트SEQ';

CREATE OR REPLACE PROCEDURE SP_회원_와인추천 (
    Pi_회원ID   IN  회원.회원ID%TYPE,
    Pi_추천수   IN  NUMBER,
    Po_추천건수 OUT NUMBER
)
AS
    V_당도   NUMBER;
    V_산미   NUMBER;
    V_바디감 NUMBER;
    V_탄닌   NUMBER;
    V_노트수 NUMBER;
BEGIN
    -- 1) 선호 프로파일: 별점 4점 이상 시음노트의 평균
    SELECT AVG(당도), AVG(산미), AVG(바디감), AVG(탄닌), COUNT(*)
      INTO V_당도, V_산미, V_바디감, V_탄닌, V_노트수
      FROM 시음노트
     WHERE 회원ID = Pi_회원ID AND 별점 >= 4;

    IF V_노트수 = 0 THEN
        RAISE_APPLICATION_ERROR(-20010,
            '별점 4점 이상인 시음노트가 없어 추천할 수 없습니다.');
    END IF;

    -- 2) 이전 추천결과 삭제
    DELETE FROM 추천결과 WHERE 회원ID = Pi_회원ID;

    -- 3) 차이점수 오름차순(같으면 외부평점 내림차순) 상위 N개 저장
    --    12/01 추가: 평균별점 3점 미만 와인 제외 (노트 없는 와인은 포함)
    INSERT INTO 추천결과 (회원ID, 와인ID, 순위, 차이점수)
    SELECT Pi_회원ID, 와인ID, ROWNUM, 차이점수
      FROM (SELECT w.와인ID,
                   ABS(w.당도 - V_당도) + ABS(w.산미 - V_산미)
                 + ABS(w.바디감 - V_바디감) + ABS(w.탄닌 - V_탄닌) AS 차이점수
              FROM 와인 w
             WHERE w.당도 IS NOT NULL AND w.산미 IS NOT NULL
               AND w.바디감 IS NOT NULL AND w.탄닌 IS NOT NULL
               AND (w.평균별점 IS NULL OR w.평균별점 >= 3)
               AND w.와인ID NOT IN (SELECT 와인ID FROM 시음노트
                                     WHERE 회원ID = Pi_회원ID)
             ORDER BY 차이점수, w.외부평점 DESC)
     WHERE ROWNUM <= Pi_추천수;

    Po_추천건수 := SQL%ROWCOUNT;

    -- 4) 12/01 추가: 남은 추천 수 초기화 (2)의 DELETE가 트리거로 깎은 값을 되돌림)
    UPDATE 회원
       SET 남은추천수 = Po_추천건수,
           추천갱신필요 = 'N'
     WHERE 회원ID = Pi_회원ID;
END SP_회원_와인추천;
/

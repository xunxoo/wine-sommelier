CREATE OR REPLACE PROCEDURE SP_와인통계_재계산 (
    Pi_와인ID IN  와인.와인ID%TYPE,     -- NULL이면 전체 와인
    Po_갱신수 OUT NUMBER
)
AS
BEGIN
    UPDATE 와인 w
       SET w.시음노트수 = (SELECT COUNT(*)             FROM 시음노트 s WHERE s.와인ID = w.와인ID),
           w.별점합계   = (SELECT NVL(SUM(s.별점), 0)   FROM 시음노트 s WHERE s.와인ID = w.와인ID),
           w.평균별점   = (SELECT ROUND(AVG(s.별점), 2) FROM 시음노트 s WHERE s.와인ID = w.와인ID)
     WHERE Pi_와인ID IS NULL OR w.와인ID = Pi_와인ID;

    Po_갱신수 := SQL%ROWCOUNT;   -- 방금 UPDATE된 행 수 (암시적 커서 속성)
END SP_와인통계_재계산;
/
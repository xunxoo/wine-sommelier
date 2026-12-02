-- 07_TRG_추천_남은수.sql
-- 연쇄 2단계: 추천결과가 1건 지워질 때마다 회원의 남은추천수를 1 줄임
CREATE OR REPLACE TRIGGER TRG_추천_남은수
    AFTER DELETE ON 추천결과
    FOR EACH ROW
BEGIN
    UPDATE 회원
       SET 남은추천수 = 남은추천수 - 1
     WHERE 회원ID = :OLD.회원ID;
END TRG_추천_남은수;
/

-- 06_TRG_추천_시음반영.sql
-- 연쇄 1단계: 추천받은 와인에 시음노트를 쓰면 그 와인을 추천결과에서 지움
-- (문제1: 이미 마셔본 와인이 추천 목록에 계속 남는 문제)
CREATE OR REPLACE TRIGGER TRG_추천_시음반영
    AFTER INSERT ON 시음노트
    FOR EACH ROW
BEGIN
    DELETE FROM 추천결과
     WHERE 회원ID = :NEW.회원ID
       AND 와인ID = :NEW.와인ID;
END TRG_추천_시음반영;
/

-- 08_TRG_회원_추천갱신.sql
-- 연쇄 3단계: 남은추천수가 줄어서 1개 이하가 되면 추천갱신필요 = 'Y'
-- (문제3: 추천이 바닥나도 새 추천을 안 받는 문제 → 웹이 'Y'를 보고 SP_회원_와인추천 자동 호출)
-- 줄어들 때만 검사 → SP_회원_와인추천 마지막의 초기화 UPDATE에는 반응하지 않음
CREATE OR REPLACE TRIGGER TRG_회원_추천갱신
    BEFORE UPDATE ON 회원
    FOR EACH ROW
BEGIN
    IF :NEW.남은추천수 < :OLD.남은추천수 AND :NEW.남은추천수 <= 1 THEN
        :NEW.추천갱신필요 := 'Y';
    END IF;
END TRG_회원_추천갱신;
/

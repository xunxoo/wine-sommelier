-- TRG_시음노트_삭제처리 : 시음노트 삭제 직전에 ① 시음노트_향 삭제(FK 해소) ② 삭제이력 보관
-- BEFORE : 부모(시음노트) 행이 지워지기 전에 자식(시음노트_향)을 먼저 지워야 FK 위배 없음
CREATE OR REPLACE TRIGGER TRG_시음노트_삭제처리
    BEFORE DELETE
    ON 시음노트
    FOR EACH ROW
BEGIN
    -- ① 자식 행 먼저 삭제 (FK에 ON DELETE CASCADE 없음)
    DELETE FROM 시음노트_향 WHERE 시음노트ID = :OLD.시음노트ID;

    -- ② 삭제이력 보관 (삭제자 = DB 접속 계정, 요구사항 30)
    INSERT INTO 시음노트_삭제이력 (시음노트ID, 회원ID, 와인ID, 별점, 작성일시, 삭제일시, 삭제자)
    VALUES (:OLD.시음노트ID, :OLD.회원ID, :OLD.와인ID, :OLD.별점, :OLD.작성일시, SYSDATE, USER);
END TRG_시음노트_삭제처리;
/
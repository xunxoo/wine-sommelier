-- TRG_시음노트_통계 : 시음노트 변경 시 와인 집계(시음노트수·별점합계·평균별점) 자동 반영
-- :OLD·:NEW 값으로 증감 → 시음노트 재조회 없음 (ORA-04091 회피)
CREATE OR REPLACE TRIGGER TRG_시음노트_통계
    AFTER INSERT OR UPDATE OR DELETE
    ON 시음노트
    FOR EACH ROW
BEGIN
    IF INSERTING THEN
        UPDATE 와인
           SET 시음노트수 = 시음노트수 + 1,
               별점합계   = 별점합계 + :NEW.별점,
               평균별점   = ROUND((별점합계 + :NEW.별점) / (시음노트수 + 1), 2)
         WHERE 와인ID = :NEW.와인ID;

    ELSIF UPDATING THEN
        -- 회원ID·와인ID 변경 차단 (JPA는 안 바뀐 컬럼도 SET에 넣으므로 값으로 비교)
        IF :OLD.회원ID <> :NEW.회원ID OR :OLD.와인ID <> :NEW.와인ID THEN
            RAISE_APPLICATION_ERROR(-20020,
                '시음노트의 회원ID·와인ID는 변경할 수 없습니다.');
        END IF;

        UPDATE 와인
           SET 별점합계 = 별점합계 - :OLD.별점 + :NEW.별점,
               평균별점 = ROUND((별점합계 - :OLD.별점 + :NEW.별점) / 시음노트수, 2)
         WHERE 와인ID = :NEW.와인ID;

    ELSIF DELETING THEN
        UPDATE 와인
           SET 시음노트수 = 시음노트수 - 1,
               별점합계   = 별점합계 - :OLD.별점,
               평균별점   = CASE WHEN 시음노트수 = 1 THEN NULL   -- 마지막 노트 삭제
                                 ELSE ROUND((별점합계 - :OLD.별점) / (시음노트수 - 1), 2)
                            END
         WHERE 와인ID = :OLD.와인ID;
    END IF;
END TRG_시음노트_통계;
/
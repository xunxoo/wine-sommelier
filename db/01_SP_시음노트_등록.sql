CREATE OR REPLACE PROCEDURE SP_시음노트_등록 (
    Pi_회원ID     IN 시음노트.회원ID%TYPE,
    Pi_와인ID     IN 시음노트.와인ID%TYPE,
    Pi_당도       IN 시음노트.당도%TYPE,
    Pi_산미       IN 시음노트.산미%TYPE,
    Pi_바디감     IN 시음노트.바디감%TYPE,
    Pi_탄닌       IN 시음노트.탄닌%TYPE,
    Pi_별점       IN 시음노트.별점%TYPE,
    Pi_한줄평     IN 시음노트.한줄평%TYPE,
    Pi_향목록     IN VARCHAR2,                    -- '14,15' 형식, 향 1개 이상 필수
    Po_시음노트ID OUT 시음노트.시음노트ID%TYPE
)
AS
    V_시음노트ID 시음노트.시음노트ID%TYPE;
    V_남은목록   VARCHAR2(4000) := Pi_향목록;    -- IN 파라미터는 값 변경 불가 → 복사
    V_쉼표위치   NUMBER;
    V_향ID       시음노트_향.향ID%TYPE;
BEGIN
    -- 0) 향은 1개 이상 필수 (1차 보고서 설계) → 시퀀스 발급 전에 검사
    IF TRIM(Pi_향목록) IS NULL THEN
        RAISE_APPLICATION_ERROR(-20011, '향을 1개 이상 선택해야 합니다.');
    END IF;

    -- 1) 새 시음노트ID 발급
    SELECT 시음노트SEQ.NEXTVAL INTO V_시음노트ID FROM DUAL;

    -- 2) 시음노트 등록 (작성일시는 DEFAULT)
    INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 당도, 산미, 바디감, 탄닌, 별점, 한줄평)
    VALUES (V_시음노트ID, Pi_회원ID, Pi_와인ID, Pi_당도, Pi_산미, Pi_바디감, Pi_탄닌, Pi_별점, Pi_한줄평);

    -- 3) 향목록을 쉼표로 잘라 시음노트_향에 등록
    WHILE V_남은목록 IS NOT NULL LOOP
        V_쉼표위치 := INSTR(V_남은목록, ',');
        IF V_쉼표위치 > 0 THEN
            V_향ID     := TO_NUMBER(TRIM(SUBSTR(V_남은목록, 1, V_쉼표위치 - 1)));
            V_남은목록 := SUBSTR(V_남은목록, V_쉼표위치 + 1);
        ELSE
            V_향ID     := TO_NUMBER(TRIM(V_남은목록));
            V_남은목록 := NULL;
        END IF;

        IF V_향ID IS NOT NULL THEN               -- '14,,15' 같은 빈 칸은 건너뜀
            INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (V_시음노트ID, V_향ID);
        END IF;
    END LOOP;

    Po_시음노트ID := V_시음노트ID;
END SP_시음노트_등록;
/
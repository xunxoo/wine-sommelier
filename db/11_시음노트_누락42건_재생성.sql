-- =====================================================================
-- 시음노트 누락 42건 재생성 (ID 128~163, 295~300)
-- 생성: 2026-11-25 / 1팀 조장 이형언
-- 보고서 44쪽 캡처 중복으로 원본이 없는 42건. 회원·와인·날짜·점수는 1학기와 같은 규칙으로 새로 만든 값, 향은 보고서 원본 값
-- 실행: SQL Developer에서 F5(스크립트 실행). 반드시 맨 위 SET DEFINE OFF 포함 (이름의 & 때문)
-- =====================================================================
SET DEFINE OFF;

INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (128, 'user002', 323, TIMESTAMP '2025-07-16 12:00:00', 5, 2, 1, 5, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (129, 'user027', 685, TIMESTAMP '2025-09-09 12:00:00', 1, 3, 5, 4, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (130, 'user090', 924, TIMESTAMP '2024-09-29 12:00:00', 1, 1, 5, 3, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (131, 'user026', 636, TIMESTAMP '2023-06-18 12:00:00', 2, 3, 4, 3, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (132, 'user053', 381, TIMESTAMP '2024-07-02 12:00:00', 5, 3, 1, 3, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (133, 'user062', 402, TIMESTAMP '2025-08-05 12:00:00', 1, 4, 2, 2, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (134, 'user062', 204, TIMESTAMP '2025-06-15 12:00:00', 1, 5, 2, 3, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (135, 'user012', 128, TIMESTAMP '2023-09-03 12:00:00', 5, 4, 5, 2, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (136, 'user046', 578, TIMESTAMP '2025-06-23 12:00:00', 2, 4, 5, 3, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (137, 'user004', 183, TIMESTAMP '2023-06-01 12:00:00', 3, 1, 3, 5, 3, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (138, 'user039', 828, TIMESTAMP '2025-04-25 12:00:00', 4, 1, 2, 2, 3, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (139, 'user058', 462, TIMESTAMP '2025-09-14 12:00:00', 5, 1, 1, 5, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (140, 'user087', 641, TIMESTAMP '2023-12-11 12:00:00', 2, 4, 3, 5, 3, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (141, 'user016', 6, TIMESTAMP '2025-05-21 12:00:00', 5, 2, 2, 2, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (142, 'user046', 578, TIMESTAMP '2023-04-09 12:00:00', 5, 1, 1, 1, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (143, 'user068', 506, TIMESTAMP '2023-08-03 12:00:00', 1, 1, 3, 2, 3, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (144, 'user088', 366, TIMESTAMP '2025-01-26 12:00:00', 3, 1, 1, 2, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (145, 'user054', 683, TIMESTAMP '2023-11-22 12:00:00', 2, 5, 5, 3, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (146, 'user083', 838, TIMESTAMP '2025-03-09 12:00:00', 4, 4, 4, 4, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (147, 'user046', 589, TIMESTAMP '2023-01-16 12:00:00', 5, 1, 3, 1, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (148, 'user097', 357, TIMESTAMP '2023-04-16 12:00:00', 4, 5, 4, 5, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (149, 'user059', 161, TIMESTAMP '2025-03-01 12:00:00', 5, 3, 3, 5, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (150, 'user036', 528, TIMESTAMP '2025-11-20 12:00:00', 2, 4, 3, 3, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (151, 'user099', 644, TIMESTAMP '2025-03-30 12:00:00', 5, 2, 4, 4, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (152, 'user046', 449, TIMESTAMP '2024-02-25 12:00:00', 3, 1, 3, 4, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (153, 'user019', 898, TIMESTAMP '2023-11-15 12:00:00', 5, 3, 4, 3, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (154, 'user056', 514, TIMESTAMP '2023-05-03 12:00:00', 2, 1, 5, 3, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (155, 'user053', 352, TIMESTAMP '2023-05-01 12:00:00', 5, 5, 1, 3, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (156, 'user049', 707, TIMESTAMP '2024-01-22 12:00:00', 3, 4, 2, 2, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (157, 'user011', 567, TIMESTAMP '2025-03-04 12:00:00', 2, 1, 4, 5, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (158, 'user030', 408, TIMESTAMP '2023-05-30 12:00:00', 2, 2, 2, 3, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (159, 'user015', 93, TIMESTAMP '2024-02-29 12:00:00', 3, 4, 3, 5, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (160, 'user018', 306, TIMESTAMP '2025-04-23 12:00:00', 4, 3, 5, 2, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (161, 'user040', 585, TIMESTAMP '2024-12-01 12:00:00', 5, 3, 4, 2, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (162, 'user016', 580, TIMESTAMP '2023-07-03 12:00:00', 1, 3, 5, 5, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (163, 'user002', 825, TIMESTAMP '2024-04-23 12:00:00', 3, 1, 3, 1, 5, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (295, 'user045', 217, TIMESTAMP '2025-06-26 12:00:00', 4, 3, 1, 5, 2, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (296, 'user009', 363, TIMESTAMP '2023-07-13 12:00:00', 5, 3, 1, 5, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (297, 'user076', 999, TIMESTAMP '2024-12-16 12:00:00', 1, 5, 4, 2, 3, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (298, 'user065', 162, TIMESTAMP '2024-05-07 12:00:00', 4, 2, 4, 2, 1, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (299, 'user091', 940, TIMESTAMP '2025-02-25 12:00:00', 3, 3, 2, 1, 4, '시음 메모');
INSERT INTO 시음노트 (시음노트ID, 회원ID, 와인ID, 작성일시, 당도, 산미, 바디감, 탄닌, 별점, 한줄평) VALUES (300, 'user096', 186, TIMESTAMP '2025-09-23 12:00:00', 3, 1, 3, 3, 2, '시음 메모');

INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (131, 1);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (132, 10);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (133, 6);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (133, 13);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (133, 20);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (134, 17);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (137, 12);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (137, 16);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (138, 14);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (142, 9);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (142, 16);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (146, 12);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (146, 13);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (147, 2);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (147, 18);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (148, 22);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (149, 3);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (149, 9);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (150, 11);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (150, 16);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (152, 5);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (155, 17);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (155, 18);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (155, 22);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (157, 7);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (157, 9);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (157, 19);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (158, 18);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (158, 21);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (158, 22);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (161, 6);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (161, 18);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (162, 6);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (162, 17);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (296, 6);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (296, 9);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (296, 18);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (297, 9);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (297, 14);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (298, 19);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (299, 6);
INSERT INTO 시음노트_향 (시음노트ID, 향ID) VALUES (300, 11);

COMMIT;

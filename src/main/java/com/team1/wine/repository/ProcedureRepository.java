package com.team1.wine.repository;

public interface ProcedureRepository {

    // 생성된 시음노트ID 반환
    Long registerNote(String memberId, Long wineId, int sweetness, int acidity, int body,
                      int tannin, int rating, String comment, String aromaIds);

    // 저장된 추천 건수 반환
    int recommend(String memberId, int count);

    // wineId가 null이면 전체, 갱신된 와인 수 반환
    int recalcStats(Long wineId);
}

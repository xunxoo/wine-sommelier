package com.team1.wine.repository;

public interface ProcedureRepository {

    Long registerTastingNote(
            Long memberId,
            Long wineId,
            Integer sweetness,
            Integer acidity,
            Integer body,
            Integer tannin,
            Double rating,
            String comment,
            String aromaIdsCsv
    );

    long recalculateWineStats(Long wineId);

    int recommendWinesForMember(Long memberId, int recommendCount);
}

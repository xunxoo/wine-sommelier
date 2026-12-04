package com.team1.wine.repository;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;

import java.util.List;
import java.util.Optional;

public interface AdminRepository {

    // 보조품종 여러 개를 한 트랜잭션으로 등록 (하나라도 실패하면 전체 rollback)
    int insertSubGrapes(Long wineId, List<Integer> grapeIds);

    Optional<WineGrapeInfo> findWineGrapes(Long wineId);

    List<DeleteLogRow> findDeleteLogs();
}

package com.team1.wine.repository;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;

import java.util.List;
import java.util.Optional;

public interface AdminRepository {

    int insertSubGrape(Long wineId, Long grapeId);

    Optional<WineGrapeInfo> findWineGrapes(Long wineId);

    List<DeleteLogRow> findDeleteLogs();
}

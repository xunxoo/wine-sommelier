package com.team1.wine.repository;

import com.team1.wine.domain.Wine;

import java.util.List;
import java.util.Optional;

public interface WineRepository {

    Optional<Wine> findById(Long wineId);

    List<Wine> findByIds(List<Long> wineIds);
}

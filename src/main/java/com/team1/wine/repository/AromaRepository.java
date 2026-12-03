package com.team1.wine.repository;

import com.team1.wine.dto.Aroma;

import java.util.List;

public interface AromaRepository {

    List<Aroma> findAll();
}

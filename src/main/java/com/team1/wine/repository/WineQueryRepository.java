package com.team1.wine.repository;

import com.team1.wine.dto.Grape;
import com.team1.wine.dto.NoteRow;
import com.team1.wine.dto.WineNames;
import com.team1.wine.dto.WineRow;
import com.team1.wine.dto.WineSearchCond;

import java.util.List;
import java.util.Optional;

public interface WineQueryRepository {

    List<WineRow> search(WineSearchCond c);

    // search와 같은 조건, 200건 제한 없이 전부 조회 (보고서 계산용)
    List<WineRow> searchAll(WineSearchCond c);

    Optional<WineNames> findNames(Long wineId);

    List<NoteRow> findNotesOfWine(Long wineId);

    List<String> findCountries();

    List<Grape> findGrapes();
}

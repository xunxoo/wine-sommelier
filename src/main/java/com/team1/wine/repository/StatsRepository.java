package com.team1.wine.repository;

import com.team1.wine.dto.GrapeCount;
import com.team1.wine.dto.GroupGrapeStat;
import com.team1.wine.dto.PriceBandStat;

import java.time.LocalDate;
import java.util.List;

public interface StatsRepository {

    List<PriceBandStat> priceBand();

    List<GrapeCount> topGrapes(LocalDate from, LocalDate to, int topN);

    List<GroupGrapeStat> byAgeGroup();

    List<GroupGrapeStat> byGender();
}

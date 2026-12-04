package com.team1.wine.service;

import com.team1.wine.dto.GrapeCount;
import com.team1.wine.dto.GroupGrapeStat;
import com.team1.wine.dto.PriceBandStat;
import com.team1.wine.repository.StatsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StatsService {

    private final StatsRepository statsRepository;

    @Autowired
    public StatsService(StatsRepository statsRepository) {
        this.statsRepository = statsRepository;
    }

    public List<PriceBandStat> priceBand() {
        return statsRepository.priceBand();
    }

    public List<GrapeCount> topGrapes(LocalDate from, LocalDate to, int topN) {
        return statsRepository.topGrapes(from, to, topN);
    }

    public List<GroupGrapeStat> byAgeGroup() {
        return statsRepository.byAgeGroup();
    }

    public List<GroupGrapeStat> byGender() {
        return statsRepository.byGender();
    }
}

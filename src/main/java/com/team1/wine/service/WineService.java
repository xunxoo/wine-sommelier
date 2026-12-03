package com.team1.wine.service;

import com.team1.wine.dto.Grape;
import com.team1.wine.dto.GroupSubtotal;
import com.team1.wine.dto.NoteRow;
import com.team1.wine.dto.SearchReport;
import com.team1.wine.dto.WineDetail;
import com.team1.wine.dto.WineNames;
import com.team1.wine.dto.WineRow;
import com.team1.wine.dto.WineSearchCond;
import com.team1.wine.domain.Wine;
import com.team1.wine.repository.WineQueryRepository;
import com.team1.wine.repository.WineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

@Service
public class WineService {
    private final WineQueryRepository wineQueryRepository;
    private final WineRepository wineRepository;

    @Autowired
    public WineService(WineQueryRepository wineQueryRepository, WineRepository wineRepository) {
        this.wineQueryRepository = wineQueryRepository;
        this.wineRepository = wineRepository;
    }

    public List<WineRow> search(WineSearchCond cond) {
        return wineQueryRepository.search(cond);
    }

    // SQL GROUP BY 대신 200건 제한 없이 조회한 전체 결과를 Java 반복문으로 묶어 소계/합계 계산
    public SearchReport report(WineSearchCond cond) {
        List<WineRow> wines = wineQueryRepository.searchAll(cond);
        String groupBy = cond.getGroupBy();
        String groupLabel;
        if ("wineType".equals(groupBy)) {
            groupLabel = "와인종류";
        } else if ("grape".equals(groupBy)) {
            groupLabel = "주품종";
        } else {
            groupLabel = "국가";
        }

        Map<String, List<WineRow>> groups = new TreeMap<>();
        for (WineRow w : wines) {
            String key;
            if ("wineType".equals(groupBy)) {
                key = w.getWineType();
            } else if ("grape".equals(groupBy)) {
                key = w.getGrape();
            } else {
                key = w.getCountry();
            }
            if (key == null) {
                key = "(" + groupLabel + " 미상)";
            }
            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }
            groups.get(key).add(w);
        }

        List<GroupSubtotal> subtotals = new ArrayList<>();
        for (Map.Entry<String, List<WineRow>> entry : groups.entrySet()) {
            List<WineRow> group = entry.getValue();
            subtotals.add(new GroupSubtotal(entry.getKey(), group.size(), averagePrice(group),
                    averagePoints(group), averageRating(group), topPointsWine(group)));
        }
        return new SearchReport(groupLabel, subtotals, wines.size(),
                averagePrice(wines), averagePoints(wines), topPointsWine(wines));
    }

    // 외부평점이 가장 높은 와인 (같으면 정렬 순서상 먼저 나온 와인, 평점이 모두 없으면 null)
    private static WineRow topPointsWine(List<WineRow> wines) {
        WineRow top = null;
        for (WineRow w : wines) {
            if (w.getPoints() != null && (top == null || w.getPoints() > top.getPoints())) {
                top = w;
            }
        }
        return top;
    }

    private static BigDecimal averagePrice(List<WineRow> wines) {
        long sum = 0;
        int count = 0;
        for (WineRow w : wines) {
            if (w.getPrice() != null) {
                sum += w.getPrice();
                count++;
            }
        }
        return average(BigDecimal.valueOf(sum), count);
    }

    private static BigDecimal averagePoints(List<WineRow> wines) {
        long sum = 0;
        int count = 0;
        for (WineRow w : wines) {
            if (w.getPoints() != null) {
                sum += w.getPoints();
                count++;
            }
        }
        return average(BigDecimal.valueOf(sum), count);
    }

    private static BigDecimal averageRating(List<WineRow> wines) {
        BigDecimal sum = BigDecimal.ZERO;
        int count = 0;
        for (WineRow w : wines) {
            if (w.getAvgRating() != null) {
                sum = sum.add(w.getAvgRating());
                count++;
            }
        }
        return average(sum, count);
    }

    // SQL AVG처럼 값이 있는 것만 평균, 하나도 없으면 null
    private static BigDecimal average(BigDecimal sum, int count) {
        if (count == 0) {
            return null;
        }
        return sum.divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
    }

    // 기본 정보는 WineRepository, 조인이 필요한 이름은 WineQueryRepository에서 조회
    public Optional<WineDetail> detail(Long wineId) {
        Optional<Wine> wineOptional = wineRepository.findById(wineId);
        if (wineOptional.isEmpty()) {
            return Optional.empty();
        }
        Optional<WineNames> namesOptional = wineQueryRepository.findNames(wineId);
        if (namesOptional.isEmpty()) {
            return Optional.empty();
        }
        Wine w = wineOptional.get();
        WineNames n = namesOptional.get();
        return Optional.of(new WineDetail(
                w.getId(), w.getName(), w.getVintage(), w.getPrice(), w.getPoints(), w.getWineType(),
                n.getWinery(), n.getCountry(), n.getProvince(), n.getRegion(), n.getMainGrape(), n.getSubGrapes(),
                w.getSweetness(), w.getAcidity(), w.getBody(), w.getTannin(),
                w.getNoteCount(), w.getAvgRating()));
    }

    public List<NoteRow> notesOfWine(Long wineId) {
        return wineQueryRepository.findNotesOfWine(wineId);
    }

    public List<String> countries() {
        return wineQueryRepository.findCountries();
    }

    public List<Grape> grapes() {
        return wineQueryRepository.findGrapes();
    }
}

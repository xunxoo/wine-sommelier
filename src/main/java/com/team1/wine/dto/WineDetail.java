package com.team1.wine.dto;

import java.math.BigDecimal;

public class WineDetail {

    private final Long wineId;
    private final String name;
    private final Integer vintage;
    private final Integer price;
    private final Integer points;
    private final String wineType;
    private final String winery;
    private final String country;
    private final String province;
    private final String region;
    private final String mainGrape;
    private final String subGrapes;
    private final Integer sweetness;
    private final Integer acidity;
    private final Integer body;
    private final Integer tannin;
    private final Integer noteCount;
    private final BigDecimal avgRating;

    public WineDetail(Long wineId, String name, Integer vintage, Integer price, Integer points,
                      String wineType, String winery, String country, String province, String region,
                      String mainGrape, String subGrapes,
                      Integer sweetness, Integer acidity, Integer body, Integer tannin,
                      Integer noteCount, BigDecimal avgRating) {
        this.wineId = wineId;
        this.name = name;
        this.vintage = vintage;
        this.price = price;
        this.points = points;
        this.wineType = wineType;
        this.winery = winery;
        this.country = country;
        this.province = province;
        this.region = region;
        this.mainGrape = mainGrape;
        this.subGrapes = subGrapes;
        this.sweetness = sweetness;
        this.acidity = acidity;
        this.body = body;
        this.tannin = tannin;
        this.noteCount = noteCount;
        this.avgRating = avgRating;
    }

    public Long getWineId() {
        return wineId;
    }

    public String getName() {
        return name;
    }

    public Integer getVintage() {
        return vintage;
    }

    public Integer getPrice() {
        return price;
    }

    public Integer getPoints() {
        return points;
    }

    public String getWineType() {
        return wineType;
    }

    public String getWinery() {
        return winery;
    }

    public String getCountry() {
        return country;
    }

    public String getProvince() {
        return province;
    }

    public String getRegion() {
        return region;
    }

    public String getMainGrape() {
        return mainGrape;
    }

    public String getSubGrapes() {
        return subGrapes;
    }

    public Integer getSweetness() {
        return sweetness;
    }

    public Integer getAcidity() {
        return acidity;
    }

    public Integer getBody() {
        return body;
    }

    public Integer getTannin() {
        return tannin;
    }

    public Integer getNoteCount() {
        return noteCount;
    }

    public BigDecimal getAvgRating() {
        return avgRating;
    }
}

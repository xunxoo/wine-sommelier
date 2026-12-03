package com.team1.wine.dto;

// 비어 있는 조건은 검색에서 제외
public class WineSearchCond {

    private String keyword;
    private String wineType;
    private String country;
    private Long grapeId;
    private Integer minPrice;
    private Integer maxPrice;
    private Integer minVintage;
    private Integer maxVintage;
    // points(외부평점) / rating(평균별점) / priceAsc / priceDesc / vintage
    private String sort = "points";
    // 보고서 묶음 기준: country(국가) / wineType(와인종류) / grape(주품종)
    private String groupBy = "country";

    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
    public String getWineType() { return wineType; }
    public void setWineType(String wineType) { this.wineType = wineType; }
    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
    public Long getGrapeId() { return grapeId; }
    public void setGrapeId(Long grapeId) { this.grapeId = grapeId; }
    public Integer getMinPrice() { return minPrice; }
    public void setMinPrice(Integer minPrice) { this.minPrice = minPrice; }
    public Integer getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Integer maxPrice) { this.maxPrice = maxPrice; }
    public Integer getMinVintage() { return minVintage; }
    public void setMinVintage(Integer minVintage) { this.minVintage = minVintage; }
    public Integer getMaxVintage() { return maxVintage; }
    public void setMaxVintage(Integer maxVintage) { this.maxVintage = maxVintage; }
    public String getSort() { return sort; }
    public void setSort(String sort) { this.sort = sort; }
    public String getGroupBy() { return groupBy; }
    public void setGroupBy(String groupBy) { this.groupBy = groupBy; }
}

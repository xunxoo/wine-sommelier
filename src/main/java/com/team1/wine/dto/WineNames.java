package com.team1.wine.dto;

public class WineNames {

    private final String winery;
    private final String country;
    private final String province;
    private final String region;
    private final String mainGrape;
    private final String subGrapes;

    public WineNames(String winery, String country, String province, String region,
                     String mainGrape, String subGrapes) {
        this.winery = winery;
        this.country = country;
        this.province = province;
        this.region = region;
        this.mainGrape = mainGrape;
        this.subGrapes = subGrapes;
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
}

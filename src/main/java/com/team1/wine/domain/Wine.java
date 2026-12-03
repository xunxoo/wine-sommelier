package com.team1.wine.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

// 시음노트수, 별점합계, 평균별점은 트리거가 관리 -> 조회 전용 매핑
@Entity
@Table(name = "와인")
public class Wine {

    @Id
    @Column(name = "와인ID")
    private Long id;

    @Column(name = "양조장ID")
    private Long wineryId;

    @Column(name = "주품종ID")
    private Long mainGrapeId;

    @Column(name = "이름")
    private String name;

    @Column(name = "빈티지")
    private Integer vintage;

    @Column(name = "가격")
    private Integer price;

    @Column(name = "외부평점")
    private Integer points;

    @Column(name = "와인종류")
    private String wineType;

    @Column(name = "산미")
    private Integer acidity;

    @Column(name = "당도")
    private Integer sweetness;

    @Column(name = "바디감")
    private Integer body;

    @Column(name = "탄닌")
    private Integer tannin;

    @Column(name = "시음노트수", insertable = false, updatable = false)
    private Integer noteCount;

    @Column(name = "별점합계", insertable = false, updatable = false)
    private Integer ratingSum;

    @Column(name = "평균별점", insertable = false, updatable = false)
    private BigDecimal avgRating;

    protected Wine() {
    }

    // JDBC 구현체에서 조회 결과로 와인 생성 시 사용
    public Wine(Long id, Long wineryId, Long mainGrapeId, String name, Integer vintage, Integer price,
                Integer points, String wineType, Integer acidity, Integer sweetness, Integer body,
                Integer tannin, Integer noteCount, Integer ratingSum, BigDecimal avgRating) {
        this.id = id;
        this.wineryId = wineryId;
        this.mainGrapeId = mainGrapeId;
        this.name = name;
        this.vintage = vintage;
        this.price = price;
        this.points = points;
        this.wineType = wineType;
        this.acidity = acidity;
        this.sweetness = sweetness;
        this.body = body;
        this.tannin = tannin;
        this.noteCount = noteCount;
        this.ratingSum = ratingSum;
        this.avgRating = avgRating;
    }

    public Long getId() { return id; }
    public Long getWineryId() { return wineryId; }
    public Long getMainGrapeId() { return mainGrapeId; }
    public String getName() { return name; }
    public Integer getVintage() { return vintage; }
    public Integer getPrice() { return price; }
    public Integer getPoints() { return points; }
    public String getWineType() { return wineType; }
    public Integer getAcidity() { return acidity; }
    public Integer getSweetness() { return sweetness; }
    public Integer getBody() { return body; }
    public Integer getTannin() { return tannin; }
    public Integer getNoteCount() { return noteCount; }
    public Integer getRatingSum() { return ratingSum; }
    public BigDecimal getAvgRating() { return avgRating; }
}

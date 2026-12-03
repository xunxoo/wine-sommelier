package com.team1.wine.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

// 등록은 SP_시음노트_등록, Repository는 조회/수정/삭제 전용
@Entity
@Table(name = "시음노트")
public class TastingNote {

    @Id
    @Column(name = "시음노트ID")
    private Long id;

    // 회원ID, 와인ID는 UPDATE에서 제외 (트리거 변경 금지 검사)
    @Column(name = "회원ID", updatable = false)
    private String memberId;

    @Column(name = "와인ID", updatable = false)
    private Long wineId;

    @Column(name = "작성일시", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "당도")
    private Integer sweetness;

    @Column(name = "산미")
    private Integer acidity;

    @Column(name = "바디감")
    private Integer body;

    @Column(name = "탄닌")
    private Integer tannin;

    @Column(name = "별점")
    private Integer rating;

    @Column(name = "한줄평")
    private String comment;

    protected TastingNote() {
    }

    // JDBC 구현체에서 조회 결과로 시음노트 생성 시 사용
    public TastingNote(Long id, String memberId, Long wineId, LocalDateTime createdAt,
                       Integer sweetness, Integer acidity, Integer body, Integer tannin,
                       Integer rating, String comment) {
        this.id = id;
        this.memberId = memberId;
        this.wineId = wineId;
        this.createdAt = createdAt;
        this.sweetness = sweetness;
        this.acidity = acidity;
        this.body = body;
        this.tannin = tannin;
        this.rating = rating;
        this.comment = comment;
    }

    // 평가 항목과 한줄평만 수정 가능
    public void updateEvaluation(Integer sweetness, Integer acidity, Integer body,
                                 Integer tannin, Integer rating, String comment) {
        this.sweetness = sweetness;
        this.acidity = acidity;
        this.body = body;
        this.tannin = tannin;
        this.rating = rating;
        this.comment = comment;
    }

    public Long getId() { return id; }
    public String getMemberId() { return memberId; }
    public Long getWineId() { return wineId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public Integer getSweetness() { return sweetness; }
    public Integer getAcidity() { return acidity; }
    public Integer getBody() { return body; }
    public Integer getTannin() { return tannin; }
    public Integer getRating() { return rating; }
    public String getComment() { return comment; }
}

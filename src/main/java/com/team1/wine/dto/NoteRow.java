package com.team1.wine.dto;

import java.time.LocalDateTime;

public class NoteRow {

    private final Long noteId;
    private final String memberId;
    private final String memberName;
    private final Long wineId;
    private final String wineName;
    private final LocalDateTime createdAt;
    private final Integer sweetness;
    private final Integer acidity;
    private final Integer body;
    private final Integer tannin;
    private final Integer rating;
    private final String comment;
    private final String aromas;

    public NoteRow(Long noteId, String memberId, String memberName, Long wineId, String wineName,
                   LocalDateTime createdAt, Integer sweetness, Integer acidity, Integer body,
                   Integer tannin, Integer rating, String comment, String aromas) {
        this.noteId = noteId;
        this.memberId = memberId;
        this.memberName = memberName;
        this.wineId = wineId;
        this.wineName = wineName;
        this.createdAt = createdAt;
        this.sweetness = sweetness;
        this.acidity = acidity;
        this.body = body;
        this.tannin = tannin;
        this.rating = rating;
        this.comment = comment;
        this.aromas = aromas;
    }

    public Long getNoteId() {
        return noteId;
    }

    public String getMemberId() {
        return memberId;
    }

    public String getMemberName() {
        return memberName;
    }

    public Long getWineId() {
        return wineId;
    }

    public String getWineName() {
        return wineName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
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

    public Integer getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public String getAromas() {
        return aromas;
    }
}

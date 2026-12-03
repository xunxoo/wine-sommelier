package com.team1.wine.dto;

import java.time.LocalDateTime;

public class DeleteLogRow {

    private final Long noteId;
    private final String memberId;
    private final Long wineId;
    private final Integer rating;
    private final LocalDateTime createdAt;
    private final LocalDateTime deletedAt;
    private final String deletedBy;

    public DeleteLogRow(Long noteId, String memberId, Long wineId, Integer rating,
                        LocalDateTime createdAt, LocalDateTime deletedAt, String deletedBy) {
        this.noteId = noteId;
        this.memberId = memberId;
        this.wineId = wineId;
        this.rating = rating;
        this.createdAt = createdAt;
        this.deletedAt = deletedAt;
        this.deletedBy = deletedBy;
    }

    public Long getNoteId() {
        return noteId;
    }

    public String getMemberId() {
        return memberId;
    }

    public Long getWineId() {
        return wineId;
    }

    public Integer getRating() {
        return rating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getDeletedAt() {
        return deletedAt;
    }

    public String getDeletedBy() {
        return deletedBy;
    }
}

package com.team1.wine.repository;

import com.team1.wine.domain.TastingNote;

import java.util.List;
import java.util.Optional;

public interface TastingNoteRepository {

    Optional<TastingNote> findById(Long noteId);

    List<TastingNote> findByMemberId(String memberId);

    // 당도, 산미, 바디감, 탄닌, 별점, 한줄평만 수정
    void update(TastingNote note);

    void delete(TastingNote note);
}

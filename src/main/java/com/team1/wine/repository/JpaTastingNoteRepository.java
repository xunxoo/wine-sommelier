package com.team1.wine.repository;

import com.team1.wine.domain.TastingNote;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

// 등록은 저장 프로시저, 시음노트_향 삭제는 트리거 담당 -> persist/cascade 없음
public class JpaTastingNoteRepository implements TastingNoteRepository {
    private final EntityManager em;

    public JpaTastingNoteRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<TastingNote> findById(Long noteId) {
        TastingNote note = em.find(TastingNote.class, noteId);
        return Optional.ofNullable(note);
    }

    @Override
    public List<TastingNote> findByMemberId(String memberId) {
        return em.createQuery(
                        "select n from TastingNote n where n.memberId = :memberId order by n.createdAt desc",
                        TastingNote.class)
                .setParameter("memberId", memberId)
                .getResultList();
    }

    // 회원ID, 와인ID는 updatable=false -> UPDATE 문에서 제외
    @Override
    public void update(TastingNote note) {
        em.merge(note);
    }

    @Override
    public void delete(TastingNote note) {
        em.remove(note);
    }
}

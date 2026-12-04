package com.team1.wine.service;

import com.team1.wine.dto.NoteForm;
import com.team1.wine.dto.Aroma;
import com.team1.wine.dto.NoteRow;
import com.team1.wine.domain.TastingNote;
import com.team1.wine.domain.Wine;
import com.team1.wine.repository.ProcedureRepository;
import com.team1.wine.repository.AromaRepository;
import com.team1.wine.repository.TastingNoteRepository;
import com.team1.wine.repository.WineRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class NoteService {

    private final ProcedureRepository procedureRepository;
    private final TastingNoteRepository noteRepository;
    private final WineRepository wineRepository;
    private final AromaRepository aromaRepository;

    @Autowired
    public NoteService(ProcedureRepository procedureRepository, TastingNoteRepository noteRepository,
                       WineRepository wineRepository, AromaRepository aromaRepository) {
        this.procedureRepository = procedureRepository;
        this.noteRepository = noteRepository;
        this.wineRepository = wineRepository;
        this.aromaRepository = aromaRepository;
    }

    // 시음노트와 향을 저장 프로시저로 한 번에 등록
    public Long register(String memberId, NoteForm f) {
        StringBuilder sb = new StringBuilder();
        for (Long aromaId : f.getAromaIds()) {
            if (sb.length() > 0) {
                sb.append(",");
            }
            sb.append(String.valueOf(aromaId));
        }
        String aromaIds = sb.toString();
        return procedureRepository.registerNote(memberId, f.getWineId(),
                f.getSweetness(), f.getAcidity(), f.getBody(), f.getTannin(), f.getRating(),
                f.getComment(), aromaIds);
    }

    // 다른 회원 노트를 수정/삭제하지 못하게 본인 노트만 조회
    public Optional<TastingNote> findOwned(Long noteId, String memberId) {
        Optional<TastingNote> note = noteRepository.findById(noteId);
        if (note.isPresent() && note.get().getMemberId().equals(memberId)) {
            return note;
        }
        return Optional.empty();
    }

    // 변경 감지 대신 update 직접 호출 -> JDBC, JPA 구현체 모두 UPDATE (TRG_시음노트_통계 실행)
    @Transactional
    public boolean update(Long noteId, String memberId, NoteForm f) {
        Optional<TastingNote> note = findOwned(noteId, memberId);
        if (note.isEmpty()) {
            return false;
        }
        TastingNote n = note.get();
        n.updateEvaluation(f.getSweetness(), f.getAcidity(), f.getBody(),
                f.getTannin(), f.getRating(), f.getComment());
        noteRepository.update(n);
        return true;
    }

    // 삭제 시 TRG_시음노트_삭제처리 다음 TRG_시음노트_통계 실행
    @Transactional
    public boolean delete(Long noteId, String memberId) {
        Optional<TastingNote> note = findOwned(noteId, memberId);
        if (note.isEmpty()) {
            return false;
        }
        noteRepository.delete(note.get());
        return true;
    }

    public List<NoteRow> myNotes(String memberId) {
        List<TastingNote> notes = noteRepository.findByMemberId(memberId);
        List<Long> wineIds = new ArrayList<>();
        for (TastingNote n : notes) {
            if (!wineIds.contains(n.getWineId())) {
                wineIds.add(n.getWineId());
            }
        }
        Map<Long, String> wineNames = new HashMap<>();
        for (Wine w : wineRepository.findByIds(wineIds)) {
            if (!wineNames.containsKey(w.getId())) {
                wineNames.put(w.getId(), w.getName());
            }
        }
        List<NoteRow> rows = new ArrayList<>();
        for (TastingNote n : notes) {
            rows.add(new NoteRow(
                    n.getId(), n.getMemberId(), null, n.getWineId(), wineNames.get(n.getWineId()),
                    n.getCreatedAt(), n.getSweetness(), n.getAcidity(), n.getBody(), n.getTannin(),
                    n.getRating(), n.getComment(), null));
        }
        return rows;
    }

    public Optional<Wine> findWine(Long wineId) {
        return wineId == null ? Optional.empty() : wineRepository.findById(wineId);
    }

    public List<Aroma> aromas() {
        return aromaRepository.findAll();
    }

    public Map<String, List<Aroma>> aromasByCategory() {
        Map<String, List<Aroma>> result = new LinkedHashMap<>();
        for (Aroma a : aromas()) {
            if (!result.containsKey(a.getCategory())) {
                result.put(a.getCategory(), new ArrayList<>());
            }
            result.get(a.getCategory()).add(a);
        }
        return result;
    }
}

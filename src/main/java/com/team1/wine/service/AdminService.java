package com.team1.wine.service;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;
import com.team1.wine.repository.ProcedureRepository;
import com.team1.wine.repository.AdminRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    private final ProcedureRepository procedureRepository;
    private final AdminRepository adminRepository;

    public AdminService(ProcedureRepository procedureRepository, AdminRepository adminRepository) {
        this.procedureRepository = procedureRepository;
        this.adminRepository = adminRepository;
    }

    // wineId가 null이면 전체 와인 재계산
    public int recalc(Long wineId) {
        return procedureRepository.recalcStats(wineId);
    }

    public void addSubGrape(Long wineId, Long grapeId) {
        adminRepository.insertSubGrape(wineId, grapeId);
    }

    public Optional<WineGrapeInfo> wineGrapes(Long wineId) {
        return wineId == null ? Optional.empty() : adminRepository.findWineGrapes(wineId);
    }

    public List<DeleteLogRow> deleteLogs() {
        return adminRepository.findDeleteLogs();
    }
}

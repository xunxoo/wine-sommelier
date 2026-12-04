package com.team1.wine.service;

import com.team1.wine.dto.DeleteLogRow;
import com.team1.wine.dto.WineGrapeInfo;
import com.team1.wine.repository.ProcedureRepository;
import com.team1.wine.repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AdminService {

    private final ProcedureRepository procedureRepository;
    private final AdminRepository adminRepository;

    @Autowired
    public AdminService(ProcedureRepository procedureRepository, AdminRepository adminRepository) {
        this.procedureRepository = procedureRepository;
        this.adminRepository = adminRepository;
    }

    // wineId가 null이면 전체 와인 재계산
    public int recalc(Long wineId) {
        return procedureRepository.recalcStats(wineId);
    }

    // 트랜잭션은 Repository에서 JDBC로 직접 처리하므로 @Transactional을 붙이지 않음
    public int addSubGrapes(Long wineId, List<Integer> grapeIds) {
        return adminRepository.insertSubGrapes(wineId, grapeIds);
    }

    public Optional<WineGrapeInfo> wineGrapes(Long wineId) {
        return wineId == null ? Optional.empty() : adminRepository.findWineGrapes(wineId);
    }

    public List<DeleteLogRow> deleteLogs() {
        return adminRepository.findDeleteLogs();
    }
}

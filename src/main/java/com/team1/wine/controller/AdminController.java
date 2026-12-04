package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.service.AdminService;
import com.team1.wine.service.WineService;
import com.team1.wine.util.Db;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class AdminController {
    private final AdminService adminService;
    private final WineService wineService;

    @Autowired
    public AdminController(AdminService adminService, WineService wineService) {
        this.adminService = adminService;
        this.wineService = wineService;
    }

    @GetMapping("/admin")
    public String page(@RequestParam(required = false) Long wineId,
                       HttpSession session, HttpServletRequest request, Model model) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        if (!loginMember.isAdmin()) {
            return "redirect:/wines?denied=1";
        }
        model.addAttribute("loginMember", loginMember);
        model.addAttribute("wineId", wineId);
        try {
            model.addAttribute("grapes", wineService.grapes());
            model.addAttribute("wineGrapes", adminService.wineGrapes(wineId).orElse(null));
            model.addAttribute("logs", adminService.deleteLogs());
        } catch (DataAccessException e) {
            model.addAttribute("grapes", List.of());
            model.addAttribute("logs", List.of());
            model.addAttribute("error", Db.userMessage(e));
        }
        return "admin/admin";
    }

    // 와인ID를 비우면 전체 와인 재계산
    @PostMapping("/admin/recalc")
    public String recalc(@RequestParam(required = false) Long wineId,
                         HttpSession session, HttpServletRequest request, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        if (!loginMember.isAdmin()) {
            return "redirect:/wines?denied=1";
        }
        try {
            int updated = adminService.recalc(wineId);
            ra.addFlashAttribute("message", (wineId == null ? "전체 와인" : "와인ID " + wineId)
                    + " 통계 재계산 완료 - 갱신된 와인 수: " + updated);
        } catch (DataAccessException e) {
            ra.addFlashAttribute("error", Db.userMessage(e));
        }
        return "redirect:/admin";
    }

    // 체크한 보조품종을 한 트랜잭션으로 등록, 하나라도 트리거에 걸리면 전체 취소
    @PostMapping("/admin/subgrape")
    public String addSubGrapes(@RequestParam Long wineId,
                               @RequestParam(required = false) List<Integer> grapeIds,
                               HttpSession session, HttpServletRequest request, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        if (!loginMember.isAdmin()) {
            return "redirect:/wines?denied=1";
        }
        if (grapeIds == null || grapeIds.isEmpty()) {
            ra.addFlashAttribute("error", "보조품종을 하나 이상 선택하세요.");
            return "redirect:/admin?wineId=" + wineId;
        }
        try {
            int count = adminService.addSubGrapes(wineId, grapeIds);
            ra.addFlashAttribute("message", "보조품종 " + count + "개 등록");
        } catch (DataAccessException e) {
            ra.addFlashAttribute("error", Db.userMessage(e)
                    + " 전체 취소(rollback)되어 하나도 등록되지 않았습니다.");
        }
        return "redirect:/admin?wineId=" + wineId;
    }
}

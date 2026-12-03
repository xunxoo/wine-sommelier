package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.service.RecommendService;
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
public class RecommendController {
    // 별점 4점 이상 시음노트가 없을 때 SP_회원_와인추천이 내는 오류 번호
    private static final int NO_PROFILE_ERROR = 20010;
    private static final String NO_PROFILE_NOTICE =
            "별점 4점 이상을 준 시음노트가 없어 아직 추천할 수 없습니다. 마음에 든 와인의 시음노트를 먼저 작성해 주세요.";

    private final RecommendService recommendService;

    @Autowired
    public RecommendController(RecommendService recommendService) {
        this.recommendService = recommendService;
    }

    @GetMapping("/recommend")
    public String page(HttpSession session, HttpServletRequest request, Model model) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        model.addAttribute("loginMember", loginMember);
        // 트리거가 추천갱신필요를 'Y'로 바꿨거나 추천이 비어 있으면 새로 추천
        try {
            recommendService.refreshIfNeeded(loginMember.getId());
        } catch (DataAccessException e) {
            if (Db.oracleErrorCode(e) == NO_PROFILE_ERROR) {
                model.addAttribute("notice", NO_PROFILE_NOTICE);
            } else {
                model.addAttribute("error", Db.userMessage(e));
            }
        }
        try {
            model.addAttribute("status", recommendService.status(loginMember.getId()));
            model.addAttribute("profile", recommendService.profile(loginMember.getId()));
            model.addAttribute("results", recommendService.results(loginMember.getId()));
        } catch (DataAccessException e) {
            model.addAttribute("results", List.of());
            model.addAttribute("error", Db.userMessage(e));
        }
        return "recommend";
    }

    @PostMapping("/recommend")
    public String run(@RequestParam(defaultValue = "5") int count,
                      HttpSession session, HttpServletRequest request, RedirectAttributes ra) {
        LoginMember loginMember = LoginMember.from(session);
        if (loginMember == null) {
            return AuthController.redirectToLogin(request);
        }
        int safeCount = Math.max(1, Math.min(count, 20));
        try {
            int saved = recommendService.runRecommend(loginMember.getId(), safeCount);
            if (saved == 0) {
                ra.addFlashAttribute("message",
                        "별점 4점 이상을 준 시음노트가 없어 선호 프로파일을 만들 수 없습니다. 시음노트를 먼저 작성해 주세요.");
            } else {
                ra.addFlashAttribute("message", "맞춤 추천 " + saved + "건을 새로 만들었습니다.");
            }
        } catch (DataAccessException e) {
            if (Db.oracleErrorCode(e) == NO_PROFILE_ERROR) {
                ra.addFlashAttribute("notice", NO_PROFILE_NOTICE);
            } else {
                ra.addFlashAttribute("error", Db.userMessage(e));
            }
        }
        return "redirect:/recommend";
    }
}

package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.dto.WineDetail;
import com.team1.wine.dto.WineSearchCond;
import com.team1.wine.service.WineService;
import com.team1.wine.util.Db;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Optional;

@Controller
public class WineController {
    private final WineService wineService;

    @Autowired
    public WineController(WineService wineService) {
        this.wineService = wineService;
    }

    @GetMapping("/wines")
    public String search(@ModelAttribute("cond") WineSearchCond cond,
                         @RequestParam(required = false) String denied,
                         HttpSession session, Model model) {
        model.addAttribute("loginMember", LoginMember.from(session));
        if (denied != null) {
            model.addAttribute("error", "관리자 권한이 있는 회원만 접근할 수 있습니다.");
        }
        try {
            model.addAttribute("wines", wineService.search(cond));
            model.addAttribute("report", wineService.report(cond));
            model.addAttribute("countries", wineService.countries());
            model.addAttribute("grapes", wineService.grapes());
        } catch (DataAccessException e) {
            model.addAttribute("wines", List.of());
            model.addAttribute("countries", List.of());
            model.addAttribute("grapes", List.of());
            model.addAttribute("error", Db.userMessage(e));
        }
        return "wines/search";
    }

    @GetMapping("/wines/{wineId}")
    public String detail(@PathVariable Long wineId, HttpSession session, Model model) {
        model.addAttribute("loginMember", LoginMember.from(session));
        Optional<WineDetail> wine = wineService.detail(wineId);
        if (wine.isEmpty()) {
            model.addAttribute("error", "존재하지 않는 와인입니다. (와인ID " + wineId + ")");
            return "error-page";
        }
        model.addAttribute("wine", wine.get());
        model.addAttribute("notes", wineService.notesOfWine(wineId));
        return "wines/detail";
    }
}

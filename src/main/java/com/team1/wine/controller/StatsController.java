package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.service.StatsService;
import com.team1.wine.util.Db;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.List;

@Controller
public class StatsController {
    private final StatsService statsService;

    @Autowired
    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/stats")
    public String stats(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                        @RequestParam(defaultValue = "5") int topN,
                        HttpSession session, Model model) {
        model.addAttribute("loginMember", LoginMember.from(session));

        LocalDate end = to != null ? to : LocalDate.now();
        LocalDate start = from != null ? from : end.minusYears(1);
        if (start.isAfter(end)) {
            LocalDate tmp = start;
            start = end;
            end = tmp;
        }
        int n = Math.max(1, Math.min(topN, 20));

        model.addAttribute("from", start);
        model.addAttribute("to", end);
        model.addAttribute("topN", n);
        try {
            model.addAttribute("priceBand", statsService.priceBand());
            model.addAttribute("topGrapes", statsService.topGrapes(start, end, n));
            model.addAttribute("byAge", statsService.byAgeGroup());
            model.addAttribute("byGender", statsService.byGender());
        } catch (DataAccessException e) {
            model.addAttribute("priceBand", List.of());
            model.addAttribute("topGrapes", List.of());
            model.addAttribute("byAge", List.of());
            model.addAttribute("byGender", List.of());
            model.addAttribute("error", Db.userMessage(e));
        }
        return "stats";
    }
}

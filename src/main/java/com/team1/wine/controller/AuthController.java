package com.team1.wine.controller;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Controller
public class AuthController {
    private final AuthService authService;

    @Autowired
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/wines";
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String redirect, HttpSession session, Model model) {
        model.addAttribute("loginMember", LoginMember.from(session));
        model.addAttribute("redirect", redirect);
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String memberId, @RequestParam String password,
                        @RequestParam(required = false) String redirect,
                        HttpServletRequest request, Model model) {
        Optional<LoginMember> login = authService.login(memberId, password);
        if (login.isEmpty()) {
            model.addAttribute("loginMember", LoginMember.from(request.getSession()));
            model.addAttribute("error", "회원ID 또는 비밀번호가 올바르지 않습니다.");
            model.addAttribute("memberId", memberId);
            model.addAttribute("redirect", redirect);
            return "login";
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(LoginMember.SESSION_KEY, login.get());

        boolean safeRedirect = redirect != null && redirect.startsWith("/") && !redirect.startsWith("//");
        return "redirect:" + (safeRedirect ? redirect : "/wines");
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/wines";
    }

    // 로그인 후 원래 화면으로 돌아오도록 현재 주소를 redirect 파라미터로 전달
    public static String redirectToLogin(HttpServletRequest request) {
        String target = request.getRequestURI();
        if (request.getQueryString() != null) {
            target += "?" + request.getQueryString();
        }
        return "redirect:/login?redirect=" + URLEncoder.encode(target, StandardCharsets.UTF_8);
    }
}

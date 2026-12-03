package com.team1.wine.dto;

import jakarta.servlet.http.HttpSession;

import java.io.Serializable;

public class LoginMember implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String SESSION_KEY = "loginMember";
    public static final String ROLE_ADMIN = "관리자";

    private final String id;
    private final String name;
    private final String role;

    public LoginMember(String id, String name, String role) {
        this.id = id;
        this.name = name;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equals(role);
    }

    // 로그인하지 않았으면 null
    public static LoginMember from(HttpSession session) {
        Object login = session.getAttribute(SESSION_KEY);
        return login instanceof LoginMember ? (LoginMember) login : null;
    }
}

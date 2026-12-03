package com.team1.wine.service;

import com.team1.wine.dto.LoginMember;
import com.team1.wine.repository.MemberRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final MemberRepository memberRepository;

    @Autowired
    public AuthService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    public Optional<LoginMember> login(String memberId, String password) {
        if (memberId == null || password == null) {
            return Optional.empty();
        }
        return memberRepository.findById(memberId.trim())
                .filter(m -> password.equals(m.getPassword()))
                .map(m -> new LoginMember(m.getId(), m.getName(),
                        m.getRole() == null ? "회원" : m.getRole()));
    }
}

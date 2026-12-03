package com.team1.wine.repository;

import com.team1.wine.domain.Member;
import jakarta.persistence.EntityManager;

import java.util.Optional;

public class JpaMemberRepository implements MemberRepository {
    private final EntityManager em;

    public JpaMemberRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<Member> findById(String memberId) {
        Member member = em.find(Member.class, memberId);
        return Optional.ofNullable(member);
    }
}

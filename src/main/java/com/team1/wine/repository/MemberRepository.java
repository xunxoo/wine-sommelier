package com.team1.wine.repository;

import com.team1.wine.domain.Member;

import java.util.Optional;

public interface MemberRepository {

    Optional<Member> findById(String memberId);
}

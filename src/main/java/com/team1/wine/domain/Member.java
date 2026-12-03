package com.team1.wine.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "회원")
public class Member {

    @Id
    @Column(name = "회원ID")
    private String id;

    @Column(name = "비밀번호")
    private String password;

    @Column(name = "이름")
    private String name;

    @Column(name = "생년월일")
    private LocalDate birthDate;

    @Column(name = "성별")
    private String gender;

    @Column(name = "회원가입일자")
    private LocalDate joinedAt;

    @Column(name = "권한")
    private String role;

    // JPA 용 기본 생성자
    protected Member() {
    }

    // JDBC 구현체에서 조회 결과로 회원 생성 시 사용
    public Member(String id, String password, String name, LocalDate birthDate,
                  String gender, LocalDate joinedAt, String role) {
        this.id = id;
        this.password = password;
        this.name = name;
        this.birthDate = birthDate;
        this.gender = gender;
        this.joinedAt = joinedAt;
        this.role = role;
    }

    public String getId() { return id; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getGender() { return gender; }
    public LocalDate getJoinedAt() { return joinedAt; }
    public String getRole() { return role; }
}

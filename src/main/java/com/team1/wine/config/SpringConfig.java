package com.team1.wine.config;

import com.team1.wine.repository.AdminRepository;
import com.team1.wine.repository.AromaRepository;
import com.team1.wine.repository.JdbcAdminRepository;
import com.team1.wine.repository.JdbcAromaRepository;
import com.team1.wine.repository.JdbcMemberRepository;
import com.team1.wine.repository.JdbcProcedureRepository;
import com.team1.wine.repository.JdbcRecommendRepository;
import com.team1.wine.repository.JdbcStatsRepository;
import com.team1.wine.repository.JdbcTastingNoteRepository;
import com.team1.wine.repository.JdbcTemplateAdminRepository;
import com.team1.wine.repository.JdbcTemplateAromaRepository;
import com.team1.wine.repository.JdbcTemplateMemberRepository;
import com.team1.wine.repository.JdbcTemplateRecommendRepository;
import com.team1.wine.repository.JdbcTemplateStatsRepository;
import com.team1.wine.repository.JdbcTemplateWineQueryRepository;
import com.team1.wine.repository.JdbcWineQueryRepository;
import com.team1.wine.repository.JdbcWineRepository;
import com.team1.wine.repository.JpaMemberRepository;
import com.team1.wine.repository.JpaTastingNoteRepository;
import com.team1.wine.repository.JpaWineRepository;
import com.team1.wine.repository.MemberRepository;
import com.team1.wine.repository.ProcedureRepository;
import com.team1.wine.repository.RecommendRepository;
import com.team1.wine.repository.StatsRepository;
import com.team1.wine.repository.TastingNoteRepository;
import com.team1.wine.repository.WineQueryRepository;
import com.team1.wine.repository.WineRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

// Repository 구현체 교체는 여기서만
@Configuration
public class SpringConfig {

    private final DataSource dataSource;
    private final EntityManager em;

    @Autowired
    public SpringConfig(DataSource dataSource, EntityManager em) {
        this.dataSource = dataSource;
        this.em = em;
    }

    @Bean
    public MemberRepository memberRepository() {
        return new JdbcMemberRepository(dataSource);
        //return new JdbcTemplateMemberRepository(dataSource);
        //return new JpaMemberRepository(em);
    }

    @Bean
    public WineRepository wineRepository() {
        return new JdbcWineRepository(dataSource);
        //return new JpaWineRepository(em);
    }

    @Bean
    public TastingNoteRepository tastingNoteRepository() {
        return new JdbcTastingNoteRepository(dataSource);
        //return new JpaTastingNoteRepository(em);
    }

    @Bean
    public WineQueryRepository wineQueryRepository() {
        return new JdbcWineQueryRepository(dataSource);
        //return new JdbcTemplateWineQueryRepository(dataSource);
    }

    @Bean
    public AromaRepository aromaRepository() {
        return new JdbcAromaRepository(dataSource);
        //return new JdbcTemplateAromaRepository(dataSource);
    }

    @Bean
    public RecommendRepository recommendRepository() {
        return new JdbcRecommendRepository(dataSource);
        //return new JdbcTemplateRecommendRepository(dataSource);
    }

    @Bean
    public StatsRepository statsRepository() {
        return new JdbcStatsRepository(dataSource);
        //return new JdbcTemplateStatsRepository(dataSource);
    }

    @Bean
    public AdminRepository adminRepository() {
        return new JdbcAdminRepository(dataSource);
        //return new JdbcTemplateAdminRepository(dataSource);
    }

    @Bean
    public ProcedureRepository procedureRepository() {
        return new JdbcProcedureRepository(dataSource);
    }
}

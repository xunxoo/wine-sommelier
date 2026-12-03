package com.team1.wine.repository;

import com.team1.wine.domain.Wine;
import jakarta.persistence.EntityManager;

import java.util.List;
import java.util.Optional;

public class JpaWineRepository implements WineRepository {
    private final EntityManager em;

    public JpaWineRepository(EntityManager em) {
        this.em = em;
    }

    @Override
    public Optional<Wine> findById(Long wineId) {
        Wine wine = em.find(Wine.class, wineId);
        return Optional.ofNullable(wine);
    }

    @Override
    public List<Wine> findByIds(List<Long> wineIds) {
        if (wineIds.isEmpty()) {
            return List.of();
        }
        return em.createQuery("select w from Wine w where w.id in :ids", Wine.class)
                .setParameter("ids", wineIds)
                .getResultList();
    }
}

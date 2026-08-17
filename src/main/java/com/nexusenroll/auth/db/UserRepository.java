package com.nexusenroll.auth.db;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;

@Singleton
public class UserRepository {
    @Inject
    private EntityManager em;

    public void saveUser(UserEntity user) {
        em.getTransaction().begin();
        em.persist(user);
        em.getTransaction().commit();
    }

    public UserEntity findByUsername(String username) {
        return em.find(UserEntity.class, username);
    }
}
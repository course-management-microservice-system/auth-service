package com.nexusenroll.auth.db;

import java.util.List;

import com.nexusenroll.auth.db.entity.UserEntity;
import com.nexusenroll.auth.db.entity.UserRole;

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

    // public UserEntity findByUsername(String username) {
    // return em.find(UserEntity.class, username);
    // }
    public UserEntity findByEmail(String email) {
        return em.createQuery(
                "SELECT u FROM UserEntity u WHERE u.email = :email",
                UserEntity.class)
                .setParameter("email", email)
                .getResultStream()
                .findFirst()
                .orElse(null);
    }

    public List<UserEntity> findAllFaculty() {
        return em.createQuery(
                "SELECT u FROM UserEntity u WHERE u.role = :role",
                UserEntity.class)
                .setParameter("role", UserRole.FACULTY)
                .getResultList();
    }
}
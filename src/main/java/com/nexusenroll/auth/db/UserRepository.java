package com.nexusenroll.auth.db;

import java.util.List;

import com.nexusenroll.auth.db.entity.AccountStatus;
import com.nexusenroll.auth.db.entity.UserEntity;
import com.nexusenroll.auth.db.entity.UserRole;

import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;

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
    // public UserEntity findByEmail(String email) {
    // return em.createQuery(
    // "SELECT u FROM UserEntity u WHERE u.email = :email",
    // UserEntity.class)
    // .setParameter("email", email)
    // .getResultStream()
    // .findFirst()
    // .orElse(null);
    // }
    public UserEntity findByEmail(String email) {
        try {
            return em.createQuery(
                    "SELECT u FROM UserEntity u WHERE u.email = :email",
                    UserEntity.class)
                    .setParameter("email", email)
                    .getSingleResult();
        } catch (NoResultException e) {
            return null; // User not found
        }
    }

    public List<UserEntity> findAllFaculty() {
        return em.createQuery(
                "SELECT u FROM UserEntity u WHERE u.role = :role",
                UserEntity.class)
                .setParameter("role", UserRole.FACULTY)
                .getResultList();
    }

    public List<UserEntity> findAll() {
        return em.createQuery(
                "SELECT u FROM UserEntity u",
                UserEntity.class)
                .getResultList();
    }

    public UserEntity updateUserStatus(String userId, String status) {

        EntityTransaction transaction = em.getTransaction();

        try {
            transaction.begin();

            UserEntity user = em.find(UserEntity.class, userId);

            if (user == null) {
                transaction.rollback();
                return null;
            }

            user.setStatus(
                    AccountStatus.valueOf(status.toUpperCase()));

            transaction.commit();

            return user;

        } catch (Exception e) {

            if (transaction.isActive()) {
                transaction.rollback();
            }

            throw e;
        }
    }

    public long countActiveUsers() {
        return em.createQuery(
                "SELECT COUNT(u) FROM UserEntity u " +
                        "WHERE u.status = :statu",
                Long.class)
                .setParameter("statu", AccountStatus.ACTIVE)
                .getSingleResult();
    }

}
package ru.memman.repository;

import ru.memman.entity.Guard;
import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Repository
@AllArgsConstructor
@Log4j2
public class GuardRepository {
private EntityManager entityManager;
    @Transactional(readOnly = true)
    public Optional<Guard> findGuard(String uuid){
        Optional<Guard> guard;
        try {
            guard = Optional.of(entityManager.createQuery("from Guard a where a.tokenUser=:uuid", Guard.class)
                    .setParameter("uuid", uuid)
                    .getSingleResult());

        } catch (RuntimeException e) {
            log.warn("Error in finding guard: {}", e.getMessage());
            guard = Optional.empty();
        }
        return guard;
    }
@Transactional(readOnly = true)
    public Optional<Guard> findGuardWithLinkingPerson(String uuid){
    Optional<Guard> guard;
    try {
        guard = Optional.of(entityManager.createQuery("from Guard a left join fetch a.linkedPerson where a.tokenUser=:uuid", Guard.class)
                .setParameter("uuid", uuid)
                .getSingleResult());

    } catch (RuntimeException e) {
        log.warn("Error in finding guard with linkPerson: {}", e.getMessage());
        guard = Optional.empty();
    }
    return guard;
}
    @Transactional(readOnly = true)
    public List<Guard> findAllGuardWithLinkingPersons(Set<String> uuids){
        List<Guard> guards;
        try {
            guards = entityManager.createQuery("from Guard a left join fetch a.linkedPerson where a.tokenUser in :uuid", Guard.class)
                    .setParameter("uuid", uuids)
                    .getResultList();

        } catch (RuntimeException e) {
            log.warn("Error in finding guard with linkPerson: {}", e.getMessage());
            guards = new ArrayList<>();
        }
        return guards;
    }
@Transactional
    public Guard persistGuard(Guard guard) {
        try {
            entityManager.persist(guard);
        } catch (RuntimeException e) {
            log.warn("guard is not saved");
        }
        return guard;
    }
    @Transactional
    public Guard updateGuard(Guard guard) {
        try {
            entityManager.merge(guard);
        } catch (RuntimeException e) {
            log.warn("guard is not update");
        }
        return guard;
    }
    @Transactional
    public void updateGuardAll(Collection<Guard> guards) {
        try {
            int count = 0;
            for (Guard guard :
                    guards) {
                count++;
                if (count == 100) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
                entityManager.merge(guard);
            }
        } catch (RuntimeException e) {
            log.warn("pack of guards not updated");
        }
    }
    @Transactional
    public List<Guard> findGuardsByUuids(Set<String> externUuids) {
        List<Guard> guards;
        try {
            guards = entityManager.createQuery("from Guard r where r.tokenUser in :externUuids", Guard.class)
                    .setParameter("externUuids", externUuids)
                    .getResultList();
        } catch (RuntimeException e) {
            log.warn("something is wrong", e);
            return new ArrayList<>();
        }
        return guards;
    }
}

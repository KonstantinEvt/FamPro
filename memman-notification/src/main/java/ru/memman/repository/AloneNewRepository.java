package ru.memman.repository;

import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.entity.AloneNew;
import ru.memman.entity.Recipient;
import ru.memman.enums.Attention;

import java.util.*;

@Repository
@AllArgsConstructor
@Log4j2
public class AloneNewRepository {
    private EntityManager entityManager;

    @Transactional(readOnly = true)
    public List<AloneNew> getLettersWithLetterLocals(List<AloneNew> letters) {
        List<AloneNew> aloneNewList;
        try {
            aloneNewList = entityManager.createQuery("from AloneNew a left join fetch a.letterLocalisations where a in: letters", AloneNew.class)
                    .setParameter("letters", letters)
                    .getResultList();
        } catch (RuntimeException e) {
            log.info("Letters not found");
            aloneNewList = new ArrayList<>();
        }
        return aloneNewList;
    }
    @Transactional
    public Optional<AloneNew> getAloneNewForRequester(String externId, Attention attention) {
        List<AloneNew> aloneNews;
        try {
            aloneNews = entityManager.createQuery("from AloneNew a left join fetch a.sendTo where a.externId= :externId and a.attention=:attention", AloneNew.class)
                    .setParameter("externId", externId).
                    setParameter("attention", attention).getResultList();
        } catch (RuntimeException e) {
            log.info("Letter of requester not found");
            return Optional.empty();
        }
        return aloneNews.stream().findFirst();
    }
    @Transactional
    public void saveNewLetter(AloneNew aloneNew) {
        try {
            entityManager.persist(aloneNew);
        } catch (RuntimeException e) {
            log.info("Letter not persist");
        }
    }
    @Transactional(readOnly = true)
    public List<AloneNew> getLetters(Collection<String> externIds) {
        List<AloneNew> aloneNews;
        try {
            aloneNews = entityManager.createQuery("from AloneNew r left join fetch r.letterLocalisations where r.externId in :externIds", AloneNew.class)
                    .setParameter("externIds", externIds)
                    .getResultList();
        } catch (RuntimeException e) {
            log.warn("letters not found", e);
            aloneNews = new ArrayList<>();
        }
        return aloneNews;
    }
    @Transactional
    public void updateAll(Collection<AloneNew> aloneNews) {
        try {
            int count = 0;
            for (AloneNew aloneNew :
                    aloneNews) {
                count++;
                if (count == 100) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
                entityManager.merge(aloneNew);
            }
            entityManager.flush();
        } catch (RuntimeException e) {
            log.warn("pack of aloneNews not updated");
        }
    }
}

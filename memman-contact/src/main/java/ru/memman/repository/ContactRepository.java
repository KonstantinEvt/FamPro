package ru.memman.repository;

import jakarta.persistence.EntityManager;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.entity.Contact;
import ru.memman.entity.ContactLocal;
import ru.memman.entity.RealMen;

import java.util.*;

@Repository
@AllArgsConstructor
@Log4j2
public class ContactRepository {
    private EntityManager entityManager;

    @Transactional
    public List<Contact> getContactsWithLocalisations(Collection<Contact> contactSet) {
        List<Contact> contacts;
        try {
            contacts = entityManager.createQuery("from Contact c left join fetch c.locals where c in :contacts", Contact.class)
                    .setParameter("contacts", contactSet)
                    .getResultList();
        } catch (RuntimeException e) {
            log.warn("something is wrong", e);
            return new ArrayList<>();
        }
        return contacts;

    }

    @Transactional
    public Optional<Contact> getContactWithLocalisations(UUID contactUuid) {
        Optional<Contact> contact;
        try {
            contact = Optional.of(entityManager.createQuery("from Contact c left join fetch c.locals where c.uuid= :contactUuid", Contact.class)
                    .setParameter("contactUuid", contactUuid)
                    .getSingleResult());
        } catch (RuntimeException e) {
            log.warn("contact not found");
            return Optional.empty();
        }
        return contact;

    }
    @Transactional
    public Optional<Contact> getContact(UUID contactUuid) {
        Optional<Contact> contact;
        try {
            contact = Optional.of(entityManager.createQuery("from Contact c where c.uuid= :contactUuid", Contact.class)
                    .setParameter("contactUuid", contactUuid)
                    .getSingleResult());
        } catch (RuntimeException e) {
            log.warn("contact not found");
            return Optional.empty();
        }
        return contact;

    }
    @Transactional
    public List<Contact> getContacts(Collection<UUID> uuids) {
        List<Contact> contacts;
        try {
            contacts = entityManager.createQuery("from Contact c where c.uuid in :uuids", Contact.class)
                    .setParameter("uuids", uuids)
                    .getResultList();
        } catch (RuntimeException e) {
            log.warn("something is wrong", e);
            return new ArrayList<>();
        }
        return contacts;

    }

    @Transactional
    public void detach(Contact contact) {
        try {
            entityManager.detach(contact);
        } catch (RuntimeException e) {
            log.warn("contact: {} not detached", contact.getPersonUuid());
        }
    }

    @Transactional
    public void detachAll(Collection<Contact> contacts) {
        try {
            contacts.forEach(x -> entityManager.detach(x));
        } catch (RuntimeException e) {
            log.warn("users not detached");
        }
    }
    @Transactional
    public void removeAll(Collection<Contact> contacts) {
        try {
            contacts.forEach(x -> entityManager.remove(x));
        } catch (RuntimeException e) {
            log.warn("users not detached");
        }
    }
    @Transactional
    public void removeLocalsAll(Collection<ContactLocal> contactLocals) {
        try {
            contactLocals.forEach(x -> entityManager.remove(x));
        } catch (RuntimeException e) {
            log.warn("users not detached");
        }
    }
    @Transactional
    public void update(Contact contact) {
        try {
            entityManager.merge(contact);
        } catch (RuntimeException e) {
            log.warn("contact not updated");
        }
    }

    @Transactional
    public void updateAll(Collection<Contact> contacts) {
        try {
            int count = 0;
            for (Contact contact :
                    contacts) {
                count++;
                if (count == 100) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
                entityManager.merge(contact);
            }
        } catch (RuntimeException e) {
            log.warn("pack of contacts not updated");
        }
    }
//    @Transactional
//    public void updateAllLocals(Collection<ContactLocal> contactLocals) {
//        try {
//            int count = 0;
//            for (ContactLocal contact :
//                    contactLocals) {
//                count++;
//                if (count == 100) {
//                    entityManager.flush();
//                    entityManager.clear();
//                    count = 0;
//                }
//                entityManager.merge(contact);
//            }
//        } catch (RuntimeException e) {
//            log.warn("pack of contacts not updated");
//        }
//    }

    @Transactional
    public void persistAll(List<Contact> contacts) {
        try {
            int count = 0;
            for (Contact contact :
                    contacts) {
                count++;
                if (count == 100) {
                    entityManager.flush();
                    entityManager.clear();
                    count = 0;
                }
                entityManager.persist(contact);
            }
            entityManager.flush();
            log.info("pack of contacts persisted");
        } catch (RuntimeException e) {
            log.warn("pack of contacts not persisted");
        }
    }

    @Transactional
    public void persist(Contact contact) {
        try {
            entityManager.persist(contact);
        } catch (RuntimeException e) {
            log.warn("contact not persisted");
        }
    }
}

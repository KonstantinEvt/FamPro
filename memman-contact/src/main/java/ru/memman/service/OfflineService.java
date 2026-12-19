package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.dtos.OnlineUserDto;
import ru.memman.entity.Contact;
import ru.memman.entity.ContactLocal;
import ru.memman.entity.RealMen;
import ru.memman.enums.Localisation;
import ru.memman.holders.OnlineContactHolder;
import ru.memman.repository.ContactRepository;
import ru.memman.repository.RealManRepository;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
@EnableAsync
public class OfflineService {
    private final ContactService contactService;
    private final OnlineContactHolder onlineContactHolder;
    private final ContactRepository contactRepository;
    private final RealManRepository realManRepository;
    @Value("${application.schedule.delayToActualRemove}")
    private long delayToActualRemove;

    public OfflineService(ContactService contactService,
                          OnlineContactHolder onlineContactHolder,
                          ContactRepository contactRepository,
                          RealManRepository realManRepository) {
        this.contactService = contactService;
        this.onlineContactHolder = onlineContactHolder;
        this.contactRepository = contactRepository;
        this.realManRepository = realManRepository;
    }

    @Transactional
    public void setOffline(RealMen realMen) {
        Collection<Contact> contactSet = onlineContactHolder.getOnlineContactsMap().remove(realMen.getExternUuid());
        if (contactSet != null && !contactSet.isEmpty()) {
            Localisation holderLoc = contactSet.stream().findFirst().get().getLocalisation();
            RealMen inBaseMen = realManRepository.getRealManWithContactsByExternId(realMen.getExternUuid()).orElseThrow(() -> new RuntimeException("user not found"));
            Collection<Contact> inBaseContacts = contactRepository.getContactsWithLocalisations(inBaseMen.getContacts());
            Timestamp momentX = new Timestamp(System.currentTimeMillis());
            inBaseMen.setLastOnline(momentX);
            realMen.setLastOnline(momentX);
            realMen.setOnline(false);
            realMen.setLastTimeUse(momentX);
            inBaseMen.setLastTimeUse(momentX);
            if (!inBaseContacts.isEmpty()) {
                Localisation inBaseLoc = inBaseContacts.stream().findFirst().get().getLocalisation();
                if (inBaseLoc != holderLoc) contactService.covertContact(inBaseContacts, holderLoc, inBaseLoc);
                inBaseContacts.forEach(x -> {
                    x.setLastTimeUse(momentX);
                    Contact holderCon = contactSet.stream().filter(y -> Objects.equals(y.getUuid(), x.getUuid())).findFirst().orElseThrow(() -> new RuntimeException("contacts in base and holder not sinchron"));
                    correctContact(x, holderCon);
                });
            }
            contactRepository.updateAll(inBaseContacts);
        }
    }

    private void correctContact(Contact base, Contact donor) {
        base.setSpecify(donor.getSpecify());
        base.setRelation(donor.getRelation());
        List<ContactLocal> toRemoveAll = new ArrayList<>();
        if (!base.getLocals().isEmpty()) {
            List<ContactLocal> toRemove = new ArrayList<>();
            for (ContactLocal local :
                    base.getLocals()) {
                if (!local.isOrigin()) toRemove.add(local);
            }
            toRemove.forEach(base.getLocals()::remove);
            toRemoveAll.addAll(toRemove);
        }
        base.setExistLocalisation(!base.getLocals().isEmpty());
        contactRepository.removeLocalsAll(toRemoveAll);
    }

    @Async
    @Scheduled(fixedDelayString = "${application.schedule.timeOfRegularClean}")
    @Transactional
    void dropRealMenToBase() {
        long now = (new Timestamp(System.currentTimeMillis())).getTime();
        long timeBarrier = now - delayToActualRemove;
        Map<String, RealMen> holderMap = onlineContactHolder.getOnlineManMap();
        Map<String, RealMen> users = holderMap.values().stream().filter(x -> x.getLastTimeUse().getTime() < timeBarrier).collect(Collectors.toMap(RealMen::getExternUuid, x -> x));
        if (!users.isEmpty()) {
            for (RealMen realMen :
                    users.values()) {
                if (realMen.isOnline()) {
                    setOffline(realMen);
                }
            }
            List<RealMen> menList = realManRepository.getPersonsByUuids(users.keySet());
            if (!menList.isEmpty()) {
                menList.forEach(x -> {
                    x.setLastTimeUse(users.get(x.getExternUuid()).getLastTimeUse());
                    holderMap.remove(x.getExternUuid());
                });
                realManRepository.updateAll(menList);
                log.info("drop is complete");
            }
            users.keySet().forEach(holderMap::remove);
        }
        log.info("Drop realMans to base working");
    }
}

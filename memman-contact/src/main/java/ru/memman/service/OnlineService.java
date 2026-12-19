package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import ru.memman.dtos.ContactDto;
import ru.memman.entity.Contact;
import ru.memman.entity.RealMen;
import ru.memman.enums.Localisation;
import ru.memman.enums.Relation;
import ru.memman.holders.OnlineContactHolder;
import ru.memman.holders.TranscriptHolder;
import ru.memman.repository.ContactRepository;
import ru.memman.repository.RealManRepository;
import ru.memman.transcriters.AbstractTranscripter;

import java.sql.Timestamp;
import java.util.*;

@Service
@Log4j2
public class OnlineService {
    private final ContactService contactService;
    private final OnlineContactHolder onlineContactHolder;
    private final ContactRepository contactRepository;
    private final RealManRepository realManRepository;
    private final Map<String, Timestamp> changeContactMap;
    private final TranscriptHolder transcriptHolder;
    private final LinkedList<List<ContactDto>> checkRelation;

    public OnlineService(ContactService contactService,
                         OnlineContactHolder onlineContactHolder,
                         ContactRepository contactRepository,
                         RealManRepository realManRepository, Map<String, Timestamp> changeContactMap, TranscriptHolder transcriptHolder, LinkedList<List<ContactDto>> checkRelation) {
        this.contactService = contactService;
        this.onlineContactHolder = onlineContactHolder;
        this.contactRepository = contactRepository;
        this.realManRepository = realManRepository;
        this.changeContactMap = changeContactMap;
        this.transcriptHolder = transcriptHolder;
        this.checkRelation = checkRelation;
    }
    public List<ContactDto> getContactsDto(String ownerId) {
        List<ContactDto> contactDtoList = new ArrayList<>();
        List<Contact> listToResetRelation = new ArrayList<>();
        RealMen owner = onlineContactHolder.getOnlineManMap().get(ownerId);
        if (owner == null) return contactDtoList;
        Localisation localisation = owner.getLocalisation();
        log.info("Текущая локализация: {}", localisation.name());
        Collection<Contact> contacts = onlineContactHolder.getOnlineContactsMap().get(ownerId);
        if (contacts == null || contacts.isEmpty()) {
            RealMen realMen=realManRepository.getRealManWithContactsByExternId(ownerId).orElseThrow(()->new RuntimeException("realMen not found"));
            contactService.addContactsToHolder(realMen);
            contacts = onlineContactHolder.getOnlineContactsMap().get(ownerId);;
            if (contacts == null || contacts.isEmpty()) return contactDtoList;
        }
        Optional<Contact> first = contacts.stream().findFirst();
        if (first.get().getLocalisation() != owner.getLocalisation())
            contactService.covertContact(contacts, owner.getLocalisation(), first.get().getLocalisation());
        AbstractTranscripter transcripter = transcriptHolder.getTranscript(localisation);
        for (Contact con :
                contacts) {
            if (!con.isDeleted()) {
                RealMen person = con.getPerson();
                if (!Objects.equals(con.getPerson().getExternUuid(), ownerId) && (con.getLastTimeUse() == null || con.getLastTimeUse().before(person.getLastUpdate()))) {
                    listToResetRelation.add(con);
                }
                con.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
                contactDtoList.add(ContactDto.builder()
                        .uuid(con.getUuid())
                        .personUuid(con.getPersonUuid())
                        .linkPersonUuid(person.getLinkExternId())
                        .localisation(localisation)
                        .personLocalisation(person.getLocalisation())
                        .primePhoto(person.isExistPrimePhoto())
                        .contactPhoto(con.isContactPhoto())
                        .specify((con.getSpecify() == null) ? transcripter.getSpecify(Relation.OTHER) : transcripter.getSpecify(con.getSpecify()))
                        .preferContactPhoto(con.isPreferContactPhoto())
                        .preferContactEmail(con.isPreferContactEmail())
                        .preferContactPhone(con.isPreferContactPhone())
                        .preferContactBirthday(con.isPreferContactBirthday())
                        .preferContactName(con.isPreferContactName())
                        .lastOnline(person.getLastOnline())
                        .online(person.isOnline())
                        .change(con.isChange())
                        .email((con.getRelation().ordinal() > person.getSecretLevelEmail().ordinal()) ? person.getMainEmail() : null)
                        .phone((con.getRelation().ordinal() > person.getSecretLevelPhone().ordinal()) ? person.getMainPhone() : null)
                        .existLocalisation(con.isExistLocalisation())
                        .emailContact(con.getEmail())
                        .phoneContact(con.getPhone())
                        .name(contactService.transcriptNick(localisation, person.getLocalisation(), person.getNickName()))
                        .birthdayContact(con.getBirthday())
                        .relation(con.getRelation().ordinal())
                        .secretLevelPhone(person.getSecretLevelPhone().ordinal())
                        .secretLevelPhoto(person.getSecretLevelPhoto().ordinal())
                        .secretLevelEmail(person.getSecretLevelEmail().ordinal())
                        .secretLevelBirthday(person.getSecretLevelBirthday().ordinal())
                        .birthday((con.getRelation().ordinal() > person.getSecretLevelBirthday().ordinal()) ? person.getBirthday() : null)
                        .info(con.getInfo())
                        .shortInfo(con.getShortInfo())
                        .nameContact(con.isOrigin() ? con.getName() : contactService.transcriptNick(localisation, person.getLocalisation(), person.getNickName()))
                        .build());
            }
            con.setChange(false);
        }
        if (!listToResetRelation.isEmpty() && !changeContactMap.containsKey(owner.getExternUuid())) {
            changeContactMap.put(owner.getExternUuid(), new Timestamp(System.currentTimeMillis()));
            checkRelation.add(contactService.generateSimpleContactListDto(listToResetRelation, owner.getExternUuid()));
        }
        return contactDtoList;
    }
}

package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.dtos.ContactDto;
import ru.memman.dtos.DirectiveGuards;
import ru.memman.dtos.RecipientDto;
import ru.memman.entity.Contact;
import ru.memman.entity.ContactLocal;
import ru.memman.entity.RealMen;
import ru.memman.enums.*;
import ru.memman.holders.OnlineContactHolder;
import ru.memman.holders.TranscriptHolder;
import ru.memman.repository.ContactRepository;
import ru.memman.repository.RealManRepository;
import ru.memman.transcriters.AbstractTranscripter;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
public class ContactService {
    private final ContactRepository contactRepository;
    private final RealManRepository realManRepository;
    private final OnlineContactHolder onlineContactHolder;
    private final TranscriptHolder transcriptHolder;
    private final LinkedList<List<ContactDto>> checkRelation;
    private final LinkedList<List<DirectiveGuards>> directiveRights;
    private final Map<String, Timestamp> changeContactMap;
    private final Map<String, List<ContactDto>> differedSetMap;

    public ContactService(ContactRepository contactRepository,
                          RealManRepository realManRepository,
                          OnlineContactHolder onlineContactHolder,
                          TranscriptHolder transcriptHolder,
                          LinkedList<List<ContactDto>> checkRelation,
                          LinkedList<List<DirectiveGuards>> directiveRights,
                          Map<String, Timestamp> changeContactMap,
                          Map<String, List<ContactDto>> differedSetMap) {
        this.contactRepository = contactRepository;
        this.realManRepository = realManRepository;
        this.onlineContactHolder = onlineContactHolder;
        this.transcriptHolder = transcriptHolder;
        this.checkRelation = checkRelation;
        this.directiveRights = directiveRights;
        this.changeContactMap = changeContactMap;
        this.differedSetMap = differedSetMap;
    }

    @Transactional(readOnly = true)
    public void addContactsToHolder(RealMen realMen) {
        Set<String> persons = realMen.getContacts().stream().map(Contact::getPersonUuid).collect(Collectors.toSet());
        Set<String> outHolder = new HashSet<>();
        Map<String, Contact> contactMap = new HashMap<>();
        List<Contact> listToResetRelation = new ArrayList<>();
        Set<String> rightAgree = new HashSet<>();
        log.info("будем искать его контакты");

        Set<Contact> contactSet = new HashSet<>(contactRepository.getContactsWithLocalisations(realMen.getContacts()));
        realManRepository.detach(realMen);
        if (!contactSet.isEmpty()) {
            contactSet.forEach(x -> {
                contactRepository.detach(x);
                x.setChange(true);
                log.info("Найден контакт с {}", x.getPersonUuid());
                contactMap.put(x.getPersonUuid(), x);
            });
            Optional<Contact> first = contactSet.stream().findFirst();
            if (first.isPresent() && first.get().getLocalisation() != realMen.getLocalisation())
                covertContact(contactSet, realMen.getLocalisation(), first.get().getLocalisation());
        } else log.info("не юзер, а ноль - ну ноль");
        for (String person : persons) {
            RealMen men = onlineContactHolder.getOnlineManMap().get(person);
            if (men != null) {
                men.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
                assignMenToContact(realMen, men, contactMap.get(men.getExternUuid()));
            } else outHolder.add(person);
        }
        Set<RealMen> personsOutHolder = new HashSet<>();
        if (!outHolder.isEmpty()) personsOutHolder.addAll(realManRepository.getPersonsByUuids(outHolder));
        if (!personsOutHolder.isEmpty()) personsOutHolder.forEach(x -> {
            realManRepository.detach(x);
//            x.setContacts(new HashSet<>());
            onlineContactHolder.getOnlineManMap().put(x.getExternUuid(), x);
            assignMenToContact(realMen, x, contactMap.get(x.getExternUuid()));
            x.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
        });
        log.info("still life");
        contactMap.values().forEach(x -> {
            if ((!Objects.equals(x.getPersonUuid(), realMen.getExternUuid())) && (x.getLastTimeUse() == null || x.getLastTimeUse().before(x.getPerson().getLastUpdate()))) {
                x.setRelation(SecretLevel.OPEN);
                listToResetRelation.add(x);
            } else {
                if (!x.isPreferContact() && x.getPerson().isExistPrimePhoto() && x.getRelation().ordinal() >= x.getPerson().getSecretLevelPhoto().ordinal())
                    rightAgree.add(String.valueOf(SwitchPosition.LITTLE.ordinal()).concat(x.getPerson().getLinkExternId()));
            }
            x.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
        });
        log.info("still life2");
        onlineContactHolder.getOnlineContactsMap().put(realMen.getExternUuid(), contactMap.values());
        if (!listToResetRelation.isEmpty()) {
            Optional<Contact> himself = listToResetRelation.stream().filter(x -> Objects.equals(x.getPersonUuid(), realMen.getExternUuid())).findFirst();
            himself.ifPresent(listToResetRelation::remove);
            if (!listToResetRelation.isEmpty() && !changeContactMap.containsKey(realMen.getExternUuid())) {
                changeContactMap.put(realMen.getExternUuid(), new Timestamp(System.currentTimeMillis()));
                checkRelation.add(generateSimpleContactListDto(listToResetRelation, realMen.getExternUuid()));
            }
        }
        if (!rightAgree.isEmpty()) directiveRights.add(List.of(DirectiveGuards.builder()
                .tokenUser(realMen.getExternUuid())
                .operation(KafkaOperation.ADD)
                .guards(rightAgree).build()));
    }

    private void assignMenToContact(RealMen realMen, RealMen men, Contact contact) {
        contact.setPerson(men);
        if (!contact.isOrigin()) {
            if (men.getLocalisation() == realMen.getLocalisation())
                contact.setName(men.getNickName());
            else
                contact.setName(transcriptHolder.getTranscript(realMen.getLocalisation()).transcritWordToLocalisation(transcriptHolder.getTranscript(men.getLocalisation()).transcritWordFromLocalisation(men.getNickName())));
            contact.setInfo(transcriptHolder.getTranscript(realMen.getLocalisation()).getDefaultInfo());
        }
    }

    private List<ContactDto> generateSimpleContactListDto(List<Contact> contactList, String owner) {
        List<ContactDto> contactDtoList = new ArrayList<>();
        if (contactList.stream().anyMatch(x -> x.getUuid() == null)) throw new RuntimeException("let`s change");
        contactList.forEach(x -> contactDtoList.add(ContactDto.builder()
                .uuid(x.getUuid())
                .ownerId(owner)
                .personUuid(x.getPersonUuid()).build()));
        return contactDtoList;
    }

    private SecretLevel getSecretLevel(int ord) {
        for (SecretLevel secretLevel :
                SecretLevel.values()) {
            if (secretLevel.ordinal() == ord) return secretLevel;
        }
        return SecretLevel.OPEN;
    }

    private Relation getRelation(String name) {
        for (Relation relation :
                Relation.values()) {
            if (relation.name().equals(name)) return relation;
        }
        return Relation.OTHER;
    }

    @Transactional
    public void setContactsRelations(List<ContactDto> contactsDtos) {
        if (contactsDtos.isEmpty()) return;
        if (contactsDtos.stream().anyMatch(x -> x.getUuid() == null)) checkAndCreatNewContacts(contactsDtos);
        else {
            Set<String> rightsAgree = new HashSet<>();
            Set<String> rightsDecline = new HashSet<>();
            Map<String, ContactDto> contactChange = contactsDtos.stream().collect(Collectors.toMap(ContactDto::getPersonUuid, x -> x));
            String owner = contactsDtos.get(0).getOwnerId();
            Timestamp timeChange = changeContactMap.remove(owner);
            if (timeChange != null) {
                List<UUID> contactUuids = contactsDtos.stream().map(ContactDto::getUuid).toList();
                Collection<Contact> contactsInBase = contactRepository.getContacts(contactUuids);
                Collection<Contact> contactsInHolder = onlineContactHolder.getOnlineContactsMap().get(owner);
                contactsInBase.forEach(x -> {
                    ContactDto contactDto = contactChange.get(x.getPersonUuid());
                    x.setLastTimeUse(timeChange);
                    x.setRelation(getSecretLevel(contactDto.getRelation()));
                    x.setSpecify(getRelation(contactDto.getSpecify()));
                });
                if (contactsInHolder != null && !contactsInHolder.isEmpty()) contactsInHolder.forEach(x -> {
                    ContactDto contactDto = contactChange.get(x.getPersonUuid());
                    if (contactDto != null) {
                        x.setLastTimeUse(timeChange);
                        x.setRelation(getSecretLevel(contactDto.getRelation()));
                        x.setSpecify(getRelation(contactDto.getSpecify()));
                        if (x.getPerson().isExistPrimePhoto() && x.getRelation().ordinal() >= x.getPerson().getSecretLevelPhoto().ordinal()) {
                            rightsAgree.add(String.valueOf(SwitchPosition.LITTLE.ordinal()).concat(x.getPerson().getLinkExternId()));
                            x.setChange(true);
                        } else if (x.getPerson().isExistPrimePhoto()) {
                            rightsDecline.add(String.valueOf(SwitchPosition.LITTLE.ordinal()).concat(x.getPerson().getLinkExternId()));
                            x.setChange(true);
                        }
                    }
                });
                contactRepository.updateAll(contactsInBase);
                if (!rightsAgree.isEmpty()) directiveRights.add(List.of(DirectiveGuards.builder()
                        .tokenUser(contactsDtos.get(0).getOwnerId())
                        .operation(KafkaOperation.ADD)
                        .guards(rightsAgree).build()));
                if (!rightsDecline.isEmpty()) directiveRights.add(List.of(DirectiveGuards.builder()
                        .tokenUser(contactsDtos.get(0).getOwnerId())
                        .operation(KafkaOperation.REMOVE)
                        .guards(rightsDecline).build()));
            }
        }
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
            log.info("Contact list is empty");
            return contactDtoList;
        }
        Optional<Contact> first = contacts.stream().findFirst();
        if (first.get().getLocalisation() != owner.getLocalisation())
            covertContact(contacts, owner.getLocalisation(), first.get().getLocalisation());
        AbstractTranscripter transcripter = transcriptHolder.getTranscript(localisation);
        for (Contact con :
                contacts) {
            RealMen person = con.getPerson();
            if (!Objects.equals(con.getPerson().getExternUuid(), ownerId) && (con.getLastTimeUse() == null || con.getLastTimeUse().before(person.getLastUpdate()))) {
                listToResetRelation.add(con);
            }
            con.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
            contactDtoList.add(ContactDto.builder()
                    .personUuid(con.getPersonUuid())
                    .linkPersonUuid(person.getLinkExternId())
                    .localisation(localisation)
                    .personLocalisation(person.getLocalisation())
                    .primePhoto(person.isExistPrimePhoto())
                    .contactPhoto(con.isContactPhoto())
                    .specify((con.getSpecify() == null) ? transcripter.getSpecify(Relation.OTHER) : transcripter.getSpecify(con.getSpecify()))
                    .preferContact(con.isPreferContact())
                    .lastOnline(person.getLastOnline())
                    .online(person.isOnline())
                    .change(con.isChange())
                    .email(person.getEmail())
                    .phone(person.getMainPhone())
                    .relation(con.getRelation().ordinal())
                    .secretLevelPhone(person.getSecretLevelPhone().ordinal())
                    .secretLevelPhoto(person.getSecretLevelPhoto().ordinal())
                    .secretLevelEmail(person.getSecretLevelEmail().ordinal())
                    .info(con.getInfo())
                    .name(con.getName())
                    .build());
            con.setChange(false);
        }
        if (!listToResetRelation.isEmpty() && !changeContactMap.containsKey(owner.getExternUuid())) {
            changeContactMap.put(owner.getExternUuid(), new Timestamp(System.currentTimeMillis()));
            checkRelation.add(generateSimpleContactListDto(listToResetRelation, owner.getExternUuid()));
        }
        return contactDtoList;
    }

    private void covertContact(Collection<Contact> contacts, Localisation ownerLoc, Localisation contactsLoc) {
        AbstractTranscripter transOwner = transcriptHolder.getTranscript(ownerLoc);
        AbstractTranscripter transOld = transcriptHolder.getTranscript(contactsLoc);
        for (Contact con :
                contacts) {
            Optional<ContactLocal> contactLocal = Optional.empty();
            if (con.getLocals() != null && !con.getLocals().isEmpty()) {
                contactLocal = con.getLocals().stream().filter(y -> y.getLocalisation() == ownerLoc).findFirst();
                contactLocal.ifPresent(x -> changeLocalOnMain(con, x));
            } else con.setLocals(new HashSet<>());
            if (contactLocal.isEmpty()) {
                contactLocal = Optional.of(ContactLocal.builder()
                        .name(con.getName())
                        .origin(con.isOrigin())
                        .contact(con)
                        .localisation(contactsLoc)
                        .info(con.getInfo()).build());
                con.setName(transOwner.transcritWordToLocalisation(transOld.transcritWordFromLocalisation(con.getName())));
                con.setInfo(transOwner.getDefaultInfo());
                con.setOrigin(false);
                con.getLocals().add(contactLocal.get());
                con.setLocalisation(ownerLoc);
            }
        }
    }

    private void changeLocalOnMain(Contact contact, ContactLocal contactLocal) {
        String nick = contact.getName();
        String text = contact.getInfo();
        boolean origin = contact.isOrigin();
        Localisation localisation = contact.getLocalisation();
        contact.setName(contactLocal.getName());
        contact.setInfo(contactLocal.getInfo());
        contact.setLocalisation(contactLocal.getLocalisation());
        contact.setOrigin(contactLocal.isOrigin());
        contactLocal.setLocalisation(localisation);
        contactLocal.setName(nick);
        contactLocal.setInfo(text);
        contactLocal.setOrigin(origin);
    }

    @Transactional
    public void checkAndCreatNewContacts(List<ContactDto> contactDtoList) {
        if (contactDtoList.size() > 1) {
            List<String> realMenUuid = contactDtoList.stream().map(ContactDto::getOwnerId).toList();
            boolean select = contactDtoList.stream().anyMatch(x -> x.getRelation() == 1);
            Map<String, RealMen> realMenMap = realManRepository.getRealManWithContactsByExternId(realMenUuid).stream().collect(Collectors.toMap(RealMen::getExternUuid, x -> x));
            Map<String, List<Contact>> freshContactMap = new HashMap<>();
            log.info(realMenUuid.size());
            log.info(realMenMap.keySet().size());
            if (realMenUuid.size() == realMenMap.keySet().size()) {
                List<Contact> newContacts = new LinkedList<>();
                Map<String, List<Contact>> changeMap = new HashMap<>();
                for (RealMen owner :
                        realMenMap.values()) {
                    List<Contact> listToResetRelation = new LinkedList<>();
                    List<Contact> freshContacts = new ArrayList<>();
                    if (owner.getContacts() == null) owner.setContacts(new HashSet<>());
                    for (RealMen person :
                            realMenMap.values()) {
                        if (!Objects.equals(person.getExternUuid(), owner.getExternUuid())) {
                            Optional<Contact> contact = owner.getContacts().stream().filter(x -> Objects.equals(x.getPersonUuid(), person.getExternUuid())).findFirst();
                            if (contact.isEmpty()) {
                                Contact contact1 = creatNewContact(owner, person);
                                newContacts.add(contact1);
                                if (select) {
                                    contact1.setRelation(SecretLevel.OPEN);
                                    contact1.setSpecify(Relation.OTHER);
                                } else listToResetRelation.add(contact1);
                                freshContacts.add(contact1);
                            } else {
                                if (!select) listToResetRelation.add(contact.get());
                            }
                        }
                    }
                    freshContactMap.put(owner.getExternUuid(), freshContacts);
                    changeMap.put(owner.getExternUuid(), listToResetRelation);
                    // the next detach may be not needed
                    if (!listToResetRelation.isEmpty()) contactRepository.detachAll(listToResetRelation);
                    onlineContactHolder.getOnlineManMap().putIfAbsent(owner.getExternUuid(), owner);
                }
                if (!newContacts.isEmpty())
                    contactRepository.persistAll(newContacts);
                realManRepository.flush();
                realManRepository.detachAll(realMenMap.values());
                contactRepository.detachAll(newContacts);
                for (RealMen ownerUuid :
                        realMenMap.values()) {
                    if (!changeMap.get(ownerUuid.getExternUuid()).isEmpty()) {
                        checkRelation.add(generateSimpleContactListDto(changeMap.get(ownerUuid.getExternUuid()), ownerUuid.getExternUuid()));
                        changeContactMap.put(ownerUuid.getExternUuid(), new Timestamp(System.currentTimeMillis()));
                    }
                    RealMen inHolderMen = onlineContactHolder.getOnlineManMap().get(ownerUuid.getExternUuid());
                    if (inHolderMen.isOnline()) {
                        List<Contact> freshContacts = freshContactMap.get(ownerUuid.getExternUuid());
                        for (Contact freshContact :
                                freshContacts) {
                            freshContact.setOwner(inHolderMen);
                            assignMenToContact(inHolderMen, onlineContactHolder.getOnlineManMap().get(freshContact.getPersonUuid()), freshContact);
                        }
                        if (inHolderMen.getContacts() == null) {
                            inHolderMen.setContacts(new HashSet<>());
//                            onlineContactHolder.getOnlineContactsMap().put(ownerUuid.getExternUuid(), inHolderMen.getContacts());
                        }
                        inHolderMen.getContacts().addAll(freshContacts);
                        onlineContactHolder.getOnlineContactsMap().put(ownerUuid.getExternUuid(), inHolderMen.getContacts());
                    }
                    inHolderMen.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
                }
            } else {
                Optional<String> freshLink = realMenUuid.stream().filter(x -> !realMenMap.containsKey(x)).findFirst();
                freshLink.ifPresent(x -> {
                    differedSetMap.put(x, contactDtoList);
                    log.info(x);
                });
            }
        }
    }

    public void editContact(String userUuid, RecipientDto recipientDto) {
    }

    public boolean getAccessContact(String userUuid, String uuid) {
        String personUuid = uuid.substring(1);
        log.info("Получаем добро на little photo персоны {}", personUuid);
        Optional<Contact> contact = onlineContactHolder.getOnlineContactsMap().get(userUuid).stream().filter(x -> Objects.equals(x.getPersonUuid(), personUuid)).findFirst();
        return contact.isPresent() && contact.get().getRelation() != null && contact.get().getRelation().ordinal() >= contact.get().getPerson().getSecretLevelPhoto().ordinal();
    }

    public Contact creatNewContact(RealMen owner, RealMen person) {
        Contact contact = Contact.builder()
                .owner(owner)
                .person(person)
                .personUuid(person.getExternUuid())
                .contactPhoto(false)
                .origin(false)
                .preferContact(false)
                .localisation(owner.getLocalisation())
                .build();
        AbstractTranscripter transcripterOwner = transcriptHolder.getTranscript(owner.getLocalisation());
        AbstractTranscripter transcripterPerson = transcriptHolder.getTranscript(person.getLocalisation());
        contact.setInfo(transcripterOwner.getDefaultInfo());
        if (person.getNickName() == null)
            contact.setName(transcripterOwner.getAbsent());
        else if (person.getLocalisation() == owner.getLocalisation()) contact.setName(person.getNickName());
        else
            contact.setName(transcripterOwner.transcritWordToLocalisation(transcripterPerson.transcritWordFromLocalisation(person.getNickName())));
        if (person.getLocalisation() != owner.getLocalisation()) {
            contact.setLocals(new HashSet<>());
            contact.getLocals().add(ContactLocal.builder()
                    .localisation(person.getLocalisation())
                    .name(person.getNickName())
                    .info(transcripterPerson.getDefaultInfo())
                    .origin(false)
                    .build());
        }
        if (Objects.equals(owner.getExternUuid(), person.getExternUuid())) {
            contact.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
            contact.setRelation(SecretLevel.CONFIDENTIAL);
            contact.setSpecify(Relation.PERSON);
        }
        return contact;
    }

    @Transactional
    public void persistNewContact(Contact contact) {
        contactRepository.persist(contact);
    }
}

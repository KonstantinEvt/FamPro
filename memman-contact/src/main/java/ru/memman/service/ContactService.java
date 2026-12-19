package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.dtos.ContactDto;
import ru.memman.dtos.DirectiveGuards;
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
                if (!x.isPreferContactPhoto() && x.getPerson().isExistPrimePhoto() && x.getRelation().ordinal() >= x.getPerson().getSecretLevelPhoto().ordinal())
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
            contact.setName(transcriptNick(realMen.getLocalisation(), men.getLocalisation(), men.getNickName()));
            contact.setInfo(transcriptHolder.getTranscript(realMen.getLocalisation()).getDefaultInfo());
        }
    }

    public String transcriptNick(Localisation ownerLoc, Localisation personLoc, String nick) {
        if (nick == null) return transcriptHolder.getTranscript(ownerLoc).getAbsent();
        if (ownerLoc == personLoc) return nick;
        if (ownerLoc == Localisation.EN)
            return transcriptHolder.getTranscript(personLoc).transcritWordFromLocalisation(nick);
        if (personLoc == Localisation.EN)
            return transcriptHolder.getTranscript(ownerLoc).transcritWordToLocalisation(nick);
        return transcriptHolder.getTranscript(ownerLoc).transcritWordToLocalisation(transcriptHolder.getTranscript(personLoc).transcritWordFromLocalisation(nick));
    }

    List<ContactDto> generateSimpleContactListDto(List<Contact> contactList, String owner) {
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

    public List<ContactDto> getContactLocals(String ownerId, String externId) {
        Optional<Contact> contact = onlineContactHolder.getOnlineContactsMap().get(ownerId).stream().filter(x -> Objects.equals(x.getPersonUuid(), externId)).findFirst();
        if (contact.isEmpty() || !contact.get().isExistLocalisation()) return new ArrayList<>();
        return contact.get().getLocals().stream().map(x -> ContactDto.builder().name(x.getName()).shortInfo(x.getShortInfo()).info(x.getInfo()).localisation(x.getLocalisation()).build()).toList();
    }



    public void covertContact(Collection<Contact> contacts, Localisation ownerLoc, Localisation contactsLoc) {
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
                        .shortInfo(con.getShortInfo())
                        .info(con.getInfo()).build());
                con.setName(transOwner.transcritWordToLocalisation(transOld.transcritWordFromLocalisation(con.getName())));
                con.setInfo(transOwner.getDefaultInfo());
                con.setShortInfo(transOwner.getDefaultShortInfo());
                con.setOrigin(false);
                con.getLocals().add(contactLocal.get());
                con.setLocalisation(ownerLoc);
            }
        }
    }

    private void changeLocalOnMain(Contact contact, ContactLocal contactLocal) {
        String nick = contact.getName();
        String text = contact.getInfo();
        String shortInfo = contact.getShortInfo();
        boolean origin = contact.isOrigin();
        Localisation localisation = contact.getLocalisation();
        contact.setName(contactLocal.getName());
        contact.setInfo(contactLocal.getInfo());
        contact.setShortInfo(contactLocal.getShortInfo());
        contact.setLocalisation(contactLocal.getLocalisation());
        contact.setOrigin(contactLocal.isOrigin());
        contactLocal.setLocalisation(localisation);
        contactLocal.setName(nick);
        contactLocal.setInfo(text);
        contactLocal.setShortInfo(shortInfo);
        contactLocal.setOrigin(origin);
    }

    @Transactional
    public void checkAndCreatNewContacts(List<ContactDto> contactDtoList) {
        if (contactDtoList.size() > 1) {
            Timestamp now = new Timestamp(System.currentTimeMillis());
            List<String> realMenUuid = contactDtoList.stream().map(ContactDto::getOwnerId).toList();
            boolean select = contactDtoList.stream().anyMatch(x -> x.getRelation() == 1);
            Map<String, RealMen> realMenMap = realManRepository.getRealManWithContactsByExternId(realMenUuid).stream().collect(Collectors.toMap(RealMen::getExternUuid, x -> x));
            Map<String, List<Contact>> freshContactMap = new HashMap<>();
            log.info(realMenUuid.size());
            log.info(realMenMap.keySet().size());
            if (realMenUuid.size() == realMenMap.keySet().size()) {
                List<Contact> newContacts = new LinkedList<>();
                List<Contact> updateContacts = new LinkedList<>();
                Map<String, List<Contact>> changeMap = new HashMap<>();
                Map<String, RealMen> holderMenMap = onlineContactHolder.getOnlineManMap();
                Map<String, RealMen> onlineMan = new HashMap<>();
                for (RealMen owner :
                        realMenMap.values()) {
                    RealMen inHolderMen = holderMenMap.get(owner.getExternUuid());
                    owner.setLastUpdate(now);
                    if (inHolderMen != null) inHolderMen.setLastUpdate(now);
                    boolean online = inHolderMen != null && inHolderMen.isOnline();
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
                                } else if (online) listToResetRelation.add(contact1);
                                if (online) freshContacts.add(contact1);
                            } else {
                                if (select && contact.get().isDeleted()) {
                                    contact.get().setDeleted(false);
                                    updateContacts.add(contact.get());
                                }
                                if (online && !contact.get().isDeleted()) {
                                    freshContacts.add(contact.get());
                                    listToResetRelation.add(contact.get());
                                }
                            }
                        }
                    }
                    if (online) {
                        onlineMan.put(owner.getExternUuid(), owner);
                        freshContactMap.put(owner.getExternUuid(), freshContacts);
                        changeMap.put(owner.getExternUuid(), listToResetRelation);
                    }
                    // the next detach may be not needed
                    if (!listToResetRelation.isEmpty()) contactRepository.detachAll(listToResetRelation);
                    holderMenMap.putIfAbsent(owner.getExternUuid(), owner);
                }
                if (!newContacts.isEmpty())
                    contactRepository.persistAll(newContacts);
                if (!updateContacts.isEmpty())
                    contactRepository.updateAll(updateContacts);
                realManRepository.flush();
                realManRepository.detachAll(realMenMap.values());
                contactRepository.detachAll(newContacts);
                contactRepository.detachAll(updateContacts);
                for (String ownerUuid :
                        realMenUuid) {
                    if (changeMap.get(ownerUuid)!=null&&!changeMap.get(ownerUuid).isEmpty()) {
                        checkRelation.add(generateSimpleContactListDto(changeMap.get(ownerUuid), ownerUuid));
                        changeContactMap.put(ownerUuid, now);
                        RealMen inHolderMen = onlineMan.get(ownerUuid);
                        if (inHolderMen != null && inHolderMen.isOnline()) {
                            List<Contact> freshContacts = freshContactMap.get(ownerUuid);
                            for (Contact freshContact :
                                    freshContacts) {
                                freshContact.setOwner(inHolderMen);
                                assignMenToContact(inHolderMen, holderMenMap.get(freshContact.getPersonUuid()), freshContact);
                            }
                            if (inHolderMen.getContacts() == null) {
                                inHolderMen.setContacts(new HashSet<>());
//                            onlineContactHolder.getOnlineContactsMap().put(ownerUuid.getExternUuid(), inHolderMen.getContacts());
                            }
                            inHolderMen.getContacts().addAll(freshContacts);
                            onlineContactHolder.getOnlineContactsMap().put(ownerUuid, inHolderMen.getContacts());
                        }
                    }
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

    @Transactional
    public void removeContact(String userUuid, ContactDto contactDto) {
        if (Objects.equals(userUuid, contactDto.getPersonUuid())) {
            Optional<Contact> contact = contactRepository.getContact(contactDto.getUuid());
            onlineContactHolder.getOnlineContactsMap().get(userUuid).stream().filter(x -> Objects.equals(x.getPersonUuid(), userUuid)).forEach(x -> x.setDeleted(true));
            contact.ifPresent(x -> x.setDeleted(true));
        } else {
            List<String> rmUuids = List.of(userUuid, contactDto.getPersonUuid());
            List<RealMen> contactMembers = realManRepository.getRealManWithContactsByExternId(rmUuids);
            List<Contact> contacts = contactMembers.stream().flatMap(x -> x.getContacts().stream()).filter(x -> x.getSpecify().ordinal() != 0 && rmUuids.contains(x.getPersonUuid())).toList();
            if (!contacts.isEmpty())
                if (contacts.get(0).getRelation().ordinal() > 1) contacts.forEach(x -> x.setDeleted(true));
                else contactRepository.removeAll(contacts);
            Collection<Contact> cons = onlineContactHolder.getOnlineContactsMap().get(userUuid);
            if (cons != null)
                cons.stream().filter(x -> (Objects.equals(x.getPersonUuid(), contactDto.getPersonUuid()))).forEach(x -> x.setDeleted(true));
            Collection<Contact> cons1 = onlineContactHolder.getOnlineContactsMap().get(contactDto.getPersonUuid());
            if (cons1 != null)
                cons1.stream().filter(x -> (Objects.equals(x.getPersonUuid(), userUuid))).forEach(x -> x.setDeleted(true));
        }
    }

    @Transactional
    public void editContact(String userUuid, List<ContactDto> contactDtoList) {
        ContactDto contactDto = contactDtoList.stream().filter(ContactDto::isChange).findFirst().orElseThrow(() -> new RuntimeException("main content for edit contact not found"));
        Collection<Contact> contacts = onlineContactHolder.getOnlineContactsMap().get(userUuid);
        Optional<Contact> contact = contacts.stream().filter(x -> Objects.equals(x.getUuid(), contactDto.getUuid())).findFirst();
        if (contact.isEmpty()) return;
        Optional<Contact> inBaseContact = contactRepository.getContactWithLocalisations(contactDto.getUuid());
        if (inBaseContact.isEmpty()) throw new RuntimeException("contact in base not found");
        if (contactDto.getLocalisation() != contact.get().getLocalisation()) {
            covertContact(contacts, contactDto.getLocalisation(), contact.get().getLocalisation());
            onlineContactHolder.getOnlineManMap().get(userUuid).setLocalisation(contactDto.getLocalisation());
            RealMen realMenRenew = realManRepository.getRealManByExternId(userUuid).orElseThrow(() -> new RuntimeException("User in base must be has"));
            realMenRenew.setLocalisation(contactDto.getLocalisation());
            realManRepository.update(realMenRenew);
        }
        changeContactByDto(contact.get(), contactDto);
        changeContactTextsByDto(contact.get(), contactDto);
        contactDtoList.remove(contactDto);
        List<ContactLocal> removeList = new ArrayList<>();
        if (contact.get().getLocals() != null) for (ContactLocal local :
                contact.get().getLocals()) {
            boolean remove = true;
            for (ContactDto dto :
                    contactDtoList) {
                if (dto.getLocalisation() == local.getLocalisation()) {
                    remove = false;
                    break;
                }
            }
            if (remove) removeList.add(local);
        }
        List<ContactLocal> removeLocals = new ArrayList<>();
        if (!removeList.isEmpty()) {
            log.warn("removing");
            removeList.forEach(x -> {
                contact.get().getLocals().remove(x);
                log.warn("loc {}", x.getLocalisation());
                if (inBaseContact.get().getLocals() != null) {
                    Optional<ContactLocal> removeBase = inBaseContact.get().getLocals().stream().filter(y -> y.getLocalisation() == x.getLocalisation()).findFirst();
                    removeBase.ifPresent(z -> {
                        inBaseContact.get().getLocals().remove(z);
                        removeLocals.add(z);
                    });
                }
            });
        }
        if (!removeLocals.isEmpty()) contactRepository.removeLocalsAll(removeLocals);
        Set<ContactLocal> newLocals = new HashSet<>();
        if (!contactDtoList.isEmpty()) {
            if (contact.get().getLocals() == null) contact.get().setLocals(new HashSet<>());
            for (ContactDto dto :
                    contactDtoList) {
                Optional<ContactLocal> contactLocal = Optional.empty();
                if (!contact.get().getLocals().isEmpty()) {
                    contactLocal = contact.get().getLocals().stream().filter(x -> x.getLocalisation() == dto.getLocalisation()).findFirst();
                }
                if (contactLocal.isPresent()) changeLocal(contactLocal.get(), dto);
                else {
                    contact.get().setExistLocalisation(true);
                    contactLocal = Optional.of(ContactLocal.builder()
                            .name(dto.getName())
                            .info(dto.getInfo())
                            .shortInfo(dto.getShortInfo())
                            .localisation(dto.getLocalisation())
                            .origin(true).build());
                    contact.get().getLocals().add(contactLocal.get());
                    newLocals.add(contactLocal.get());
                }
            }
        }
        changeContactByDto(inBaseContact.get(), contactDto);
        if (contactDto.getLocalisation() == inBaseContact.get().getLocalisation()) {
            changeContactTextsByDto(inBaseContact.get(), contactDto);
            if (!contactDtoList.isEmpty()) {
                inBaseContact.get().setExistLocalisation(true);
                if (inBaseContact.get().getLocals() == null) inBaseContact.get().setLocals(new HashSet<>());
                else {
                    for (ContactLocal local :
                            inBaseContact.get().getLocals()) {
                        Optional<ContactDto> contactLocalDto = contactDtoList.stream().filter(y -> y.getLocalisation() == local.getLocalisation()).findFirst();
                        contactLocalDto.ifPresent(y -> changeLocal(local, y));
                    }
                }
                if (!newLocals.isEmpty()) {
                    inBaseContact.get().getLocals().addAll(newLocals);
                    inBaseContact.get().getLocals().forEach(y -> y.setContact(inBaseContact.get()));
                }
            }
        } else {
            inBaseContact.get().setExistLocalisation(true);
            contact.get().setExistLocalisation(true);
            if (!contactDtoList.isEmpty()) {
                Optional<ContactDto> mainLocal = contactDtoList.stream().filter(x -> x.getLocalisation() == inBaseContact.get().getLocalisation()).findFirst();
                if (mainLocal.isPresent()) {
                    changeContactTextsByDto(inBaseContact.get(), mainLocal.get());
                    contactDtoList.remove(mainLocal.get());
                }
            }
            boolean noMain = true;
            if (inBaseContact.get().getLocals() == null) inBaseContact.get().setLocals(new HashSet<>());
            else {
                for (ContactLocal local :
                        inBaseContact.get().getLocals()) {
                    if (local.getLocalisation() == contactDto.getLocalisation()) {
                        changeLocal(local, contactDto);
                        noMain = false;
                    } else if (!contactDtoList.isEmpty()) {
                        Optional<ContactDto> contactLocal = contactDtoList.stream().filter(y -> y.getLocalisation() == local.getLocalisation()).findFirst();
                        contactLocal.ifPresent(y -> {
                            changeLocal(local, y);
                            contactDtoList.remove(y);
                        });
                    }
                }
            }
            if (noMain) contactDtoList.add(contactDto);
            if (!contactDtoList.isEmpty()) {
                contactDtoList.forEach(dto -> inBaseContact.get().getLocals().add(ContactLocal.builder()
                        .name(dto.getName())
                        .info(dto.getInfo())
                        .shortInfo(dto.getShortInfo())
                        .localisation(dto.getLocalisation())
                        .contact(inBaseContact.get())
                        .origin(true).build()));
            }
        }
        if (inBaseContact.get().getLocals().isEmpty()) inBaseContact.get().setExistLocalisation(false);
        if (contact.get().getLocals().isEmpty()) contact.get().setExistLocalisation(false);
        contactRepository.update(inBaseContact.get());
    }

    private void changeLocal(ContactLocal local, ContactDto dto) {
        boolean change = false;
        if (!Objects.equals(local.getName(), dto.getName())) {
            local.setName(dto.getName());
            change = true;
        }
        if (!Objects.equals(local.getInfo(), dto.getInfo())) {
            local.setInfo(dto.getInfo());
            change = true;
        }
        if (!Objects.equals(local.getShortInfo(), dto.getShortInfo())) {
            local.setShortInfo(dto.getShortInfo());
            change = true;
        }
        if (change) local.setOrigin(true);
    }

    private void changeContactByDto(Contact x, ContactDto contactDto) {
        x.setLastTimeUse(new Timestamp(System.currentTimeMillis()));
        x.setOrigin(true);
        x.setBirthday(contactDto.getBirthday());
        x.setEmail(contactDto.getEmail());
        x.setPhone(contactDto.getPhone());
        x.setExistLocalisation(contactDto.isExistLocalisation());
        x.setPreferContactPhoto(contactDto.isPreferContactPhoto());
        x.setPreferContactPhone(contactDto.isPreferContactPhone());
        x.setPreferContactEmail(contactDto.isPreferContactEmail());
        x.setPreferContactName(contactDto.isPreferContactName());
        x.setPreferContactBirthday(contactDto.isPreferContactBirthday());
        x.setContactPhoto(contactDto.isContactPhoto());
        x.setChange(true);
    }

    private void changeContactTextsByDto(Contact x, ContactDto contactDto) {
        x.setName((contactDto.getName()));
        x.setShortInfo(contactDto.getShortInfo());
        x.setInfo(contactDto.getInfo());
        x.setLocalisation(contactDto.getLocalisation());
        x.setOrigin(true);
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
                .preferContactPhoto(false)
                .preferContactEmail(false)
                .preferContactPhone(false)
                .localisation(owner.getLocalisation())
                .build();
        AbstractTranscripter transcripterOwner = transcriptHolder.getTranscript(owner.getLocalisation());
        AbstractTranscripter transcripterPerson = transcriptHolder.getTranscript(person.getLocalisation());
        contact.setInfo(transcripterOwner.getDefaultInfo());
        contact.setShortInfo(transcripterOwner.getDefaultShortInfo());
        contact.setName(transcriptNick(owner.getLocalisation(), person.getLocalisation(), person.getNickName()));
        if (person.getLocalisation() != owner.getLocalisation()) {
            contact.setLocals(new HashSet<>());
            contact.setExistLocalisation(true);
            contact.getLocals().add(ContactLocal.builder()
                    .localisation(person.getLocalisation())
                    .name(person.getNickName())
                    .contact(contact)
                    .info(transcripterPerson.getDefaultInfo())
                    .shortInfo(transcripterPerson.getDefaultShortInfo())
                    .origin(true)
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
//
//    public void setUpdateTime(List<ContactDto> list) {
//        Map<String, Timestamp> updateMap = list.stream().collect(Collectors.toMap(ContactDto::getOwnerId, ContactDto::getLastOnline));
//        List<RealMen> persons = realManRepository.getPersonsByUuids(updateMap.keySet());
//        Map<String, RealMen> holder = onlineContactHolder.getOnlineManMap();
//        for (RealMen realMen : persons) {
//            realMen.setLastUpdate(updateMap.get(realMen.getExternUuid()));
//            RealMen change = holder.get(realMen.getExternUuid());
//            if (change != null) change.setLastUpdate(realMen.getLastUpdate());
//        }
//        realManRepository.updateAll(persons);
//    }
}
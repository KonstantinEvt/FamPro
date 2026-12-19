package ru.memman.service;


import ru.memman.dtos.ContactDto;
import ru.memman.dtos.FamilyDirective;
import ru.memman.dtos.FamilyMemberDto;
import ru.memman.dtos.TokenUser;
import ru.memman.entity.*;
import ru.memman.enums.*;
import ru.memman.repository.FamilyRepo;
import ru.memman.repository.FamilyRepository;
import ru.memman.repository.GuardRepository;
import ru.memman.repository.MemberRepository;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service

@Log4j2
public class FacadeService implements SimpleFamilyService {
    private final FamilyRepo familyRepo;
    private final MemberService memberService;
    private final GuardService guardService;
    private final FamilyServiceImp familyService;
    private final DirectiveService directiveService;
    private final MemberRepository memberRepository;
    private final FamilyRepository familyRepository;
    private final GuardRepository guardRepository;
    private final SendAndFormService sendAndFormService;
    private final FamilyMemberLinkService familyMemberLinkService;

    public FacadeService(FamilyRepo familyRepo,
                         MemberService memberService,
                         GuardService guardService,
                         FamilyServiceImp familyService,
                         DirectiveService directiveService,
                         MemberRepository memberRepository,
                         FamilyRepository familyRepository,
                         GuardRepository guardRepository, SendAndFormService sendAndFormService,
                         FamilyMemberLinkService familyMemberLinkService) {
        this.familyRepo = familyRepo;
        this.memberService = memberService;
        this.guardService = guardService;
        this.familyService = familyService;
        this.directiveService = directiveService;
        this.memberRepository = memberRepository;
        this.familyRepository = familyRepository;
        this.guardRepository = guardRepository;
        this.sendAndFormService = sendAndFormService;
        this.familyMemberLinkService = familyMemberLinkService;
    }

    @Transactional
    public void checkFamilyDirectives(LinkedList<FamilyDirective> directiveLinkedList) {
        FamilyDirective mainDirective = directiveLinkedList.pollLast();
        if (mainDirective == null || mainDirective.getFamilyMemberDto() == null)
            throw new RuntimeException("Directive is corrupt");
        Set<UUID> updateGuardsUuids = new HashSet<>();
        Set<UUID> beforeGuardsUuids = new HashSet<>();
        ShortFamilyMember mainMember;
        FamilyMemberDto mainDto = mainDirective.getFamilyMemberDto();
        Localisation localisation = (mainDto.getLocalisation() == null) ? Localisation.RU : mainDto.getLocalisation();
        if (mainDirective.getOperation() != KafkaOperation.ADD)
            mainMember = memberService.findMemberWithPrimeFamily(UUID.fromString(mainDirective.getPerson())).orElseThrow(() -> new RuntimeException("Person not found"));
        else mainMember = memberService.addFamilyMember(mainDto);
        Family primeFamily;
        UUID possibleId;
        Optional<Family> possiblePrime;
        Changing changing = new Changing();
        Optional<Guard> guardFromDirective = guardRepository.findGuardWithLinkingPerson(mainDirective.getTokenUser());
        log.info("finding guard is exist: {}", guardFromDirective.isPresent() ? guardFromDirective.get().getTokenUser() : "not linking user");
        UserRole role = UserRole.SIMPLE_USER;
        if (guardFromDirective.isEmpty()
                && mainMember.getCreator() != null
                && !mainMember.getCreator().isBlank()
                && Objects.equals(mainMember.getCreator(), mainDirective.getTokenUser()))
            guardFromDirective = Optional.of(Guard.builder().id(null).tokenUser(mainMember.getCreator()).linkedPerson(mainMember).localisation(Localisation.RU).build());
        else if (guardFromDirective.isPresent()) role = guardFromDirective.get().getUserRole();
        Set<Family> familyToRemove = new HashSet<>();
        Set<ShortFamilyMember> ancestors;
        Set<ShortFamilyMember> potentialBloodBrothers;
        Set<Family> childFamilies = new HashSet<>();
        List<DeferredDirective> directiveList = new ArrayList<>();
        Set<String> tempModerate = new HashSet<>();
        CheckStatus tempChecked = CheckStatus.MODERATE;
        boolean primeFamilySetup = false;

        if (mainDirective.getOperation() == KafkaOperation.RENAME) {
            log.info("changing member with uuid: {}", mainMember.getUuid().toString());
            if (mainMember.getCheckStatus() == CheckStatus.MODERATE
                    && role != UserRole.ADMIN && role != UserRole.MANAGER) {
                log.warn("Попытка изменения человека находящимся под голосованием или модерацией");
                sendAndFormService.sendAttentionToUser(mainDirective.getTokenUser(), mainMember.getFullName(), null, Attention.MODERATE, localisation);
// тут нужен откат в storage модуль и смена статуса там на Moderate
                return;
            }
            primeFamily = mainMember.getFamilyWhereChild();
            log.info("ID prime family: {}", primeFamily.getId());
            Set<ShortFamilyMember> topAncestors;
            if (mainMember.getTopAncestors() == null || mainMember.getTopAncestors().isBlank()) {
                topAncestors = new HashSet<>();
                topAncestors.add(mainMember);
                ancestors = new HashSet<>();
                ancestors.add(mainMember);
            } else {
                ancestors = memberService.getAllAncestors(mainMember);
                topAncestors = ancestors.stream().filter(x -> x.getAncestors() == null || x.getAncestors().isBlank()).collect(Collectors.toSet());
            }
            beforeGuardsUuids.addAll(memberService.getGeneticTreeGuards(topAncestors, true));
            if (role == UserRole.ADMIN || role == UserRole.MANAGER
                    || memberService.checkThemeSecretForSecretLevel(mainMember.getSecretLevelEdit(), mainMember, guardFromDirective, beforeGuardsUuids)) {
                changing.setChangeIsPresent(true);
                changing.setChangingMain(!Objects.equals(mainMember.getUuid(), mainDto.getUuid()));
                changing.setChangingFather(getChangingStatus(mainDto.getFatherInfo(), mainMember.getFatherInfo()));
                changing.setChangingMother(getChangingStatus(mainDto.getMotherInfo(), mainMember.getMotherInfo()));
                memberService.editFamilyMember(mainDto, mainMember);
                if (primeFamily.getChildren().size() == 1) changing.setOneChildInFamily(true);
                log.info("CHANGING_STATUS_1: {}", changing);

                if (changing.getChangingFather().ordinal() > 4 || changing.getChangingMother().ordinal() > 4) {
                    if (role == UserRole.ADMIN || role == UserRole.MANAGER
                            || memberService.checkThemeSecretForSecretLevel(mainMember.getSecretLevelRemove(), mainMember, guardFromDirective, beforeGuardsUuids)) {
                        primeFamily = familyService.changeFamilyByRemoveParentLink(changing, primeFamily, mainMember, mainDto);
                    } else throw new RuntimeException("Haven't rights to change/remove parents");
//                        тут нужен откат в модуль Storage
                }
                if ((changing.getChangingMother().ordinal() < 4 && changing.getChangingFather().ordinal() < 2) ||
                        (changing.getChangingMother().ordinal() < 2 && changing.getChangingFather().ordinal() < 4) ||
                        (changing.getChangingMother().ordinal() == 2 && changing.getChangingFather().ordinal() == 2)) {

                    primeFamilySetup = true;
                    log.info("member {} is success updated", mainMember.getUuid().toString());
                }
                if (changing.isChangingMain()) {
                    memberService.changeUuidInBloodTree(UUID.fromString(mainDirective.getPerson()), mainMember, ancestors);
                    familyMemberLinkService.changeFamilyMemberLinksByChangeMemberUuid(familyMemberLinkService.getAllMemberLinksByMemberUuid(UUID.fromString(mainDirective.getPerson())), mainMember);
                }
                log.info("CHANGING_STATUS_2: {}", changing);
                if (!primeFamilySetup && changing.getChangingFather().ordinal() > 1 && changing.getChangingMother().ordinal() > 1) {
                    possibleId = UUID.nameUUIDFromBytes(mainDto.getFatherInfo().concat(mainDto.getMotherInfo()).getBytes());
                    possiblePrime = familyRepository.findFamilyWithChildrenByUUID(possibleId);
                    if (possiblePrime.isPresent()) {
                        log.info("new prime family is found");
                        potentialBloodBrothers = possiblePrime.get().getChildren();
                        boolean mayBeParents = false;
                        if (role == UserRole.VIP || role == UserRole.LINKED_USER) {
                            UUID linkUser = guardFromDirective.get().getLinkedPerson().getUuid();
                            mayBeParents = potentialBloodBrothers.stream()
                                    .anyMatch(x -> (x.getFatherUuid() != null && Objects.equals(x.getFatherUuid(), linkUser))
                                            || (x.getMotherUuid() != null && Objects.equals(x.getMotherUuid(), linkUser)));
                        }
                        if (role == UserRole.ADMIN || role == UserRole.MANAGER || mayBeParents || checkFamilyForGuard(changing, possiblePrime.get(), guardFromDirective, potentialBloodBrothers)) {
                            log.info("ID donor: {}", primeFamily.getId());
                            log.info("ID found: {}", possiblePrime.get().getId());
                            familyService.mergeFamilies(primeFamily, possiblePrime.get(), FamilyLevel.PRIMARY);
                            log.info("family merged");
                            mainMember.setFamilyWhereChild(possiblePrime.get());
                            if (mainMember.getActiveFamily() != null && Objects.equals(mainMember.getActiveFamily().getId(), primeFamily.getId()))
                                mainMember.setActiveFamily(possiblePrime.get());
                            if (mainMember.getLogicPrimary() != null && Objects.equals(mainMember.getLogicPrimary().getId(), primeFamily.getId()))
                                mainMember.setLogicPrimary(possiblePrime.get());
                            possiblePrime.get().getChildren().add(mainMember);
                            memberService.updateMember(mainMember);
                            familyToRemove.add(primeFamily);
                            changing.setOneChildInFamily(false);
                            if (changing.getChangingMother().ordinal() == 3 && changing.getChangingFather().ordinal() == 3) {
                                possiblePrime.get().getChildren().stream()
                                        .filter(x -> !Objects.equals(x.getUuid(), mainMember.getUuid()))
                                        .forEach(x -> updateGuardsUuids.addAll(memberService.getGeneticTreeGuards(Set.of(x), false)));
                            }
                        } else {
                            for (ShortFamilyMember brother :
                                    potentialBloodBrothers)
                                if (brother.getCheckStatus() != CheckStatus.MODERATE) {
                                    tempModerate.add(brother.getUuid().toString());
                                    brother.setCheckStatus(CheckStatus.MODERATE);
                                }
                            if (changing.getChangingMother().ordinal() > 2)
                                memberService.clearParentInfo(mainMember, SwitchPosition.MOTHER);
                            if (changing.getChangingFather().ordinal() > 2)
                                memberService.clearParentInfo(mainMember, SwitchPosition.FATHER);
                            Set<DirectiveMember> directiveMembers = potentialBloodBrothers.stream().map(x -> DirectiveMember.builder().directiveMember(x).build()).collect(Collectors.toSet());
                            directiveList.add(DeferredDirective
                                    .builder()
                                    .created(new Timestamp(System.currentTimeMillis()))
                                    .directiveMember(mainMember)
                                    .directiveMembers(directiveMembers)
                                    .info(mainDto.getFatherInfo().concat("!").concat(mainDto.getMotherInfo()))
                                    .tokenUser(mainDirective.getTokenUser())
                                    .localisation(localisation)
                                    .switchPosition(SwitchPosition.MAIN)
                                    .build());
                        }
                    } else {
                        log.info("family for merging is not found");
                        familyService.changeMainFamilyIdentification(primeFamily, possibleId, mainMember);
                    }
                } else {
                    if (!Objects.equals(primeFamily.getBirthday().toLocalDate(), mainMember.getBirthday().toLocalDate()))
                        familyService.setAutoFamilyBirthday(primeFamily);
                }
            } else {
                log.warn("Попытка изменения человека под защитой");
                sendAndFormService.sendAttentionToUser(mainDirective.getTokenUser(), mainMember.getFullName(), null, Attention.RIGHTS, localisation);
// тут нужен откат в storage модуль (и смена статуса?)
                return;
            }
            tempChecked = mainMember.getCheckStatus();
            mainMember.setCheckStatus(CheckStatus.MODERATE);
        }
        if (mainDirective.getOperation() == KafkaOperation.ADD) {
            if (!changing.isChangeIsPresent()) {
                changing.setChangeIsPresent(true);
                changing.setChangingMain(true);
                changing.setChangingFather(getChangingStatus(mainDto.getFatherInfo(), mainMember.getFatherInfo()));
                changing.setChangingMother(getChangingStatus(mainDto.getMotherInfo(), mainMember.getMotherInfo()));
                changing.setOneChildInFamily(true);
                mainMember.setCheckStatus(CheckStatus.MODERATE);
                tempChecked = CheckStatus.UNCHECKED;
                if (changing.getChangingFather().ordinal() < 2 || changing.getChangingMother().ordinal() < 2) {
                    primeFamily = familyService.creatFreeFamily(mainDto.getFatherInfo(), mainDto.getMotherInfo(), mainDto.getUuid(), mainDto.getBirthday());
//                    mainMember.setFamilyWhereChild(primeFamily);
//                    primeFamily.getChildren().add(mainMember);
                    familyService.addPersonToFamily(primeFamily, mainMember, RoleInFamily.CHILD, FamilyLevel.PRIMARY);
                    familyMemberLinkService.createFamilyLink(mainMember, primeFamily, RoleInFamily.CHILD, mainMember.getUuid(), null);
                    memberService.updateMember(mainMember);
                } else {
                    possibleId = UUID.nameUUIDFromBytes(mainDto.getFatherInfo().concat(mainDto.getMotherInfo()).getBytes());
                    possiblePrime = familyRepository.findFamilyWithChildrenByUUID(possibleId);
                    if (possiblePrime.isPresent()) {
                        log.info("prime family is found");
                        potentialBloodBrothers = possiblePrime.get().getChildren();
                        boolean mayBeParents = false;
                        if (role == UserRole.VIP || role == UserRole.LINKED_USER) {
                            UUID linkUser = guardFromDirective.get().getLinkedPerson().getUuid();
                            mayBeParents = potentialBloodBrothers.stream()
                                    .anyMatch(x -> (x.getFatherUuid() != null && Objects.equals(x.getFatherUuid(), linkUser))
                                            || (x.getMotherUuid() != null && Objects.equals(x.getMotherUuid(), linkUser)));
                        }
                        if (role == UserRole.ADMIN || role == UserRole.MANAGER || mayBeParents || checkFamilyForGuard(changing, possiblePrime.get(), guardFromDirective, potentialBloodBrothers)) {
                            log.info("check successful happened");
//                            mainMember.setFamilyWhereChild(possiblePrime.get());
                            primeFamily = possiblePrime.get();
//                            primeFamily = mainMember.getFamilyWhereChild();
//                            primeFamily.getChildren().add(mainMember);
                            familyService.addPersonToFamily(possiblePrime.get(), mainMember, RoleInFamily.CHILD, FamilyLevel.PRIMARY);
                            familyMemberLinkService.createFamilyLink(mainMember, possiblePrime.get(), RoleInFamily.CHILD, mainMember.getUuid(), null);
                            changing.setOneChildInFamily(false);
                            if (changing.getChangingMother().ordinal() == 3 && changing.getChangingFather().ordinal() == 3) {
                                possiblePrime.get().getChildren()
                                        .forEach(x -> updateGuardsUuids.addAll(memberService.getGeneticTreeGuards(Set.of(x), false)));
                            }
                        } else {
                            for (ShortFamilyMember brother :
                                    potentialBloodBrothers)
                                if (brother.getCheckStatus() != CheckStatus.MODERATE) {
                                    tempModerate.add(brother.getUuid().toString());
                                    brother.setCheckStatus(CheckStatus.MODERATE);
                                }
                            if (changing.getChangingMother().ordinal() > 2)
                                memberService.clearParentInfo(mainMember, SwitchPosition.MOTHER);
                            if (changing.getChangingFather().ordinal() > 2)
                                memberService.clearParentInfo(mainMember, SwitchPosition.FATHER);
                            primeFamily = familyService.creatFreeFamily(mainMember.getFatherInfo(), mainMember.getMotherInfo(), mainDto.getUuid(), mainDto.getBirthday());
//                            mainMember.setFamilyWhereChild(primeFamily);
//                            primeFamily.getChildren().add(mainMember);
                            // выяснить нужен ли апдейт
                            memberService.updateMember(mainMember);
                            familyService.addPersonToFamily(primeFamily, mainMember, RoleInFamily.CHILD, FamilyLevel.PRIMARY);
                            familyMemberLinkService.createFamilyLink(mainMember, primeFamily, RoleInFamily.CHILD, mainMember.getUuid(), null);
                            Set<DirectiveMember> directiveMembers = potentialBloodBrothers.stream().map(x -> DirectiveMember.builder().directiveMember(x).build()).collect(Collectors.toSet());
                            directiveList.add(DeferredDirective
                                    .builder()
                                    .created(new Timestamp(System.currentTimeMillis()))
                                    .directiveMember(mainMember)
                                    .directiveMembers(directiveMembers)
                                    .info(mainDto.getFatherInfo().concat("!").concat(mainDto.getMotherInfo()))
                                    .tokenUser(mainDirective.getTokenUser())
                                    .localisation(localisation)
                                    .switchPosition(SwitchPosition.MAIN)
                                    .build());
                        }
                    } else {
                        log.info("family for merging is not found");
                        primeFamily = familyService.creatFreeFamily(mainDto.getFatherInfo(), mainDto.getMotherInfo(), possibleId, mainDto.getBirthday());
//                        mainMember.setFamilyWhereChild(primeFamily);
//                        primeFamily.getChildren().add(mainMember);
                        familyService.addPersonToFamily(primeFamily, mainMember, RoleInFamily.CHILD, FamilyLevel.PRIMARY);
                        familyMemberLinkService.createFamilyLink(mainMember, primeFamily, RoleInFamily.CHILD, mainMember.getUuid(), null);
                    }
                }
//                mainMember.setActiveFamily(primeFamily);
            }
        }
        log.info("tyt1001");
        if (mainDirective.getOperation() == KafkaOperation.REMOVE) {
// блок про удаление перса
            log.warn("remove block is absent");
        }
        System.out.println(mainMember.getCheckStatus());
        mainMember.setLastUpdate(new Timestamp(System.currentTimeMillis()));
        memberService.updateMember(mainMember);
        primeFamily = mainMember.getFamilyWhereChild();
        if (primeFamily == null) throw new RuntimeException("prime family is absent, but can be");

        while (!directiveLinkedList.isEmpty()) {
            FamilyDirective processDirective = directiveLinkedList.pollLast();
            if (processDirective == null) throw new RuntimeException("corrupt directive");
            else log.info("process {} directive", processDirective.getSwitchPosition().getCommit());

            ShortFamilyMember member;
            try {
                member = memberRepository.findMemberWithPrimeFamily(processDirective.getFamilyMemberDto().getUuid()).orElseThrow(() -> new RuntimeException("member of this directive absent"));
            } catch (RuntimeException e) {
                log.warn(e.getMessage());
                continue;
            }
            Family family = member.getFamilyWhereChild();
            Set<ShortFamilyMember> memberTopAncestors = memberService.getAllTopAncestors(member);
            Set<UUID> memberGeneticTreeGuard = memberService.getGeneticTreeGuards(memberTopAncestors, true);
            boolean existBloodBrother = !childFamilies.isEmpty() && childFamilies.contains(family);
            if (role == UserRole.ADMIN || role == UserRole.MANAGER || Objects.equals(member.getCreator(), mainDirective.getTokenUser()) ||
                    memberService.checkThemeSecretForSecretLevel(member.getSecretLevelEdit(), member, guardFromDirective, memberGeneticTreeGuard)) {
                log.info("check successful happened");
                switch (processDirective.getSwitchPosition()) {
                    case CHILD -> {
                        if (!existBloodBrother) {
                            childFamilies.add(family);
                            if (mainMember.getSex() == Sex.MALE) {
                                family.setHusbandInfo(mainMember.getFullName());
                                family.setHusband(mainMember);
                            } else {
                                family.setWifeInfo(mainMember.getFullName());
                                family.setWife(mainMember);
                            }
                            if (family.getHusbandInfo() != null && family.getWifeInfo() != null && (family.getHusbandInfo().charAt(0) != '(' || family.getHusbandInfo().charAt(1) == 'A')
                                    && (family.getWifeInfo().charAt(0) != '(' || family.getWifeInfo().charAt(1) == 'A'))
                                family.setUuid(UUID.nameUUIDFromBytes(family.getHusbandInfo().concat(family.getWifeInfo()).getBytes()));
                            for (Family fam :
                                    childFamilies) {
                                if (fam.getUuid().equals(family.getUuid()) && !Objects.equals(fam.getId(), family.getId())) {
                                    familyService.mergeFamilies(fam, family, FamilyLevel.PRIMARY);
                                    member.setFamilyWhereChild(family);
                                    familyToRemove.add(fam);
                                }
                            }
                        }
                        if ((mainMember.getSex() == Sex.MALE && !Objects.equals(member.getFatherUuid(), UUID.fromString(mainDirective.getPerson())))
                                || (mainMember.getSex() == Sex.FEMALE && !Objects.equals(member.getMotherUuid(), UUID.fromString(mainDirective.getPerson())))) {
                            familyService.addPersonToFamily(family, mainMember, (mainMember.getSex() == Sex.MALE) ? RoleInFamily.FATHER : RoleInFamily.MOTHER, FamilyLevel.PRIMARY);
                            familyMemberLinkService.createFamilyLink(mainMember, family, (mainMember.getSex() == Sex.MALE) ? RoleInFamily.FATHER : RoleInFamily.MOTHER, member.getUuid(), null);
                            memberService.addChildToFamilyMember(member, mainMember, mainMember.getSex());
                            updateGuardsUuids.addAll(memberService.getGeneticTreeGuards(Set.of(member), false));
                        } else memberService.changeParentInformation(member, mainMember, mainMember.getSex());
                        log.info("child is setup");
                    }
                    case FATHER -> {
                        memberService.addChildToFamilyMember(mainMember, member, Sex.MALE);
                        familyService.addPersonToFamily(primeFamily, member, RoleInFamily.FATHER, FamilyLevel.PRIMARY);
                        familyMemberLinkService.createFamilyLink(member, primeFamily, RoleInFamily.FATHER, mainMember.getUuid(), null);
                        primeFamily.setHusband(member);
                        updateGuardsUuids.addAll(memberService.getGeneticTreeGuards(memberService.getAllTopAncestors(member),true));
                        log.info("father is setup");
                    }
                    case MOTHER -> {
                        memberService.addChildToFamilyMember(mainMember, member, Sex.FEMALE);
                        familyService.addPersonToFamily(primeFamily, member, RoleInFamily.MOTHER, FamilyLevel.PRIMARY);
                        familyMemberLinkService.createFamilyLink(member, primeFamily, RoleInFamily.MOTHER, mainMember.getUuid(), null);
                        primeFamily.setWife(member);
                        updateGuardsUuids.addAll(memberService.getGeneticTreeGuards(memberService.getAllTopAncestors(member),true));
                        log.info("mother is setup");
                    }
                    default -> log.warn("Обнаружена нераспознанная директива");
                }
                memberService.updateMember(member);
            } else {
                if (processDirective.getSwitchPosition() == SwitchPosition.CHILD
                        && ((mainMember.getSex() == Sex.MALE && Objects.equals(member.getFatherUuid(), UUID.fromString(mainDirective.getPerson())))
                        || (mainMember.getSex() == Sex.FEMALE && Objects.equals(member.getMotherUuid(), UUID.fromString(mainDirective.getPerson()))))) {
                    memberService.changeParentInformation(member, mainMember, mainMember.getSex());
                    log.info("parent info is changes for child");
                } else {
                    if (member.getCheckStatus() != CheckStatus.MODERATE) {
                        member.setCheckStatus(CheckStatus.MODERATE);
                        member.setLastUpdate(new Timestamp(System.currentTimeMillis()));
                        memberService.updateMember(member);
                        tempModerate.add(member.getUuid().toString());
                    }
                    Set<DirectiveMember> directiveMembers = new HashSet<>();
                    directiveMembers.add(DirectiveMember.builder().directiveMember(member).build());
                    directiveList.add(DeferredDirective
                            .builder()
                            .directiveMember(mainMember)
                            .created(new Timestamp(System.currentTimeMillis()))
                            .info(member.getFullName())
                            .directiveKeeper(member.getUuid())
                            .localisation(localisation)
                            .directiveMembers(directiveMembers)
                            .tokenUser(mainDirective.getTokenUser())
                            .switchPosition(processDirective.getSwitchPosition())
                            .build());
                }
            }
        }
        log.info("All free links is setup");
        System.out.println(mainMember.getCheckStatus());
        if (!tempModerate.isEmpty())
            sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), null, KafkaOperation.RENAME, tempModerate, CheckStatus.MODERATE);
        else if (directiveList.isEmpty()) mainMember.setCheckStatus(tempChecked);


        if (mainMember.getLinkGuard() != null && !mainMember.getLinkGuard().isBlank()
                || (mainMember.getDescendantsGuard() != null && !mainMember.getDescendantsGuard().isBlank())) {
            Set<ShortFamilyMember> newTopAc = memberService.getAllTopAncestors(mainMember);
            Set<String> toCheckStatus = memberService.repairGeneticTreeCheckStatus(newTopAc, true);
            if (!toCheckStatus.isEmpty()) {
                if (mainMember.getCheckStatus() == CheckStatus.LINKED)
                    sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), SwitchPosition.FATHER, KafkaOperation.RENAME, toCheckStatus, CheckStatus.CHECKED);
                else if (mainMember.getCheckStatus() == CheckStatus.CHECKED)
                    sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), SwitchPosition.MOTHER, KafkaOperation.RENAME, toCheckStatus, CheckStatus.CHECKED);
                else
                    sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), null, KafkaOperation.RENAME, toCheckStatus, CheckStatus.CHECKED);
            } else if (tempModerate.isEmpty())
                sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), null, KafkaOperation.RENAME, null, tempChecked);
        } else if ((mainMember.getTopAncestors() != null && !mainMember.getTopAncestors().isBlank()
                || (mainMember.getPrimaryMembers() != null && !mainMember.getPrimaryMembers().isBlank()))
                && guardService.findAnyKinGuard(mainMember)) {
            Set<ShortFamilyMember> newTopAc = new HashSet<>();
            newTopAc.add(mainMember);
            Set<String> toCheckStatus = memberService.repairGeneticTreeCheckStatus(newTopAc, true);
            sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), SwitchPosition.MOTHER, KafkaOperation.RENAME, toCheckStatus, CheckStatus.CHECKED);
        } else if ((mainMember.getActiveGuard() != null && !mainMember.getActiveGuard().isBlank()) || (mainMember.getLogicGuard() != null && !mainMember.getLogicGuard().isBlank())) {
            mainMember.setCheckStatus(CheckStatus.CHECKED);
            mainMember.setCreator(null);
            sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), null, KafkaOperation.RENAME, null, CheckStatus.CHECKED);
        } else if (tempModerate.isEmpty())
            sendAndFormService.formDirectiveToStorageForChangeStatus(null, mainMember.getUuid().toString(), null, KafkaOperation.RENAME, null, tempChecked);

        if (!childFamilies.isEmpty()) familyRepo.saveAll(childFamilies);
        updateGuardsUuids.addAll(beforeGuardsUuids);
        if (updateGuardsUuids.size()>1) guardService.updateGuardTimes(updateGuardsUuids.stream().map(UUID::toString).collect(Collectors.toSet()));
        if (!directiveList.isEmpty()) {
            log.info("Acceptable changes is done. Directives will be send");
            directiveService.checkSaveAndSendVotingDirective(directiveList);
        }
        familyRepository.flush();
        if (!familyToRemove.isEmpty()) for (Family f :
                familyToRemove) {
            familyRepository.removeFamily(f);
        }
    }

    @Transactional
    public boolean checkFamilyForGuard(Changing changing, Family family, Optional<Guard> directiveGuard, Set<ShortFamilyMember> potentialBloodBrothers) {
        Set<UUID> familyGuard = getAllUuidFromInfo(family.getActiveGuard());
        if (familyGuard.isEmpty()) {
            if (changing.getChangingMother() == ChangingStatus.SET || changing.getChangingFather() == ChangingStatus.SET) {
                ShortFamilyMember brother = potentialBloodBrothers.stream().findFirst().orElseThrow(() -> new RuntimeException("family exist, but number of children 0"));
                Set<UUID> geneticTreeGuard = memberService.getGeneticTreeGuards(memberService.getAllTopAncestors(brother), true);
                return memberService.checkThemeSecretForSecretLevel(family.getSecretLevelEdit(), brother, directiveGuard, geneticTreeGuard);
            } else {
                log.info("begin checking");
                for (ShortFamilyMember fm :
                        potentialBloodBrothers) {
                    Set<UUID> geneticTreeGuard = memberService.getGeneticTreeGuards(memberService.getAllTopAncestors(fm), true);
                    if (!memberService.checkThemeSecretForSecretLevel(family.getSecretLevelEdit(), fm, directiveGuard, geneticTreeGuard))
                        return false;
                    log.info("checking");
                }
                return true;
            }
        } else
            return directiveGuard.isPresent() && familyGuard.contains(UUID.fromString(directiveGuard.get().getTokenUser()));
    }

    public Localisation getLocalisationFromString(String localisation) {
        if (localisation == null) return Localisation.RU;
        for (Localisation loc :
                Localisation.values()) {
            if (localisation.toUpperCase().equals(loc.name())) return loc;
        }
        return Localisation.RU;
    }

    @Transactional
    public CheckStatus addGuardByLink(FamilyMemberDto familyMemberDto, TokenUser tokenUser) {
        String token = (String) tokenUser.getClaims().get("sub");
        String nick = tokenUser.getNickName();
        Localisation localisation = getLocalisationFromString((String) tokenUser.getClaims().get("locale"));
        if (tokenUser.getRoles().contains(UserRole.LINKED_USER.getNameSSO())) {
            log.warn("this user is already linked");
            throw new RuntimeException("you are already linked");
        }
        ShortFamilyMember shortFamilyMember = memberService.getMemberByUuid(familyMemberDto.getUuid()).orElseThrow(() -> new RuntimeException("Person not found"));
        switch (shortFamilyMember.getCheckStatus()) {
            case LINKED -> {
                log.warn("this person is already linked");
                throw new RuntimeException("person is already linked");
            }
            case MODERATE -> {
                log.warn("person is under voting or moderate");
                throw new RuntimeException("person is under voting or moderate. Try linking later");
            }
            case UNCHECKED -> {
                guardService.creatLinkingGuard(shortFamilyMember, token, nick, localisation, true);
//                sendAndFormService.sendContactRelativeStatus(List.of(ContactDto.builder().ownerId(token).build()));
                return CheckStatus.LINKED;
            }
            default -> {
                shortFamilyMember.setCheckStatus(CheckStatus.MODERATE);
                log.info("New guard is prepare to voting");
                DeferredDirective directive = DeferredDirective
                        .builder()
                        .directiveMember(shortFamilyMember)
                        .directiveKeeper(shortFamilyMember.getUuid())
                        .directiveMembers(new HashSet<>())
                        .created(new Timestamp(System.currentTimeMillis()))
                        .info(nick)
                        .tokenUser(token)
                        .localisation(Objects.requireNonNullElse(familyMemberDto.getLocalisation(), Localisation.RU))
                        .switchPosition(SwitchPosition.BIRTH)
                        .logNameUser(tokenUser.getUsername())
                        .build();
                directiveService.checkSaveAndSendVotingDirective(List.of(directive));
                sendAndFormService.formDirectiveToStorageForChangeStatus(token, shortFamilyMember.getUuid().toString(), null, KafkaOperation.RENAME, null, CheckStatus.MODERATE);
                return CheckStatus.MODERATE;
            }
        }
    }

    @Transactional
    public SecretLevel getGuardStatus(UUID uuid, String tokenUser) {
        ShortFamilyMember member = memberRepository.getMemberByUuid(uuid).orElseThrow(() -> new RuntimeException("person not found"));
        Optional<Guard> guardFromToken = guardService.findGuard(tokenUser);
        if (member == null || guardFromToken.isEmpty()) throw new RuntimeException("Status check is failed");
        SecretLevel max = memberService.getMaxSecretLevelForMember(member, null, false);
        if (max == SecretLevel.OPEN) {
            Set<ShortFamilyMember> topAncestors = memberService.getAllTopAncestors(member);
            Set<UUID> geneticTreeGuard = memberService.getGeneticTreeGuards(topAncestors, false);
            if (!geneticTreeGuard.isEmpty() && geneticTreeGuard.contains(UUID.fromString(guardFromToken.get().getTokenUser())))
                return SecretLevel.CONFIDENTIAL;
            else {
                Set<ShortFamilyMember> topBrothers = memberService.getBrothersOfTopAncestors(topAncestors);
                if (topBrothers.isEmpty() && !geneticTreeGuard.isEmpty()) return SecretLevel.OPEN;
                else if (topBrothers.isEmpty()) return SecretLevel.CONFIDENTIAL;
                geneticTreeGuard = memberService.getGeneticTreeGuards(topBrothers, false);
                if (geneticTreeGuard.isEmpty() || !geneticTreeGuard.contains(UUID.fromString(guardFromToken.get().getTokenUser())))
                    return SecretLevel.CONFIDENTIAL;
                else return SecretLevel.OPEN;
            }
        }
        SecretLevel tempStatus = memberService.getSecretStatus(member, UUID.fromString(guardFromToken.get().getTokenUser()), null, false);
        if (tempStatus == SecretLevel.OPEN) {
            Set<ShortFamilyMember> topAncestors = memberService.getAllTopAncestors(member);
            Set<UUID> geneticTreeGuard = memberService.getGeneticTreeGuards(topAncestors, false);
            if (!geneticTreeGuard.isEmpty() && geneticTreeGuard.contains(UUID.fromString(guardFromToken.get().getTokenUser())))
                return SecretLevel.GENETIC_TREE;
            else {
                Set<ShortFamilyMember> topBrothers = memberService.getBrothersOfTopAncestors(topAncestors);
                if (topBrothers.isEmpty()) return SecretLevel.OPEN;
                geneticTreeGuard = memberService.getGeneticTreeGuards(topBrothers, false);
                if (!geneticTreeGuard.isEmpty() && geneticTreeGuard.contains(UUID.fromString(guardFromToken.get().getTokenUser())))
                    return SecretLevel.GENETIC_TREE;
                return SecretLevel.OPEN;
            }
        }
        log.info("Status user: {}", tempStatus.name());
        log.info("Status person: {}", max.name());
        if (tempStatus == max) return SecretLevel.CONFIDENTIAL;
        else return tempStatus;
    }

    private ChangingStatus getChangingStatus(String newInfo, String oldInfo) {
        char firstOld, secondOld, firstNew, secondNew;
        if (oldInfo != null) {
            firstOld = oldInfo.charAt(0);
            secondOld = oldInfo.charAt(1);
        } else {
            firstOld = '(';
            secondOld = ')';
        }
        if (newInfo != null) {
            firstNew = newInfo.charAt(0);
            secondNew = newInfo.charAt(1);
        } else {
            firstNew = '(';
            secondNew = ')';
        }
        if (oldInfo == null && newInfo == null) return ChangingStatus.NONE;
        if ((firstOld == '(' && secondOld != 'A') && firstNew == '(' && secondNew != 'A')
            return ChangingStatus.NOT_IMPORTANT;
        if (Objects.equals(oldInfo, newInfo)) return ChangingStatus.ABSENT;
        if ((oldInfo == null || (firstOld == '(' && secondOld != 'A')) && secondNew == 'A') return ChangingStatus.FREE;
        if (oldInfo == null || (firstOld == '(' && secondOld != 'A')) return ChangingStatus.SET;
        if (firstOld != '(' && newInfo == null) return ChangingStatus.REMOVE;
        if (firstOld != '(' && secondNew == 'A') return ChangingStatus.MINOR_CHANGE;
        if (secondOld == 'A' && newInfo == null) return ChangingStatus.LIGHT_FREE;
        if (secondOld == 'A' && secondNew == 'A') return ChangingStatus.HARD_FREE;
        if (secondOld == 'A' && firstNew != '(') return ChangingStatus.CHANGE;
        return ChangingStatus.MAJOR_CHANGE;
    }
}
package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.dtos.ContactDto;
import ru.memman.dtos.OnlineUserDto;
import ru.memman.entity.*;
import ru.memman.enums.*;
import ru.memman.repository.FamilyMemberLinkRepository;
import ru.memman.repository.GuardRepository;
import ru.memman.repository.MemberRepository;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
public class GuardService implements SimpleFamilyService {
    private final GuardRepository guardRepository;
    private final MemberService memberService;
    private final SendAndFormService sendAndFormService;
    private final MemberRepository memberRepository;
    private final FamilyMemberLinkRepository familyMemberLinkRepository;
    private final LinkedList<OnlineUserDto> inline;

    public GuardService(GuardRepository guardRepository,
                        MemberService memberService,
                        SendAndFormService sendAndFormService,
                        MemberRepository memberRepository,
                        FamilyMemberLinkRepository familyMemberLinkRepository,
                        LinkedList<OnlineUserDto> inline) {
        this.guardRepository = guardRepository;
        this.memberService = memberService;
        this.sendAndFormService = sendAndFormService;
        this.memberRepository = memberRepository;
        this.familyMemberLinkRepository = familyMemberLinkRepository;
        this.inline = inline;
    }

    @Transactional
    public Optional<Guard> findGuard(String uuid) {
        return guardRepository.findGuard(uuid);
    }

    @Transactional
    public String getLinkingPersonOfGuard(String uuid) {
        return guardRepository.findGuardWithLinkingPerson(uuid).orElseThrow(() -> new RuntimeException("user not Linking")).getLinkedPerson().getUuid().toString();
    }

    @Transactional
    public Guard creatGuard(ShortFamilyMember familyMember, String uuid, Localisation localisation) {
        Guard linkGuard = Guard.builder()
                .linkedPerson(familyMember)
                .userRole(UserRole.LINKED_USER)
                .localisation(localisation)
                .tokenUser(uuid)
                .build();
        return guardRepository.persistGuard(linkGuard);
    }

    @Transactional
    public void mergeGuard(OnlineUserDto onlineUserDto) {
        if (onlineUserDto.getPriorityRole() != null && onlineUserDto.getPriorityRole() != UserRole.SIMPLE_USER && onlineUserDto.getPriorityRole() != UserRole.BASE_USER) {
            Optional<Guard> guard = guardRepository.findGuardWithLinkingPerson(onlineUserDto.getExternUuid());
            if (guard.isEmpty() && onlineUserDto.getLinkExternId() != null && !onlineUserDto.getLinkExternId().isBlank()) {
                Optional<ShortFamilyMember> member = memberRepository.getMemberByUuid(UUID.fromString(onlineUserDto.getLinkExternId()));
                member.ifPresent(shortFamilyMember -> creatGuard(shortFamilyMember, onlineUserDto.getExternUuid(), onlineUserDto.getLocalisation()));
            } else if (guard.isPresent()) {
                ShortFamilyMember member = guard.get().getLinkedPerson();
                if (onlineUserDto.getLocalisation() != null && !Objects.equals(guard.get().getLocalisation(), onlineUserDto.getLocalisation())) {
                    guard.get().setLocalisation(onlineUserDto.getLocalisation());
                    guardRepository.updateGuard(guard.get());
                }
                if (onlineUserDto.getPriorityRole() != guard.get().getUserRole())
                    guard.get().setUserRole(onlineUserDto.getPriorityRole());
                if (member.getUuid() != null && !Objects.equals(member.getUuid().toString(), onlineUserDto.getLinkExternId()))
                    onlineUserDto.setLinkExternId(member.getUuid().toString());
                if (guard.get().getLastUpdate() != null && !Objects.equals(guard.get().getLastUpdate(), onlineUserDto.getLastUpdate()))
                    onlineUserDto.setLastUpdate(guard.get().getLastUpdate());
                else if (member.getLastUpdate() == null) onlineUserDto.setLastUpdate(member.getCreateTime());
                if (member.getSecretLevelPhoto() != null && !Objects.equals(member.getSecretLevelPhoto(), onlineUserDto.getSecretLevelPhoto()))
                    onlineUserDto.setSecretLevelPhoto(member.getSecretLevelPhoto());
                else if (member.getSecretLevelPhoto() == null) onlineUserDto.setSecretLevelEmail(SecretLevel.CLOSE);
                if (member.getSecretLevelBirthday()!=null&& !Objects.equals(member.getSecretLevelBirthday(),onlineUserDto.getSecretLevelBirthday()))
                    onlineUserDto.setSecretLevelBirthday(member.getSecretLevelBirthday());
                if (member.getBirthday()!=null&& member.getBirthday() !=onlineUserDto.getBirthday()) onlineUserDto.setBirthday(member.getBirthday());
                if (member.getShortFamilyMemberInfo() != null) {
                    ShortFamilyMemberInfo info = member.getShortFamilyMemberInfo().get(0);
                    if (info.getMainEmail() != null) onlineUserDto.setMainEmail(info.getMainEmail());
                    if (info.getMainPhone() != null) onlineUserDto.setMainPhone(info.getMainPhone());
                    if (info.getSecretLevelEmail() != null)
                        onlineUserDto.setSecretLevelEmail(info.getSecretLevelEmail());
                    else onlineUserDto.setSecretLevelEmail(SecretLevel.CLOSE);
                    if (info.getSecretLevelPhone() != null)
                        onlineUserDto.setSecretLevelPhone(info.getSecretLevelPhone());
                    else onlineUserDto.setSecretLevelPhone(SecretLevel.CLOSE);
                }
                if (member.isPrimePhoto())
                    onlineUserDto.setPrimePhoto(true);
            }
        }
        inline.add(onlineUserDto);
    }

    @Transactional
    public void reloadInline(OnlineUserDto onlineUserDto) {
        onlineUserDto.setPersonsInBase(memberRepository.getInBasePersonsCount());
        inline.add(onlineUserDto);
    }

    @Transactional
    public void creatLinkingGuard(ShortFamilyMember shortFamilyMember, String token, String nick, Localisation localisation, boolean free) {
        Guard guard = creatGuard(shortFamilyMember, token, localisation);
        memberService.addGuardToMemberByLinking(shortFamilyMember, guard);
        memberService.addGuardToMemberKin(shortFamilyMember, guard);
        Set<String> changingStatus = memberService.repairGeneticTreeCheckStatus(memberService.getAllTopAncestors(shortFamilyMember), true);
        Set<FamilyMemberLink> links = familyMemberLinkRepository.getAllFamilyMemberLinksOfPerson(shortFamilyMember);
        UUID uuid = UUID.fromString(token);
        links.forEach(x -> x.setLinkGuard(uuid));
        Family primeFamily = shortFamilyMember.getFamilyWhereChild();
        primeFamily.setActiveGuard(addUuidToInfo(primeFamily.getActiveGuard(), token));
        if (shortFamilyMember.getActiveFamily() != null && !Objects.equals(primeFamily.getId(), shortFamilyMember.getActiveFamily().getId()))
            shortFamilyMember.getActiveFamily().setActiveGuard(addUuidToInfo(shortFamilyMember.getActiveFamily().getActiveGuard(), token));
        if (shortFamilyMember.getLogicPrimary() != null && !Objects.equals(primeFamily.getId(), shortFamilyMember.getLogicPrimary().getId())
                && (shortFamilyMember.getActiveFamily() == null || !Objects.equals(shortFamilyMember.getActiveFamily().getId(), shortFamilyMember.getLogicPrimary().getId())))
            shortFamilyMember.getLogicPrimary().setActiveGuard(addUuidToInfo(shortFamilyMember.getLogicPrimary().getActiveGuard(), token));
        shortFamilyMember.setLastUpdate(new Timestamp(System.currentTimeMillis()));
        memberService.updateMember(shortFamilyMember);
        memberRepository.flush();
        log.info("New linking guard is created");
        sendAndFormService.formDirectiveToStorageForChangeStatus(token, shortFamilyMember.getUuid().toString(), SwitchPosition.FATHER, KafkaOperation.RENAME, changingStatus, CheckStatus.CHECKED);
        if (free)
            sendAndFormService.sendAttentionToUser(token, shortFamilyMember.getFullName(), shortFamilyMember, Attention.LINK, localisation);
        else
            sendAndFormService.sendMultiAttention(token, shortFamilyMember.getFullName(), null, null, Subject.LINK_POSITIVE, SwitchPosition.BIRTH, localisation, getMaxLevelGuards(shortFamilyMember, false));

        inline.add(OnlineUserDto.builder()
                .externUuid(guard.getTokenUser())
                .sendOver(true)
                .online(true)
                .localisation(localisation)
                .priorityRole(UserRole.LINKED_USER)
                .nickName(nick)
                .lastUpdate(new Timestamp(System.currentTimeMillis()))
                .secretLevelEmail(shortFamilyMember.getShortFamilyMemberInfo().get(0).getSecretLevelEmail())
                .secretLevelPhone(shortFamilyMember.getShortFamilyMemberInfo().get(0).getSecretLevelPhone())
                .secretLevelPhoto(shortFamilyMember.getSecretLevelPhoto())
                .mainEmail(shortFamilyMember.getShortFamilyMemberInfo().get(0).getMainEmail())
                .mainPhone(shortFamilyMember.getShortFamilyMemberInfo().get(0).getMainPhone())
                .primePhoto(shortFamilyMember.isPrimePhoto())
                .linkExternId(shortFamilyMember.getUuid().toString()).build());

    }

    @Transactional
    public void mergeActiveGuards(Family donor, Family merged) {
        if (donor.getActiveGuard() != null && !donor.getActiveGuard().isBlank()) {
            merged.setActiveGuard(mergeInfo(donor.getActiveGuard(), merged.getActiveGuard()));
//            for (ShortFamilyMember member :
//                    merged.getChildren()) {
//                member.setActiveGuard(merged.getActiveGuard());
        }
//            if (merged.getWife() != null) merged.getWife().setActiveGuard(merged.getActiveGuard());
//            if (merged.getHusband() != null) merged.getHusband().setActiveGuard(merged.getActiveGuard());
//        } else if (merged.getActiveGuard() != null && !merged.getActiveGuard().isBlank()) {
//            for (ShortFamilyMember member :
//                    donor.getChildren()) {
//                member.setActiveGuard(merged.getActiveGuard());
//            }
//        }
    }

    @Transactional
    public void mergePrimaryGuards(Set<ShortFamilyMember> donor, Set<ShortFamilyMember> merged) {
        ShortFamilyMember firstDonor = donor.stream().findFirst().orElseThrow(() -> new RuntimeException("Set of Children Empty"));
        ShortFamilyMember firstMerged = merged.stream().findFirst().orElseThrow(() -> new RuntimeException("Set of Children Empty"));

        String d = mergeInfo(firstDonor.getPrimaryGuard(), firstDonor.getLinkGuard());
        String m = mergeInfo(firstMerged.getPrimaryGuard(), firstMerged.getLinkGuard());

        if (d == null && m == null) return;
        if (d != null && m != null) {
            String result = mergeInfo(d, m);
            for (ShortFamilyMember mer :
                    merged) {
                if (mer.getLinkGuard() != null && !mer.getLinkGuard().isBlank())
                    mer.setPrimaryGuard(removeUuidFromInfo(result, mer.getLinkGuard()).orElse(null));
                else mer.setPrimaryGuard(result);
            }
            for (ShortFamilyMember don :
                    donor) {
                if (don.getLinkGuard() != null && !don.getLinkGuard().isBlank())
                    don.setPrimaryGuard(removeUuidFromInfo(result, don.getLinkGuard()).orElse(null));
                else don.setPrimaryGuard(result);
            }
        } else if (m == null) for (ShortFamilyMember mer :
                merged) {
            mer.setPrimaryGuard(d);
        }
        else for (ShortFamilyMember don :
                    donor) {
                don.setPrimaryGuard(m);
            }
    }

    public Set<String> getMaxLevelGuards(ShortFamilyMember member, boolean withPerson) {
        if (withPerson && member.getLinkGuard() != null && !member.getLinkGuard().isBlank())
            return Set.of(member.getLinkGuard());
        if (member.getActiveGuard() != null && !member.getActiveGuard().isBlank())
            return getAllUuidFromInfo(member.getActiveGuard()).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
        if (member.getLogicGuard() != null && !member.getLogicGuard().isBlank())
            return getAllUuidFromInfo(member.getLogicGuard()).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
        if (member.getAncestorsGuard() != null && !member.getAncestorsGuard().isBlank())
            return getAllUuidFromInfo(member.getAncestorsGuard()).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
        if (member.getDescendantsGuard() != null && !member.getDescendantsGuard().isBlank())
            return getAllUuidFromInfo(member.getDescendantsGuard()).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
        if (member.getPrimaryGuard() != null && !member.getPrimaryGuard().isBlank())
            return getAllUuidFromInfo(member.getPrimaryGuard()).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
        Set<ShortFamilyMember> topAncestors = memberService.getAllTopAncestors(member);
        return memberService.getGeneticTreeGuards(topAncestors, true).stream().filter(Objects::nonNull).map(UUID::toString).collect(Collectors.toSet());
    }
@Transactional
public void updateGuardTimes(Set<String> uuids){
    Timestamp now=new Timestamp(System.currentTimeMillis());
    List<Guard> listGuard=guardRepository.findGuardsByUuids(uuids);
    listGuard.forEach(x->x.setLastUpdate(now));
    guardRepository.updateGuardAll(listGuard);
sendAndFormService.sendContactRelativeStatus(listGuard.stream().map(x->ContactDto.builder().ownerId(x.getTokenUser()).build()).toList());
}
    @Transactional
    public boolean findAnyKinGuard(ShortFamilyMember member) {
        Set<ShortFamilyMember> ancTop = memberService.getAllTopAncestors(member);
        for (ShortFamilyMember familyMember : ancTop)
            if ((familyMember.getLinkGuard() != null && !familyMember.getLinkGuard().isBlank())
                    || (familyMember.getDescendantsGuard() != null && !familyMember.getDescendantsGuard().isBlank())
                    || (familyMember.getPrimaryGuard() != null && !familyMember.getPrimaryGuard().isBlank()))
                return true;
        if (memberService.getExtendedTopAncestors(ancTop))
            for (ShortFamilyMember familyMember : ancTop)
                if (familyMember.getDescendantsGuard() != null && !familyMember.getDescendantsGuard().isBlank())
                    return true;
        return false;
    }

    @Transactional
    public void changeFamilyForGuard(Family oldFamily, Family newFamily, ShortFamilyMember member, FamilyLevel level) {
        switch (level) {
            case ACTIVE -> {
            }
            case PRIMARY -> {
                if (member.getLinkGuard() != null && !member.getLinkGuard().isBlank()) {

                    oldFamily.setActiveGuard(removeUuidFromInfo(oldFamily.getActiveGuard(), member.getLinkGuard()).orElse(null));
                    newFamily.setActiveGuard(addUuidToInfo(newFamily.getActiveGuard(), member.getLinkGuard()));

                }
            }
            case LOGIC -> log.info("its logic change");
        }
    }

    @Transactional
    public List<Guard> getAllGuardWithLinkingPersons(Set<String> uuids) {
        return guardRepository.findAllGuardWithLinkingPersons(uuids);
    }

    @Transactional
    public void formKinContacts(ShortFamilyMember member) {
        Set<ShortFamilyMember> topAnc = memberService.getAllTopAncestors(member);
        memberService.getExtendedTopAncestors(topAnc);
        Set<String> guards = memberService.getGeneticTreeGuards(topAnc, false).stream().map(UUID::toString).collect(Collectors.toSet());
        if (!guards.isEmpty() && guards.size() > 1) updateGuardTimes(guards);

    }
}

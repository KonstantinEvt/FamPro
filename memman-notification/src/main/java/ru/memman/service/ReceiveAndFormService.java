package ru.memman.service;

import org.apache.logging.log4j.util.Strings;
import ru.memman.dtos.AloneNewDto;
import ru.memman.dtos.DirectiveGuards;
import ru.memman.entity.AloneNew;
import ru.memman.entity.LetterLocal;
import ru.memman.entity.Recipient;
import ru.memman.entity.Voting;
import ru.memman.enums.*;
import ru.memman.holders.StandardInfoHolder;
import ru.memman.holders.TranscriptHolder;
import ru.memman.repository.AloneNewRepo;
import ru.memman.repository.AloneNewRepository;
import ru.memman.repository.NotificationRepo;
import ru.memman.repository.VotingRepo;
import lombok.AllArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.transcriters.AbstractTranscripter;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
@Log4j2
public class ReceiveAndFormService implements SimpleStringService {
    private RecipientService recipientService;
    private AloneNewRepo aloneNewRepo;
    private AloneNewRepository aloneNewRepository;
    private NotificationRepo notificationRepo;
    private VotingRepo votingRepo;
    private StandardInfoHolder standardInfoHolder;
    private LocalisationService localisationService;
    private TranscriptHolder transcriptHolder;

    public void putLetterToHolder(AloneNew letter, Recipient recipient) {
        boolean inHolder = standardInfoHolder.getOnlineInfo().containsKey(recipient.getExternUuid());
        if (inHolder) {
            Optional<AloneNewDto> letterDto = localisationService.getLetterDtoTo(letter, recipient, null, true);
            letterDto.ifPresent(x -> standardInfoHolder.addNewMessageToPerson(x, recipient.getExternUuid()));
        }
    }

    @Transactional
    public void receiveSingleAttentionLetter(DirectiveGuards directiveGuards) {
        Recipient recipient = recipientService.findRecipient(directiveGuards.getTokenUser());
        if (recipient == null) throw new RuntimeException("recipient is absent");
        AloneNew aloneNew = formAnswerByInformer(directiveGuards, NewsCategory.PRIVATE, recipient);
        aloneNewRepo.save(aloneNew);
        putLetterToHolder(aloneNew, recipient);
    }

    @Transactional
    public void receiveMultiAttentionLetter(DirectiveGuards directiveGuards) {
        Set<Recipient> directiveRecipients = getAllDirectiveMembers(directiveGuards);
        Recipient requester = directiveRecipients.stream().filter(x -> Objects.equals(x.getExternUuid(), directiveGuards.getTokenUser())).findFirst().orElseThrow(() -> new RuntimeException("recipient not found"));
        AloneNew aloneNewGuards = buildInformLetter(directiveGuards, directiveRecipients, requester, false);
        aloneNewGuards.setCategory(NewsCategory.FAMILY);
        switch (directiveGuards.getSubject()) {
            case VOTING_POSITIVE -> aloneNewGuards.setAttention(Attention.VOTING_POSITIVE);
            case VOTING_NEGATIVE -> aloneNewGuards.setAttention(Attention.VOTING_NEGATIVE);
            case LINK_POSITIVE -> aloneNewGuards.setAttention(Attention.LINK_POSITIVE);
            case LINK_NEGATIVE -> aloneNewGuards.setAttention(Attention.LINK_NEGATIVE);
            default -> aloneNewGuards.setAttention(Attention.FREE);
        }
        aloneNewRepo.save(aloneNewGuards);
        for (Recipient guard : directiveRecipients) {
            putLetterToHolder(aloneNewGuards, guard);
        }
    }

    @Transactional
    public Set<Recipient> getAllDirectiveMembers(DirectiveGuards directiveGuards) {
        if (directiveGuards.getTokenUser() == null || directiveGuards.getGuards() == null || directiveGuards.getGuards().isEmpty())
            throw new RuntimeException("wrong directive");
        Set<String> directiveMembers = new HashSet<>(directiveGuards.getGuards());
        directiveMembers.add(directiveGuards.getTokenUser());
        return notificationRepo.findGuards(directiveMembers);
    }

    @Transactional
    public void receiveVotingLetter(DirectiveGuards directiveGuards) {
        Set<Recipient> directiveRecipients = getAllDirectiveMembers(directiveGuards);
        Recipient requester = directiveRecipients.stream().filter(x -> Objects.equals(x.getExternUuid(), directiveGuards.getTokenUser())).findFirst().orElseThrow(() -> new RuntimeException("recipient not found"));
        directiveRecipients.remove(requester);
        if (directiveRecipients.isEmpty()) throw new RuntimeException("guards not found");
        AloneNew aloneNewGuards = formMessageToGuards(directiveGuards, directiveRecipients, requester);
        aloneNewRepo.save(aloneNewGuards);
        for (Recipient guard : directiveRecipients) {
            putLetterToHolder(aloneNewGuards, guard);
        }
        AloneNew aloneNewRequester = formAnswerByInformer(directiveGuards, NewsCategory.PRIVATE, requester);
        if (aloneNewGuards.getAttention() == Attention.LINK) aloneNewRequester.setAttention(Attention.LINK_REQUESTER);
        else aloneNewRequester.setAttention(Attention.VOTING_REQUESTER);
        aloneNewRepo.save(aloneNewRequester);
        putLetterToHolder(aloneNewRequester, requester);
    }

    @Transactional
    public AloneNew formMessageToGuards(DirectiveGuards directiveGuards, Set<Recipient> guards, Recipient requester) {
        AloneNew aloneNew = buildInformLetter(directiveGuards, guards, requester, true);
        if (directiveGuards.getSwitchPosition() == SwitchPosition.BIRTH) aloneNew.setAttention(Attention.LINK);
        else aloneNew.setAttention(Attention.VOTING);
        aloneNew.setCategory(NewsCategory.FAMILY);
        aloneNewRepo.save(aloneNew);
        votingRepo.save(Voting.builder()
                .letter(aloneNew)
                .letterExternId(aloneNew.getExternId())
                .guardSize(directiveGuards.getGuards().size())
                .accepts(0)
                .rejects(0)
                .build());
        return aloneNew;
    }

    private String formReserveInfo(DirectiveGuards directiveGuards, Recipient requester, Boolean forGuards) {
        String info = ((requester.getNickName() == null) ? "!" : requester.getNickName().concat("!")).concat(requester.getExternUuid()).concat("!");
        if (directiveGuards.getInfo1() != null && !directiveGuards.getInfo1().isBlank())
            info = info.concat(directiveGuards.getInfo1());
        info = info.concat("!");
        if (directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
            info = info.concat(directiveGuards.getInfo2());
        info = info.concat("!");
        if (directiveGuards.getInfo3() != null && !directiveGuards.getInfo3().isBlank())
            info = info.concat(directiveGuards.getInfo3());
        info = info.concat("!");
        if (directiveGuards.getNumber1() != 0L) info = info.concat(String.valueOf(directiveGuards.getNumber1()));
        info = info.concat("!").concat((forGuards) ? "1" : "0");
        return info;
    }

    private String formInfo(AbstractTranscripter transcripter, DirectiveGuards directiveGuards, Recipient requester, Boolean forGuards) {
        String info;
        if (forGuards) {
            if (requester.getNickName() == null || requester.getNickName().isBlank())
                info = String.join("", transcripter.getUnknown(), "&nbsp;", transcripter.getUser().toLowerCase());
            else info = String.join("", transcripter.getMatrixOfTextGeneration().get("USER_NICK"),
                    requester.getNickName());
            info = String.join("", info,
                    transcripter.getMatrixOfTextGeneration().get("USER_NICK1"),
                    (directiveGuards.getSwitchPosition() == SwitchPosition.BIRTH) ? transcripter.getMatrixOfTextGeneration().get("USER_NICK2") : transcripter.getMatrixOfTextGeneration().get("USER_NICK3"),
                    "<em>", directiveGuards.getInfo1(), "</em>");
            if (directiveGuards.getSwitchPosition() != SwitchPosition.BIRTH) {
                info = String.join("", info, "&nbsp;", transcripter.getAnd(), "<br>");
                if (directiveGuards.getInfo3() != null && !directiveGuards.getInfo3().isBlank()
                        && directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                    info = localisationService.formAddDoubleTextName(info, directiveGuards.getInfo2(), directiveGuards.getInfo3(), transcripter);
                else if (directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                    info = localisationService.formAddSingleTextName(info, directiveGuards.getInfo2(), transcripter);
            }
            info = String.join("", info, "<br>", transcripter.getElection());
        } else {
            info = transcripter.getMatrixOfTextGeneration().get(directiveGuards.getSubject().name().concat("1"));
//            if (directiveGuards.getSubject() == Subject.LINK_POSITIVE
//                    || directiveGuards.getSubject() == Subject.LINK_NEGATIVE) info = String.join("", info,
//                    "<em>", directiveGuards.getInfo1(), "</em>");
//            else
            if (directiveGuards.getSubject() == Subject.VOTING_POSITIVE
                    || directiveGuards.getSubject() == Subject.VOTING_NEGATIVE) {
                if (directiveGuards.getInfo1() != null && !directiveGuards.getInfo1().isBlank())
                    info = String.join("", info,
                            "<em>", directiveGuards.getInfo1(), "</em>");
                info = String.join("", info, "&nbsp;", transcripter.getAnd(), "<br>");
                if (directiveGuards.getInfo3() != null && !directiveGuards.getInfo3().isBlank()
                        && directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                    info = localisationService.formAddDoubleTextName(info, directiveGuards.getInfo2(), directiveGuards.getInfo3(), transcripter);
                else if (directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                    info = localisationService.formAddSingleTextName(info, directiveGuards.getInfo2(), transcripter);
                info = info.concat(transcripter.getMatrixOfTextGeneration().get(directiveGuards.getSubject().name().concat("2")));
            } else {
                if (directiveGuards.getInfo1() != null && !directiveGuards.getInfo1().isBlank())
                    info = String.join("", info,
                            "<em>", directiveGuards.getInfo1(), "</em>",
                            transcripter.getMatrixOfTextGeneration().get(directiveGuards.getSubject().name().concat("2")));
                if (directiveGuards.getSwitchPosition() != SwitchPosition.BIRTH) {
                    if (directiveGuards.getInfo3() != null && !directiveGuards.getInfo3().isBlank()
                            && directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                        info = localisationService.formAddDoubleTextName(info, directiveGuards.getInfo2(), directiveGuards.getInfo3(), transcripter);
                    else if (directiveGuards.getInfo2() != null && !directiveGuards.getInfo2().isBlank())
                        info = localisationService.formAddSingleTextName(info, directiveGuards.getInfo2(), transcripter);
                }
                if (directiveGuards.getNumber1() != 0L)
                    info = info.concat(String.valueOf(directiveGuards.getNumber1()));
            }
        }
        return info;
    }

    private AloneNew buildInformLetter(DirectiveGuards directiveGuards, Set<Recipient> recipientSet, Recipient requester, Boolean forGuards) {
        AbstractTranscripter transcripter = transcriptHolder.getTranscript(requester.getLocalisation());
        AloneNew aloneNew = AloneNew.builder()
                .externId(directiveGuards.getId())
                .creationDate(directiveGuards.getCreated())
                .existLocalisations(true)
                .existPrimePhoto(false)
                .postProcess(false)
                .sendTo(recipientSet)
                .notReadingString(getInfoStringFromStringUuids(recipientSet.stream().map(Recipient::getExternUuid).collect(Collectors.toSet())))
                .sendFrom(null)
                .subject(transcripter.getTextSubject(directiveGuards.getSubject()))
                .textInfo(formInfo(transcripter, directiveGuards, requester, forGuards))
                .letterLocalisations(new ArrayList<>())
                .localisation(directiveGuards.getLocalisation())
                .build();
        LetterLocal letterLocal = LetterLocal.builder()
                .localisation(Localisation.OTHER)
                .subject(directiveGuards.getSubject().name())
                .textInfo(formReserveInfo(directiveGuards, requester, forGuards))
                .mainLetter(aloneNew)
                .build();
        aloneNew.getLetterLocalisations().add(letterLocal);
        return aloneNew;
    }

    @Transactional
    public AloneNew formAnswerByInformer(DirectiveGuards directiveGuards, NewsCategory category, Recipient recipient) {
        AloneNew aloneNew = buildInformLetter(directiveGuards, Set.of(recipient), recipient, false);
        switch (directiveGuards.getSwitchPosition()) {
            case MAIN -> {
                aloneNew.setAttention(Attention.MODERATE);
                aloneNew.setCategory(NewsCategory.PRIVATE);
            }
            case FATHER -> {
                aloneNew.setAttention(Attention.RIGHTS);
                aloneNew.setCategory(NewsCategory.PRIVATE);
            }
            case MOTHER -> {
                aloneNew.setAttention(Attention.NEGATIVE);
                aloneNew.setCategory(Objects.requireNonNullElse(category, NewsCategory.PRIVATE));
            }

            // это приход с фамили об установлении link
            case PRIME -> {
                aloneNew.setCategory(NewsCategory.PRIVATE);
                if (directiveGuards.getPerson() != null) {
                    aloneNew.setAttention(Attention.POSITIVE);
                } else {
                    aloneNew.setAttention(Attention.NEGATIVE);
                }
            }
            // это приход с фамили о voting на установление link
            case BIRTH -> {
                if (directiveGuards.getOperation() == KafkaOperation.EDIT) aloneNew.setAttention(Attention.LINK);
                else aloneNew.setAttention(Attention.POSITIVE);
                aloneNew.setCategory(Objects.requireNonNullElse(category, NewsCategory.PRIVATE));
            }
            case ADDRESS -> {
                aloneNew.setAttention(Attention.DATE);
                aloneNew.setCategory(NewsCategory.PRIVATE);
            }
//            case BURIAL -> {
//                aloneNew.setAttention(Attention.VOTING_REQUESTER);
//                aloneNew.setCategory(NewsCategory.PRIVATE);
//            }
            default -> {
                aloneNew.setAttention(Attention.UNKNOWN);
                aloneNew.setCategory(NewsCategory.PRIVATE);
            }
        }
        return aloneNew;
    }

    @Transactional
    public String addRequestToDoContact(String ownerUuid, String personUuid,Localisation localisation) {
        Set<Recipient> contactMembers = recipientService.getRecipientsByUuids(Set.of(ownerUuid, personUuid));
        Recipient owner = null;
        Recipient person = null;
        AbstractTranscripter transcripter=transcriptHolder.getTranscript(localisation);
        if (contactMembers.size() != 2) return transcripter.getIncorrectRequest();
        for (Recipient res :
                contactMembers) {
            if (Objects.equals(res.getExternUuid(), ownerUuid)) owner = res;
            else if (Objects.equals(res.getExternUuid(), personUuid)) person = res;
        }
        if (owner == null || person == null) return transcripter.getNotFound();
        List<AloneNew> existContactLetters=aloneNewRepository.getLetters(List.of(ownerUuid.concat("!").concat(personUuid),personUuid.concat("!").concat(ownerUuid)));
        if (!existContactLetters.isEmpty()) return transcripter.getRequestExist();
        putLetterToHolder(generateContactLetter(Attention.CONTACT_REQUESTER,Subject.CONTACT, owner, person,"0"),owner);
        putLetterToHolder(generateContactLetter(Attention.CONTACT,Subject.CONTACT, person, owner,"1"),person);
        return transcripter.getRequestIsDone();
    }
    public AloneNew generateContactLetter(Attention attention, Subject subject, Recipient to, Recipient info,String forGuard){
        AbstractTranscripter transcripter=transcriptHolder.getTranscript(to.getLocalisation());
        String reserveString = String.join("",(info.getNickName() == null) ? "!" : info.getNickName().concat("!"),"!!!!0!",forGuard);
        String text=localisationService.generateTextOfLetter(reserveString, transcripter, subject,attention);
        AloneNew letter = AloneNew.builder()
                .creationDate(new Timestamp(System.currentTimeMillis()))
                .externId(to.getExternUuid().concat("!").concat(info.getExternUuid()))
                .existLocalisations(true)
                .existPrimePhoto(false)
                .postProcess(false)
                .category(NewsCategory.PRIVATE)
                .sendTo(Set.of(to))
                .notReadingString(getInfoStringFromStringUuids(Set.of(to.getExternUuid())))
                .sendFrom(null)
                .subject(transcripter.getTextSubject(subject))
                .attention(attention)
                .textInfo(text)
                .letterLocalisations(new ArrayList<>())
                .localisation(to.getLocalisation())
                .build();
        LetterLocal letterLocal = LetterLocal.builder()
                .localisation(Localisation.OTHER)
                .subject(Subject.CONTACT.name())
                .textInfo(reserveString)
                .mainLetter(letter)
                .build();
        letter.getLetterLocalisations().add(letterLocal);
        return aloneNewRepo.save(letter);
    }
}

package ru.memman.service;

import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.memman.dtos.AloneNewDto;
import ru.memman.dtos.ContactDto;
import ru.memman.dtos.DirectiveGuards;
import ru.memman.entity.AloneNew;
import ru.memman.entity.LetterLocal;
import ru.memman.entity.Recipient;
import ru.memman.entity.Voting;
import ru.memman.enums.Attention;
import ru.memman.enums.KafkaOperation;
import ru.memman.enums.Subject;
import ru.memman.holders.StandardInfoHolder;
import ru.memman.holders.TranscriptHolder;
import ru.memman.mappers.AloneNewMapper;
import ru.memman.models.StandardInfo;
import ru.memman.repository.AloneNewRepository;
import ru.memman.repository.NotificationRepo;
import ru.memman.repository.VotingRepo;
import ru.memman.transcriters.AbstractTranscripter;

import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Log4j2
public class VotingService implements SimpleStringService {
    private final NotificationRepo notificationRepo;
    private final LocalisationService localisationService;
    private final StandardInfoHolder standardInfoHolder;
    private final AloneNewMapper aloneNewMapper;
    private final AloneNewRepository aloneNewRepo;
    private final VotingRepo votingRepo;
    private final TranscriptHolder transcriptHolder;
    private final LinkedList<DirectiveGuards> votingDirective;
    private final LinkedList<List<ContactDto>> creatContact;

    public VotingService(NotificationRepo notificationRepo,
                         LocalisationService localisationService,
                         StandardInfoHolder standardInfoHolder,
                         AloneNewMapper aloneNewMapper,
                         AloneNewRepository aloneNewRepo,
                         VotingRepo votingRepo,
                         TranscriptHolder transcriptHolder,
                         @Qualifier("directiveVoting") LinkedList<DirectiveGuards> votingDirective, LinkedList<List<ContactDto>> creatContact) {
        this.notificationRepo = notificationRepo;
        this.localisationService = localisationService;
        this.standardInfoHolder = standardInfoHolder;
        this.aloneNewMapper = aloneNewMapper;
        this.aloneNewRepo = aloneNewRepo;
        this.votingRepo = votingRepo;
        this.transcriptHolder = transcriptHolder;
        this.votingDirective = votingDirective;
        this.creatContact = creatContact;
    }

    @Transactional
    public String getVoting(String user, String externId, boolean value) {
        Optional<Voting> voting = notificationRepo.findVotingWithLetter(externId);
        if (voting.isEmpty()) return "Voting is ending";
        String reading = voting.get().getLetter().getNotReadingString();
        if (findUuidInInfo(reading, user)) {
            if (value) voting.get().setAccepts(voting.get().getAccepts() + 1);
            else voting.get().setRejects(voting.get().getRejects() + 1);
            if (ruleEndOfVoting(voting.get())) {
                Optional<String> read = removeUuidFromInfo(reading, user);
                if (read.isEmpty()) endOfVoting(voting.get());
                else {
                    voting.get().getLetter().setNotReadingString(read.get());
                    standardInfoHolder.removeMessageFromPerson(user, voting.get().getLetter());
                }
            } else endOfVoting(voting.get());
        }
        return "Voting is done";
    }

    @Transactional
    public String getContactChoice(String user, String externId, boolean value) {
        String[] personIs = externId.split("!");
        if (personIs.length != 2) return "Wrong answer";
        List<AloneNew> existsContactLetters = aloneNewRepo.getLetters(List.of(externId, personIs[1].concat("!").concat(user)));
        if (existsContactLetters.size() != 2) return "Wrong answer";
        Subject subject = (value) ? Subject.CONTACT_POSITIVE : Subject.CONTACT_NEGATIVE;
        for (AloneNew letter :
                existsContactLetters) {
            AbstractTranscripter transcripter = transcriptHolder.getTranscript(letter.getLocalisation());
            if (Objects.equals(letter.getExternId(), personIs[1])) {
                letter.setNotReadingString(getInfoStringFromStringUuids(Set.of(personIs[1])));
                letter.setAlreadyRead(false);
            }
            LetterLocal reserve = letter.getLetterLocalisations().stream().findFirst().orElseThrow(() -> new RuntimeException("corrupt info contact message"));
            letter.setPostProcess(true);
            letter.setSubject(transcripter.getTextSubject(subject));
            letter.setAttention(Attention.CONTACT_REQUESTER);
            letter.setTextInfo(localisationService.generateTextOfLetter(reserve.getTextInfo(), transcripter, subject, Attention.CONTACT_REQUESTER));
            letter.setCreationDate(new Timestamp(System.currentTimeMillis()));
            reserve.setSubject(subject.name());
        }
        aloneNewRepo.updateAll(existsContactLetters);
        for (AloneNew letter :
                existsContactLetters) {
            if (Objects.equals(letter.getExternId(), externId)) {
                Optional<AloneNewDto> inHolder = standardInfoHolder.getOnlineInfo().get(user).getIndividualNews().stream().filter(x -> Objects.equals(x.getExternId(), externId)).findFirst();
                inHolder.ifPresent(x -> {
                    correctionHolderLetter(x, letter);
                    if (x.getLocalisation() != letter.getLocalisation())
                        localisationService.getLetterDtoByInformer(x, x.getLocalisation());
                });
            } else {
                StandardInfo requesterInfo = standardInfoHolder.getOnlineInfo().get(personIs[1]);
                if (requesterInfo != null) {
                    Optional<AloneNewDto> inHolder = requesterInfo.getIndividualNews().stream().filter(x -> Objects.equals(x.getExternId(), personIs[1].concat(user))).findFirst();
                    if (inHolder.isPresent()) {
                        correctionHolderLetter(inHolder.get(), letter);
                        if (inHolder.get().getLocalisation() != letter.getLocalisation())
                            localisationService.getLetterDtoByInformer(inHolder.get(), inHolder.get().getLocalisation());
                    } else {
                        Optional<AloneNewDto> letterDto = localisationService.getLetterDtoTo(letter, Recipient.builder()
                                .localisation(requesterInfo.getLocalisation()).externUuid(personIs[1]).build(), null, true);
                        letterDto.ifPresent(x -> standardInfoHolder.addNewMessageToPerson(x, personIs[1]));
                    }
                }
            }
        }
        if (value)
            creatContact.add(List.of(ContactDto.builder().ownerId(user).relation(1).build(),
                    ContactDto.builder().ownerId(personIs[1]).relation(1).build()));
        return "answer is done";
    }

    private void correctionHolderLetter(AloneNewDto x, AloneNew letter) {
        x.setAttention(letter.getAttention());
        x.setAlreadyRead(false);
        x.setCreationDate(letter.getCreationDate());
        x.setSubject(letter.getSubject());
        x.setTextInfo(letter.getTextInfo());
        x.setPostProcess(true);
        x.getLetterLocals().forEach(y -> y.setSubject(letter.getSubject()));
    }

    private boolean ruleEndOfVoting(Voting voting) {
        return voting.getGuardSize() != (voting.getAccepts() + voting.getRejects()) && voting.getGuardSize() > 2 * Math.abs(voting.getAccepts() - voting.getRejects());
    }

    @Transactional
    public void endOfVoting(Voting voting) {
        List<AloneNew> lettersOfVoting = notificationRepo.getAllAloneNewWithSendTo(voting.getLetterExternId());
        if (lettersOfVoting == null || lettersOfVoting.isEmpty())
            throw new RuntimeException("linked letters with voting is absent");

        AloneNew requestLetter = lettersOfVoting.get(0);
        boolean isLink = requestLetter.getAttention() == Attention.LINK || requestLetter.getAttention() == Attention.LINK_REQUESTER;
        AbstractTranscripter transcripter = transcriptHolder.getTranscript(requestLetter.getLocalisation());
        String subject = transcripter.getTextSubject(Subject.END_VOTING);
        for (AloneNew forLinking :
                lettersOfVoting) {
            if (forLinking == null || forLinking.getTextInfo() == null)
                throw new RuntimeException("letter(s) of voting not found");
            Set<Recipient> recipients = forLinking.getSendTo();
            Set<Recipient> inHolder = new HashSet<>();
            for (Recipient guard :
                    recipients) {
                if (standardInfoHolder.getOnlineInfo().get(guard.getExternUuid()) != null) {
//                    standardInfoHolder.removeMessageFromPerson(guard.getExternUuid(),forLinking);
                    standardInfoHolder.getOnlineInfo().get(guard.getExternUuid()).removeNewMessage(aloneNewMapper.entityToDto(forLinking));
                    inHolder.add(guard);
                }
            }
            forLinking.setNotReadingString(forLinking.getSendTo().stream().map(Recipient::getExternUuid).collect(Collectors.joining(" ")));
            forLinking.setCreationDate(new Timestamp(System.currentTimeMillis()));
            forLinking.setAlreadyRead(false);
            forLinking.setPostProcess(true);
            forLinking.setSubject(subject);
            LetterLocal reserveLocal = forLinking.getLetterLocalisations().get(0);
            reserveLocal.setSubject(Subject.END_VOTING.name());
            forLinking.setTextInfo(localisationService.generateTextOfLetter(reserveLocal.getTextInfo(), transcripter, Subject.END_VOTING, forLinking.getAttention()));
            if (!inHolder.isEmpty()) for (Recipient guard :
                    inHolder) {
                standardInfoHolder.addNewMessageToPerson(localisationService.getLetterDtoTo(forLinking, guard, null, true).orElseThrow(), guard.getExternUuid());
            }
        }
        DirectiveGuards directive = DirectiveGuards.builder()
                .person(requestLetter.getExternId())
                .build();
        if (voting.getAccepts() >= voting.getRejects()) {
            if (isLink) directive.setOperation(KafkaOperation.EDIT);
            else directive.setOperation(KafkaOperation.ADD);
        } else {
            if (isLink) directive.setOperation(KafkaOperation.RENAME);
            else directive.setOperation(KafkaOperation.REMOVE);

        }
        votingRepo.delete(voting);
        votingDirective.add(directive);
    }
}

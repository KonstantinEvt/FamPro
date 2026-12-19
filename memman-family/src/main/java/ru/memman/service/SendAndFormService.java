package ru.memman.service;

import ru.memman.dtos.ContactDto;
import ru.memman.dtos.DirectiveGuards;
import ru.memman.entity.DeferredDirective;
import ru.memman.entity.Guard;
import ru.memman.entity.ShortFamilyMember;
import ru.memman.enums.*;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.*;

@Service
@Log4j2
public class SendAndFormService {
    private final LinkedList<DirectiveGuards> checkLevelDirective;
    private final LinkedList<DirectiveGuards> guardsLetters;
    private final LinkedList<List<ContactDto>> checkRelation;


    SendAndFormService(@Qualifier("checkLevelDirective") LinkedList<DirectiveGuards> checkLevelDirective,
                       @Qualifier("directiveGuards") LinkedList<DirectiveGuards> guardsLetters,

                       LinkedList<List<ContactDto>> checkRelation) {
        this.checkLevelDirective = checkLevelDirective;
        this.guardsLetters = guardsLetters;
        this.checkRelation = checkRelation;
    }

    /***
     * Форма отправки изменений CheckStatus персон в Storage модуль
     * @param tokenUser пользаватель инииатор изменений, NotNull, при линковании - Creator of Person
     * @param person основная персона изменений
     * @param position при наличии сопутствующих персон определяет CheckStatus основной персоны
     * @param operation пока тут Rename
     * @param changingPersons сопутствующие персоны изменений
     * @param checkStatus устанавлемый checkStatus для сопутствующих персон, если position null, то и для основной персоны
     */
    public void formDirectiveToStorageForChangeStatus(String tokenUser,
                                                      String person,
                                                      SwitchPosition position,
                                                      KafkaOperation operation, Set<String> changingPersons, CheckStatus checkStatus) {
        checkLevelDirective.add(DirectiveGuards.builder()
                .tokenUser(tokenUser)
                .operation(operation)
                .checkStatus(checkStatus)
                .switchPosition(position)
                .person(person)
                .guards(changingPersons)
                .build());
        log.info("Directive to storage for change CheckLevel is send");
    }

    /***
     * Отпрвка директивы в модуль Notification
     * @param userUuid отправитель-получатель
     * @param person тот, кто тронут
     * @param personInfo info о персоне
     * @param attention место влияния
     */
    public void sendAttentionToUser(String userUuid, String personInfo, ShortFamilyMember person, Attention attention, Localisation localisation) {
        DirectiveGuards directiveGuards = DirectiveGuards.builder()
                .created(new Timestamp(System.currentTimeMillis()))
                .tokenUser(userUuid)
                .operation(KafkaOperation.ADD)
                .localisation(Objects.requireNonNullElse(localisation,Localisation.RU))
                .info1(personInfo)
                .build();
        switch (attention) {
            case MODERATE -> {
                directiveGuards.setSubject(Subject.MODERATION_WARNING);
                directiveGuards.setSwitchPosition(SwitchPosition.MAIN);
            }
            case RIGHTS -> {
                directiveGuards.setSubject(Subject.RIGHTS);
                directiveGuards.setSwitchPosition(SwitchPosition.FATHER);
            }
            case LINK -> {
                if (person == null) {
                    directiveGuards.setSubject(Subject.LINK_NEGATIVE);
                } else {
                    directiveGuards.setPerson(personInfo);
                    directiveGuards.setSubject(Subject.LINK_POSITIVE);
                }
                directiveGuards.setSwitchPosition(SwitchPosition.PRIME);
            }
            default -> {
                directiveGuards.setSubject(Subject.UNKNOWN);
                directiveGuards.setSwitchPosition(SwitchPosition.CHILD);
            }
        }
        guardsLetters.add(directiveGuards);
    }

    public void sendVotingDirective(DeferredDirective directive, Set<String> guards) {
        DirectiveGuards directiveGuards = DirectiveGuards.builder()
                .id(directive.getUuid().toString())
                .created(directive.getCreated())
                .operation(KafkaOperation.EDIT)
                .guards(guards)
                .tokenUser(directive.getTokenUser())
                .switchPosition(directive.getSwitchPosition())
                .info1(directive.getDirectiveMember().getFullName())
                .info2(directive.getInfo())
                .localisation(Objects.requireNonNullElse(directive.getLocalisation(), Localisation.RU))
                .build();
        if (directive.getSwitchPosition() == SwitchPosition.BIRTH) directiveGuards.setSubject(Subject.LINK);
        else directiveGuards.setSubject(Subject.VOTING);
        guardsLetters.add(directiveGuards);
    }

    public void sendMultiAttention(String userUuid, String personInfo1, String personInfo2, String personInfo3, Subject subject, SwitchPosition switchPosition, Localisation localisation, Set<String> guards) {
        DirectiveGuards directiveGuards = DirectiveGuards.builder()
                .created(new Timestamp(System.currentTimeMillis()))
                .tokenUser(userUuid)
                .operation(KafkaOperation.RENAME)
                .localisation(Objects.requireNonNullElse(localisation,Localisation.RU))
                .info1(personInfo1)
                .info2(personInfo2)
                .info3(personInfo3)
                .subject(subject)
                .guards(guards)
                .switchPosition(switchPosition)
                .build();
        guardsLetters.add(directiveGuards);
    }
    public void sendChangeInStorageByNegative(DeferredDirective directive, String person) {
        checkLevelDirective.add(DirectiveGuards.builder()
                .tokenUser(directive.getTokenUser())
                .operation(KafkaOperation.EDIT)
                .switchPosition(directive.getSwitchPosition())
                .person(person)
                .build());
        log.info("Directive to storage for remove parent-child link is send");
    }

    public void sendContactRelativeStatus(List<ContactDto> contactDtoList){
        checkRelation.add(contactDtoList);
    }
}

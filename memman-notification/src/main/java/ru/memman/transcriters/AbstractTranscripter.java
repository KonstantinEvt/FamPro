package ru.memman.transcriters;

import ru.memman.enums.Relation;
import ru.memman.enums.Subject;
import ru.memman.enums.SwitchPosition;

import java.util.Map;

public interface AbstractTranscripter {
    String transcritWordToLocalisation(String str);

    String transcritWordFromLocalisation(String str);

    String getAbsentLocalisation();

    String getAbsent();

    String getElection();
    String getUnknown();
    String getUser();

    String getNotFound();

    String getRequest();

    String getRequestExist();

    String getIncorrectRequest();

    String getRequestIsDone();

    String getOut();

    String getClose();

    String empty();

    Map<String, String> getMatrixOfChange();

    String getTextSubject(Subject subject);

    Map<String, String> getMatrixOfTextGeneration();

    String getTextSwitchPosition(SwitchPosition switchPosition);

    String getAnd();

    String getRelation(Relation relation);
}

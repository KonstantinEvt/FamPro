package ru.memman.transcriters;

import ru.memman.enums.Relation;

public interface AbstractTranscripter {
    String transcritWordToLocalisation(String str);

    String transcritWordFromLocalisation(String str);

    String getSpecify(Relation relation);

    String getAbsent();

    String getDefaultShortInfo();

    String getDefaultInfo();
}

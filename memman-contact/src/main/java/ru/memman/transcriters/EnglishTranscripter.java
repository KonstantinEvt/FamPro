package ru.memman.transcriters;

import ru.memman.enums.Relation;

public class EnglishTranscripter implements AbstractTranscripter {

    @Override
    public String transcritWordToLocalisation(String str) {
        return str;
    }

    @Override
    public String transcritWordFromLocalisation(String str) {
        return str;
    }

    @Override
    public String getSpecify(Relation relation) {
        return relation.getCommit();
    }

    @Override
    public String getAbsent() {
        return "Anonymous";
    }

    @Override
    public String getDefaultShortInfo() {
        return "Contact annotation must be here";
    }

    @Override
    public String getDefaultInfo() {
        return "Contact information must be here";
    }
}


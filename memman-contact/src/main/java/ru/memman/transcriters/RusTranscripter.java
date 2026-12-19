package ru.memman.transcriters;

import com.ibm.icu.text.Transliterator;
import ru.memman.enums.Relation;
public class RusTranscripter implements AbstractTranscripter {


    private static final String RUSSIAN_LATIN_BGN = "Russian-Latin/BGN";
    private static final String LATIN_RUSSIAN_BGN = "Latin-Russian/BGN";

    @Override
    public String transcritWordToLocalisation(String str) {

        return Transliterator.getInstance(LATIN_RUSSIAN_BGN).transliterate(str);
    }
    @Override
    public String transcritWordFromLocalisation(String str) {
        return Transliterator.getInstance(RUSSIAN_LATIN_BGN).transliterate(str);
    }

    @Override
    public String getSpecify(Relation relation) {
        return relation.getRus();
    }

    @Override
    public String getAbsent() {
        return "Аноним";
    }

    @Override
    public String getDefaultShortInfo() {
        return "Здесь должна быть аннотация контакта";
    }

    @Override
    public String getDefaultInfo() {
        return "Здесь может быть описание контакта";
    }

}


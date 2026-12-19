package ru.memman.translators;

import com.ibm.icu.text.Transliterator;

public class Transcrit {


    public static final String CYRILLIC_TO_LATIN = "Belarusian-Latin/BGN";
//    public static final String LATIN_TO_CYRILLIC = "Latin-Latin_Belarusian";

    public static void main(String[] args) {
        String str = "Еўтушэнка Канстанцін Сяргеевіч";
        String str3 = "Евтушенко Константин Сергеевич";
        String str2 = "Yevtushenko Konstantin Sergeevich";
        Transliterator toLatinTrans = Transliterator.getInstance(CYRILLIC_TO_LATIN);
//        Transliterator toCyrillicTrans = toLatinTrans.getInverse();
//        String result = toLatinTrans.transliterate(str2);
        String result = toLatinTrans.transliterate(str3);
//        String result2 = toCyrillicTrans.transliterate(str2);
System.out.println(result);

    }
}


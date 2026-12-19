package ru.memman.transcriters;

import com.ibm.icu.text.Transliterator;
import ru.memman.enums.Attention;
import ru.memman.enums.Subject;

import java.util.AbstractMap;
import java.util.Map;

public class BlrTranscripter implements AbstractTranscripter {
    private static final String RUSSIAN_LATIN_BGN = "Russian-Latin/BGN";
    private static final String LATIN_RUSSIAN_BGN = "Latin-Russian/BGN";
    public final Map<String, String> matrixOfTextGeneration = Map.<String, String>ofEntries(
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE.name().concat("1"), "Уведзеная асноўная інфармацыя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE.name().concat("2"), "<br>адпавядае іншай персоны ў базе. Увод дадзеных адменены.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_HIDE.name().concat("1"), "Уведзеная асноўная інфармацыя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_HIDE.name().concat("2"), "<br>адпавядае альтэрнатыўнаму імя іншай персоны ў базе. Увод дадзеных адменены.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER.name().concat("1"), "Уведзенае альтэрнатыўнае імя: <br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER.name().concat("2"), "<br>ідэнтычна альтэрнатыўнаму імя іншай персоны ў базе. Дадзенае імя ігнаравана.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE.name().concat("1"), "Уведзенае альтэрнатыўнае імя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE.name().concat("2"), "<br>адпавядае іншай персоны ў базе. Дадзенае імя ігнаравана.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HARD.name().concat("1"), "Уведзенае або былое альтэрнатыўнае імя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HARD.name().concat("2"), "<br>у сукупнасці са змяненнем даты нараджэння ідэнтычна альтэрнатыўнаму імя іншай персоны ў базе. Увод дадзеных адменены.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE_HARD.name().concat("1"), "Уведзенае або былое альтэрнатыўнае імя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE_HARD.name().concat("2"), "<br>у сукупнасці са змяненнем даты нараджэння адпавядае іншай персоны ў базе. Увод дадзеных адменены.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.RIGHTS.name().concat("1"), "Вы не маеце правоў на дзеянні з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.RIGHTS.name().concat("2"), "<br>Увод дадзеных адменены."),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_CHILD.name().concat("1"), "Выяўлены дзіця:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_CHILD.name().concat("2"), "<br>знаходзіцца пад мадэрацыяй/галасаваннем. Увод дадзеных адменены. Паўтарыце вашу спробу пазней.<br><strong>ID</strong> дзіцяці:"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_FATHER.name().concat("1"), "Выяўлены бацька:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_FATHER.name().concat("2"), "<br>знаходзіцца пад мадэрацыяй/галасаваннем. Уведзеныя дадзеныя бацькі ігнаруюцца. Увядзіце гэтыя дадзеныя пазней.<br><strong>ID</strong> бацькі: "),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_MOTHER.name().concat("1"), "Выяўлены маці:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_MOTHER.name().concat("2"), "<br>знаходзіцца пад мадэрацыяй/галасаваннем. Уведзеныя дадзеныя маці ігнаруюцца. Увядзіце гэтыя дадзеныя пазней.<br><strong>ID</strong> маці:  "),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_WARNING.name().concat("1"), "Персона:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_WARNING.name().concat("2"), "<br>знаходзіцца на мадэрацыі / галасаванні. Увод дадзеных адменены. Паўтарыце вашу спробу пазней.<strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.LAST_UPDATE.name().concat("1"), "Персона:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LAST_UPDATE.name().concat("2"), "<br>паміж вашымі запытамі змянілася. Запыты перапыненыя. Паўтарыце іх спачатку.<strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_DATE.name().concat("1"), "Уведзеныя даты нараджэння бацькоў:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_DATE.name().concat("2"), "<br>не могуць адпавядаць рэчаіснасці. Дадзены блок ігнараваны."),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_SEX.name().concat("1"), "Памылка ў ўведзеным гендары персоны:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_SEX.name().concat("2"), "<br>Увод дадзеных адменены."),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_PARENTS.name().concat("1"), "Бацькі не могуць мець такія імёны:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_PARENTS.name().concat("2"), "<br>Увод дадзеных адменены."),
            new AbstractMap.SimpleEntry<>(Subject.VOTING.name().concat("1"), "Пачата галасаванне на наяўнасць узаемасувязі паміж:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING.name().concat("2"), "<br>і<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_OTHER.name().concat("1"), "Уведзенае альтэрнатыўнае імя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_OTHER.name().concat("2"), "<br>некарэктна."),
            new AbstractMap.SimpleEntry<>(Subject.LINK.name().concat("1"), "Вы запыталі Звязванне сябе з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK.name().concat("2"), "<br>Галасаванне пачата."),
            new AbstractMap.SimpleEntry<>(Subject.LINK_POSITIVE.name().concat("1"), "Паспяховае звязванне карыстальніка з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_POSITIVE.name().concat("2"), "<br>Віншаваць"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_NEGATIVE.name().concat("1"), "Звязванне карыстальніка з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_NEGATIVE.name().concat("2"), "<br>не ўдалося."),
            new AbstractMap.SimpleEntry<>(Subject.NOT_FULLY.name().concat("1"), "Уведзеная інфармацыя: <br>"),
            new AbstractMap.SimpleEntry<>(Subject.NOT_FULLY.name().concat("2"), "<br>няпоўны."),
            new AbstractMap.SimpleEntry<>("USER_NICK", "Карыстальнік з нікам <em>(на момант запыту)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>("USER_NICK1", "</strong> хацець "),
            new AbstractMap.SimpleEntry<>("USER_NICK2", "звязаць сябе з персонай:<br>"),
            new AbstractMap.SimpleEntry<>("USER_NICK3", "ўсталяваць роднасную сувязь паміж:<br>"),
            new AbstractMap.SimpleEntry<>("USER_NICK4", "ўсталяваць с Вамі кантакт"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name(), "Члены сям'і скончылі галасаванне па запыце карыстальніка з нікам <em>(на момант запыту)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("1"), "</strong> які хацеў "),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("2"), "звязаць сябя з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("3"), "ўсталяваць роднасную сувязь паміж:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.LINK_REQUESTER.name().concat("1"), "Члены сям'і скончылі галасаванне на вашу сувязь з персонай:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.LINK_REQUESTER.name().concat("2"), "<br>Чакайце вынік."),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_POSITIVE.name().concat("1"), "Члены сям'і пагадзіліся на запытаную сувязь паміж:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_POSITIVE.name().concat("2"), "<br>Праверце кантакты і сямейнае дрэва"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_NEGATIVE.name().concat("1"), "Члены сям'і адхілілі запытаную сувязь паміж:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_NEGATIVE.name().concat("2"), "<br>Поля сувязі(яў) ачышчаны"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT.name().concat("1"), "Вы запыталі кантант з карыстальнікам <em>(на момант запыту)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT.name().concat("2"), "</strong>. <br>Ён разглядае ваш запыт."),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_POSITIVE.name().concat("1"), "Кантакт з карыстальнікам: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_POSITIVE.name().concat("2"), "</strong> усталяваны.<br>Праверце кантакты."),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_NEGATIVE.name().concat("1"), "Кантакт з карыстальнікам: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_NEGATIVE.name().concat("2"), "</strong> адхілены."),
            new AbstractMap.SimpleEntry<>(Attention.VOTING_REQUESTER.name().concat("1"), "Члены сям'і скончылі галасаванне па Вашым запыце аб роднаснай сувязі паміж:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.VOTING_REQUESTER.name().concat("2"), "<br>Чакайце вынік.")
    );

    @Override
    public String transcritWordToLocalisation(String str) {

        return Transliterator.getInstance(LATIN_RUSSIAN_BGN).transliterate(str);
    }

    @Override
    public String transcritWordFromLocalisation(String str) {
        return Transliterator.getInstance(RUSSIAN_LATIN_BGN).transliterate(str);
    }

    @Override
    public String getAbsentLocalisation() {
        return "<em>(Гэта паведамленне не мае вашай лакалізацыі)</em><br>";
    }

    @Override
    public String getAbsent() {
        return "адсутным(і) у базе бацькамі:<br>";
    }

    @Override
    public String getRequestExist() {
        return "Запыт ужо здзейснены";
    }

    @Override
    public String getIncorrectRequest() {
        return "Няправільны запыт";
    }

    @Override
    public String getRequestIsDone() {
        return "Запыт апраўданы";
    }

    @Override
    public String getElection() {
        return "Вы пацвярджаеце падобнае дзеянне?";
    }

    @Override
    public String getUnknown() {
        return "<strong>Невядомы</strong>";
    }

    @Override
    public String getUser() {
        return "Карыстальнік";
    }

    @Override
    public String getNotFound() {
        return "Карыстальнік не знойдзены";
    }

    @Override
    public String getTextSubject(Subject subject) {
        return subject.getBlr();
    }

    @Override
    public Map<String, String> getMatrixOfTextGeneration() {
        return matrixOfTextGeneration;
    }

    @Override
    public String getAnd() {
        return " i ";
    }
}


package ru.memman.transcriters;

import com.ibm.icu.text.Transliterator;
import org.springframework.stereotype.Component;
import ru.memman.enums.Attention;
import ru.memman.enums.Relation;
import ru.memman.enums.Subject;
import ru.memman.enums.SwitchPosition;

import java.util.AbstractMap;
import java.util.Map;

public class RusTranscripter implements AbstractTranscripter {


    private static final String RUSSIAN_LATIN_BGN = "Russian-Latin/BGN";
    private static final String LATIN_RUSSIAN_BGN = "Latin-Russian/BGN";

    private final Map<String, String> matrixOfChange = Map.ofEntries(
            new AbstractMap.SimpleEntry<>("А", "аллея "),
            new AbstractMap.SimpleEntry<>("Ал", "аллея "),
            new AbstractMap.SimpleEntry<>("Аллея", "аллея "),

            new AbstractMap.SimpleEntry<>("Г", "город "),
            new AbstractMap.SimpleEntry<>("Гор", "город "),
            new AbstractMap.SimpleEntry<>("Город", "город "),

            new AbstractMap.SimpleEntry<>("Д", "дом "),
            new AbstractMap.SimpleEntry<>("Дом", "дом "),
            new AbstractMap.SimpleEntry<>("Дер", "деревня "),
            new AbstractMap.SimpleEntry<>("Деревня", "деревня "),

            new AbstractMap.SimpleEntry<>("К", "корпус "),
            new AbstractMap.SimpleEntry<>("Кор", "корпус "),
            new AbstractMap.SimpleEntry<>("Корп", "корпус "),
            new AbstractMap.SimpleEntry<>("Корпус", "корпус "),

            new AbstractMap.SimpleEntry<>("Кв", "квартира "),
            new AbstractMap.SimpleEntry<>("Квартира", "квартира "),

            new AbstractMap.SimpleEntry<>("Пос", "поселок "),
            new AbstractMap.SimpleEntry<>("Поселок", "поселок "),
            new AbstractMap.SimpleEntry<>("Посёлок", "поселок "),

            new AbstractMap.SimpleEntry<>("Пр", "проспект "),
            new AbstractMap.SimpleEntry<>("Просп", "проспект "),
            new AbstractMap.SimpleEntry<>("Проспект", "проспект "),
            new AbstractMap.SimpleEntry<>("Проезд", "проезд "),
            new AbstractMap.SimpleEntry<>("Пер", "переулок "),
            new AbstractMap.SimpleEntry<>("Переулок", "переулок "),

            new AbstractMap.SimpleEntry<>("У", "улица "),
            new AbstractMap.SimpleEntry<>("Ул", "улица "),
            new AbstractMap.SimpleEntry<>("Улица", "улица "),

            new AbstractMap.SimpleEntry<>("Ш", "шоссе "),
            new AbstractMap.SimpleEntry<>("Шос", "шоссе "),
            new AbstractMap.SimpleEntry<>("Шоссе", "шоссе "));

    public final Map<String, String> matrixOfTextGeneration = Map.ofEntries(
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE.name().concat("1"), "Введенная основная информация:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE.name().concat("2"), "<br>соответствует другой персоне в базе. Ввод данных отменен.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_HIDE.name().concat("1"), "Введенная основная информация:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_HIDE.name().concat("2"), "<br>соответствует альтернативному имени другой персоны в базе. Ввод данных отменен.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER.name().concat("1"), "Введенное альтернативное имя: <br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER.name().concat("2"), "<br>идентично альтернативному имени другой персоны в базе. Данное имя игнорировано.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE.name().concat("1"), "Введенное альтернативное имя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE.name().concat("2"), "<br>соответствует другой персоне в базе. Данное имя игнорировано.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HARD.name().concat("1"), "Введенное или бывшее альтернативное имя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HARD.name().concat("2"), "<br>в совокупности с изменением даты рождения идентично альтернативному имени другой персоны в базе. Ввод данных отменен.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE_HARD.name().concat("1"), "Введенное или бывшее альтернативное имя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.DUPLICATE_OTHER_HIDE_HARD.name().concat("2"), "<br>в совокупности с изменением даты рождения соответствует другой персоне в базе. Ввод данных отменен.<br><strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.RIGHTS.name().concat("1"), "Вы не имеете прав на действия с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.RIGHTS.name().concat("2"), "<br>Ввод данных отменен."),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_CHILD.name().concat("1"), "Обнаруженый ребенок:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_CHILD.name().concat("2"), "<br>находится под модерацией/голосованием. Ввод данных отменен. Повторите Вашу попытку позже.<br><strong>ID</strong> ребенка:"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_FATHER.name().concat("1"), "Обнаруженый отец:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_FATHER.name().concat("2"), "<br>находится под модерацией/голосованием. Введенные данные отца игнорированы. Введите эти данные позже.<br><strong>ID</strong> отца: "),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_MOTHER.name().concat("1"), "Обнаруженая мать:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_MOTHER.name().concat("2"), "<br>находится под модерацией/голосованием. Введенные данные матери игнорированы. Введите эти данные позже.<br><strong>ID</strong> матери:  "),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_WARNING.name().concat("1"), "Персона:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.MODERATION_WARNING.name().concat("2"), "<br>находится на модерации/голосовании. Ввод данных отменен. Повторите Вашу попытку позже.<strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.LAST_UPDATE.name().concat("1"), "Персона:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LAST_UPDATE.name().concat("2"), "<br>между Вашими запросами изменилась. Запросы прерваны. Повторите их сначала.<strong>ID</strong> персоны: "),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_DATE.name().concat("1"), "Введенные даты рождения родителей:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_DATE.name().concat("2"), "<br>не могут соответствовать действительности. Данный блок игнорирован."),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_SEX.name().concat("1"), "Ошибка в введенном поле персоны:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_SEX.name().concat("2"), "<br>Ввод данных отменен."),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_PARENTS.name().concat("1"), "Родители не могут иметь таковые имена:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_PARENTS.name().concat("2"), "<br>Ввод данных отменен."),
            new AbstractMap.SimpleEntry<>(Subject.VOTING.name().concat("1"), "Начато голосование на наличие взаимосвязи между:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING.name().concat("2"), "<br>и<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_OTHER.name().concat("1"), "Введенное альтернативное имя:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.WRONG_INFO_OTHER.name().concat("2"), "<br>некорректно."),
            new AbstractMap.SimpleEntry<>(Subject.LINK.name().concat("1"), "Вы запросили связывание себя с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK.name().concat("2"), "<br>Голосование начато."),
            new AbstractMap.SimpleEntry<>(Subject.LINK_POSITIVE.name().concat("1"), "Успешное связывание пользователя с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_POSITIVE.name().concat("2"), "<br>Поздравляем"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_NEGATIVE.name().concat("1"), "Cвязывание пользователя с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.LINK_NEGATIVE.name().concat("2"), "<br>не удалось."),
            new AbstractMap.SimpleEntry<>(Subject.NOT_FULLY.name().concat("1"), "Введенная информация: <br>"),
            new AbstractMap.SimpleEntry<>(Subject.NOT_FULLY.name().concat("2"), "<br>неполна."),
            new AbstractMap.SimpleEntry<>("USER_NICK", "Пользователь с ником <em>(на момент запроса)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>("USER_NICK1", "</strong> хочет "),
            new AbstractMap.SimpleEntry<>("USER_NICK2", "cвязать себя с персоной:<br>"),
            new AbstractMap.SimpleEntry<>("USER_NICK3", "установить родственную связь между:<br>"),
            new AbstractMap.SimpleEntry<>("USER_NICK4", "установить c Вами контакт"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name(), "Члены семьи закончили голосование по запросу пользователя с ником <em>(на момент запроса)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("1"), "</strong> который хотел "),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("2"), "cвязать сябя с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.END_VOTING.name().concat("3"), "установить родственную связь между:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.LINK_REQUESTER.name().concat("1"), "Члены семьи закончили голосование на Вашу связь с персоной:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.LINK_REQUESTER.name().concat("2"), "<br>Ждите результат."),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_POSITIVE.name().concat("1"), "Члены семьи согласились на запрашиваемую связь между:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_POSITIVE.name().concat("2"), "<br>Проверьте контакты и семейное древо"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_NEGATIVE.name().concat("1"), "Члены семьи отклонили запрашиваемую связь между:<br>"),
            new AbstractMap.SimpleEntry<>(Subject.VOTING_NEGATIVE.name().concat("2"), "<br>Поля связи(ей) очищены"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT.name().concat("1"), "Вы запросили контант с пользователем <em>(на момент запроса)</em>: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT.name().concat("2"), "</strong>. <br>Он рассматривает Ваш запрос."),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_POSITIVE.name().concat("1"), "Контакт с пользователем: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_POSITIVE.name().concat("2"), "</strong> установлен.<br>Проверьте контакты."),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_NEGATIVE.name().concat("1"), "Контакт с пользователем: <strong>"),
            new AbstractMap.SimpleEntry<>(Subject.CONTACT_NEGATIVE.name().concat("2"), "</strong> отклонен."),
            new AbstractMap.SimpleEntry<>(Attention.VOTING_REQUESTER.name().concat("1"), "Члены семьи закончили голосование по Вашему запроу о родственной связи между:<br>"),
            new AbstractMap.SimpleEntry<>(Attention.VOTING_REQUESTER.name().concat("2"), "<br>Ждите результат.")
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
        return "<em>(Это сообщение не имеет Вашей локализации)</em><br>";
    }

    @Override
    public String getAbsent() {
        return "отсутствующим(и) в базе родителями:<br>";
    }

    @Override
    public String getRequestExist() {
        return "Запрос уже совершен";
    }

    @Override
    public String getIncorrectRequest() {
        return "Неверный запрос";
    }

    @Override
    public String getRequestIsDone() {
        return "Запрос оправлен";
    }

    @Override
    public String getElection() {
        return "Вы подтверждаете подобное действие?";
    }

    @Override
    public String getUnknown() {
        return "<strong>Неизестный</strong>";
    }

    @Override
    public String getUser() {
        return "Пользователь";
    }

    @Override
    public String getNotFound() {
        return "Пользователь не найден";
    }

    @Override
    public String getRequest() {
        return "Ваш запрос ";
    }

    @Override
    public String getOut() {
        return "Информация отсутствует";
    }

    @Override
    public String getClose() {
        return "Скрыто";
    }

    @Override
    public String empty() {
        return "<пусто>";
    }

    @Override
    public Map<String, String> getMatrixOfChange() {
        return matrixOfChange;
    }

    @Override
    public String getTextSubject(Subject subject) {
        return subject.getRus();
    }

    @Override
    public Map<String, String> getMatrixOfTextGeneration() {
        return matrixOfTextGeneration;
    }

    @Override
    public String getTextSwitchPosition(SwitchPosition switchPosition) {
        return switchPosition.getRus();
    }

    @Override
    public String getAnd() {
        return " и ";
    }

    @Override
    public String getRelation(Relation relation) {
        return relation.getRus();
    }

}


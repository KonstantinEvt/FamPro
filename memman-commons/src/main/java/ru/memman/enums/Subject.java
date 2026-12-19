package ru.memman.enums;

public enum Subject {
    RIGHTS("Rights problem","Отсутствуют права", "Адсутнічаюць правы"),
    MODERATION_WARNING("Moderation warning","Предупреждение о модерации", "Папярэджанне аб мадэрацыі"),
    MODERATION_FATHER("Moderation warning","Предупреждение о модерации", "Папярэджанне аб мадэрацыі"),
    MODERATION_MOTHER("Moderation warning","Предупреждение о модерации", "Папярэджанне аб мадэрацыі"),
    MODERATION_CHILD("Moderation warning","Предупреждение о модерации", "Папярэджанне аб мадэрацыі"),
    LAST_UPDATE("Person changed","Персона изменена", "Персона зменена"),
    DUPLICATE("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    DUPLICATE_HIDE("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    DUPLICATE_OTHER("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    DUPLICATE_OTHER_HIDE("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    DUPLICATE_OTHER_HARD("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    DUPLICATE_OTHER_HIDE_HARD("Duplicate information", "Дубликат информации", "Дублікат інфармацыі"),
    WRONG_INFO_PARENTS("Wrong information","Неверная информация", "Няправільная інфармацыя"),
    WRONG_INFO_SEX("Wrong information","Неверная информация", "Няправільная інфармацыя"),
    WRONG_INFO_DATE("Wrong information","Неверная информация", "Няправільная інфармацыя"),
    WRONG_INFO_OTHER("Wrong information","Неверная информация", "Няправільная інфармацыя"),
    VOTING("Voting","Голосование", "Галасаваньне"),
    LINK("Linking","Связывание", "Звязванне"),
    END_VOTING("Voting is ended","Голосование завершено", "Галасаванне завершана"),
    LINK_POSITIVE("Positive linking","Успешное связывание", "Паспяховае звязванне"),
    LINK_NEGATIVE("Negative linking","Неудачное связывание", "Няўдалае звязванне"),
    UNKNOWN("Unknown operation","Операция неизвестна", "Аперацыя невядомая"),
    VOTING_POSITIVE("Relation is setup","Родственная связь установлена", "Роднасная сувязь ўстаноўлена"),
    VOTING_NEGATIVE("Relation rejected","Родственная связь отклонена", "Роднасная сувязь адхіленая"),
    CONTACT("Contact request","Запрос контакта", "Запыт кантакту"),
    CONTACT_NEGATIVE("Contact reject","Контакт отклонен", "Кантакт адхілены"),
    CONTACT_POSITIVE("Contact accept","Контакт установлен", "Кантакт усталяваны"),
    NOT_FULLY("Information not fully","Информация не полна", "Інфармацыя не поўная");



    private final String commit;
    private final String rusCommit;
    private final String blrCommit;
    Subject(String commit, String rusCommit, String blrCommit){
        this.commit=commit;
        this.rusCommit=rusCommit;
        this.blrCommit = blrCommit;
    }
    public String getCommit() {
        return commit;
    }
    public String getRus() {
        return rusCommit;
    }
    public String getBlr() {
        return blrCommit;
    }
}

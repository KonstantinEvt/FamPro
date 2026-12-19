package ru.memman.enums;

public enum Relation {
    PERSON("Person", "Персона", "Персона"),
    PARENT("Parent", "Родитель", "Бацькі"),
    MOTHER("Mother", "Мать", "Маці"),
    FATHER("Father", "Отец","Бацька"),
    GRANDMOTHER("Grandmother", "Бабушка","Бабуля"),
    GRANDFATHER("Grandfather", "Дедушка","Дзядуля"),
    BROTHER("Brother", "Брат","Брат"),
    SISTER("Sister", "Сестра","Сястра"),
    HALF_BROTHER_BY_FATHER("Half brother by father", "Единокровный брат","Адзінакроўны брат"),
    HALF_BROTHER_BY_MOTHER("Half brother by mother", "Единоутробный брат", "Единоутробный брат"),
    HALF_SISTER_BY_FATHER("Half sister by father", "Единокровная сестра", "Адзінакроўная сястра"),
    HALF_SISTER_BY_MOTHER("Half sister by mother", "Единоутробная сестра", "Единоутробная сестра"),
    CHILD("Child", "Ребенок", "Дзіця"),
    DAUGHTER("Daughter", "Дочь", "Дачка"),
    SON("Son", "Сын", "Сын"),
    UNCLE("Uncle", "Дядя", "Дзядзька"),
    AUNT("Aunt", "Тетя", "Цётка"),
    NEPHEW("Nephew", "Племянник", "Пляменнік"),
    NIECE("Niece", "Племянница", "Пляменніца"),
    HALF_NEPHEW_BY_FATHER("Half nephew by father", "Единокровный племянник", "Адзінакроўны пляменнік"),
    HALF_NEPHEW_BY_MOTHER("Half nephew by mother", "Единоутробный племянник", "Единоутробный пляменнік"),
    HALF_NIECE_BY_FATHER("Half niece by father", "Единокровная племянница", "Аднакроўная пляменніца"),
    HALF_NIECE_BY_MOTHER("Half niece by mother", "Единоутробная племянница", "Единоутробная пляменніца"),
    HALF_UNCLE_BY_FATHER("Half uncle by father", "Единокровный дядя", "Адзінакроўны дзядзька"),
    HALF_UNCLE_BY_MOTHER("Half uncle by mother", "Единоутробный дядя", "Единоутробный дзядзька"),
    HALF_AUNT_BY_FATHER("Half aunt by father", "Единокровная тетя", "Адзінакроўная цётка"),
    HALF_AUNT_BY_MOTHER("Half aunt by mother", "Единоутробная тетя", "Единоутробная цётка"),
    ANCESTOR("Ancestor", "Предок", "Продак"),
    DESCENDANT("Descendant", "Потомок", "Нашчадак"),
    RELATIVE("Relative", "Родственник", "Сваяк"),
    GRANDSON("Grandson","Внук", "Унук"),
    GRANDDAUGHTER("Granddaughter","Внучка", "Унучка"),
    UNKNOWN("Unknown","Неизвестно", "Невядомы"),
    OTHER("Free relation", "Другая связь", "Іншая сувязь");


    private final String commit;
    private final String rusCommit;
    private final String blrCommit;

    Relation(String commit, String rus, String blr) {
        this.commit = commit;
        this.rusCommit = rus;
        this.blrCommit = blr;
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

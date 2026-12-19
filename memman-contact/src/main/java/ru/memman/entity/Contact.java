package ru.memman.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.memman.enums.Localisation;
import ru.memman.enums.Relation;
import ru.memman.enums.SecretLevel;

import java.sql.Date;
import java.sql.Timestamp;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class Contact {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner")
    private RealMen owner;

    @ManyToOne(fetch = FetchType.LAZY)
    private RealMen person;

    @OneToMany(mappedBy = "contact", cascade = {CascadeType.PERSIST,CascadeType.MERGE,CascadeType.REMOVE, CascadeType.DETACH})
    private Set<ContactLocal> locals;

    @Column(name = "person_uuid")
    private String personUuid;

    @Column(name = "contact_photo")
    private boolean contactPhoto;

    @Column(name = "prefer_contact_photo")
    private boolean preferContactPhoto;

    @Column(name = "prefer_contact_phone")
    private boolean preferContactPhone;

    @Column(name = "prefer_contact_email")
    private boolean preferContactEmail;

    @Column(name = "prefer_contact_birthday")
    private boolean preferContactBirthday;

    @Column(name = "prefer_contact_name")
    private boolean preferContactName;

    @Column(name = "contact_email")
    private String email;

    @Column(name = "contact_phone")
    private String phone;

    @Column(name = "contact_name")
    private String name;

    @Column(name = "contact_info")
    private String info;

    @Column(name = "origin")
    private boolean origin;

    @Column(name = "deleted")
    private boolean deleted;

//    @Column(name = "justDelete")
//    private boolean justDelete;

    @Column(name = "birthday")
    private Date birthday;

    @Column(name = "short_info")
    private String shortInfo;

    @Column(name = "last_time_use")
    private Timestamp lastTimeUse;

    @Enumerated(EnumType.STRING)
    @Column(name = "relation")
    private SecretLevel relation;

    @Enumerated(EnumType.STRING)
    @Column(name = "specify")
    private Relation specify;

    @Transient
    private boolean change;

    @Column(name = "exist_localisation")
    private boolean existLocalisation;

    @Column(name = "localisation")
    @Enumerated(EnumType.STRING)
    private Localisation localisation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Contact contact = (Contact) o;
        return contactPhoto == contact.contactPhoto && preferContactPhoto == contact.preferContactPhoto && preferContactPhone == contact.preferContactPhone && preferContactEmail == contact.preferContactEmail && preferContactBirthday == contact.preferContactBirthday && preferContactName == contact.preferContactName && origin == contact.origin && deleted == contact.deleted && change == contact.change && existLocalisation == contact.existLocalisation && Objects.equals(uuid, contact.uuid) && Objects.equals(locals, contact.locals) && Objects.equals(personUuid, contact.personUuid) && Objects.equals(email, contact.email) && Objects.equals(phone, contact.phone) && Objects.equals(name, contact.name) && Objects.equals(info, contact.info) && Objects.equals(birthday, contact.birthday) && Objects.equals(shortInfo, contact.shortInfo) && Objects.equals(lastTimeUse, contact.lastTimeUse) && relation == contact.relation && specify == contact.specify && localisation == contact.localisation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}

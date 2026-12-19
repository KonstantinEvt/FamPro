package ru.memman.entity;

import jakarta.persistence.*;
import lombok.*;
import ru.memman.enums.Localisation;

import java.util.Objects;
import java.util.UUID;

@Entity
@RequiredArgsConstructor
@AllArgsConstructor
@Setter
@Getter
@Builder
public class ContactLocal {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contact")
    private Contact contact;

    @Column(name = "origin")
    private boolean origin;

    @Column(name = "contact_name")
    private String name;

    @Column(name = "contact_info")
    private String info;

    @Column(name = "short_info")
    private String shortInfo;

    @Column(name = "localisation")
    @Enumerated(EnumType.STRING)
    private Localisation localisation;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        ContactLocal that = (ContactLocal) o;
        return origin == that.origin && Objects.equals(uuid, that.uuid) && Objects.equals(name, that.name) && Objects.equals(info, that.info) && Objects.equals(shortInfo, that.shortInfo) && localisation == that.localisation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
}

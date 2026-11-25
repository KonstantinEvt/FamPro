package ru.memman.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;
import java.util.UUID;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@ToString
@Setter
@Getter
@Builder
public class Voting {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "letter")
    private AloneNew letter;

    @Column(name="letter_extern_id")
    String letterExternId;

    @Column(name="guard_size")
    private int guardSize;

    @Column(name="rejects")
    private int rejects;

    @Column(name="accepts")
    private int accepts;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Voting voting = (Voting) o;
        return guardSize == voting.guardSize && rejects == voting.rejects && accepts == voting.accepts && Objects.equals(uuid, voting.uuid) && Objects.equals(letter, voting.letter) && Objects.equals(letterExternId, voting.letterExternId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(uuid);
    }
//    @ManyToMany(cascade = CascadeType.MERGE)
//    @JoinTable(name = "voting_recipient",
//            joinColumns = @JoinColumn(name = "voting_id", referencedColumnName = "uuid"),
//            inverseJoinColumns = @JoinColumn(name = "recipient_id", referencedColumnName = "id"))
//    private Set<Recipient> recipients;
}

package ru.memman.entity;

import ru.memman.enums.Localisation;
import ru.memman.enums.SwitchPosition;
import jakarta.persistence.*;
import lombok.*;

import java.sql.Timestamp;
import java.util.Set;
import java.util.UUID;

@Entity
@NoArgsConstructor
@Setter
@Getter
@ToString
@AllArgsConstructor
@Builder
public class DeferredDirective {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(name = "created")
    private Timestamp created;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "directive_member")
    private ShortFamilyMember directiveMember;

    @OneToMany(mappedBy = "directive", cascade = {CascadeType.REMOVE})
    private Set<DirectiveMember> directiveMembers;

    @Column(name = "info_link")
    private String info;

    @Column(name = "tokenUser")
    private String tokenUser;

    @Enumerated(EnumType.STRING)
    private SwitchPosition switchPosition;

    @Enumerated(EnumType.STRING)
    private Localisation localisation;

    @Column(name = "directiveKeeper")
    private UUID directiveKeeper;

    @Column(name = "logNameUser")
    private String logNameUser;
}

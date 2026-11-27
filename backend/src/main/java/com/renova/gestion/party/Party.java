package com.renova.gestion.party;

import com.renova.gestion.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "parties")
@Getter
@Setter
@NoArgsConstructor
public class Party extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 40)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PartyType type;

    @Column(nullable = false, length = 180)
    private String nom;

    @Column(name = "personne_contact", length = 150)
    private String personneContact;

    @Column(length = 180)
    private String email;

    @Column(length = 40)
    private String telephone;

    @Column(length = 255)
    private String adresse;

    @Column(length = 100)
    private String ville;

    @Column(length = 100)
    private String pays = "Cameroun";

    @Column(name = "numero_contribuable", length = 60)
    private String numeroContribuable;

    @Column(length = 1000)
    private String notes;

    @Column(nullable = false)
    private boolean actif = true;
}

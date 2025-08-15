package com.gesmarche.eclipsebackend.equipement;

import com.gesmarche.eclipsebackend.infrastructure.Infrastructure;
import jakarta.persistence.*;

@Entity
@Table(name = "equipements")
public class Equipement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column
    private String description;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String statut;

    @Column
    private String occupant;

    @Column
    private Integer redevance;

    @ManyToOne(optional = false)
    @JoinColumn(name = "infrastructure_id")
    private Infrastructure infrastructure;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getOccupant() { return occupant; }
    public void setOccupant(String occupant) { this.occupant = occupant; }
    public Integer getRedevance() { return redevance; }
    public void setRedevance(Integer redevance) { this.redevance = redevance; }
    public Infrastructure getInfrastructure() { return infrastructure; }
    public void setInfrastructure(Infrastructure infrastructure) { this.infrastructure = infrastructure; }
}



package com.gesmarche.eclipsebackend.equipement;

import com.gesmarche.eclipsebackend.infrastructure.Infrastructure;
import com.gesmarche.eclipsebackend.infrastructure.InfrastructureRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipements")
@CrossOrigin
public class EquipementController {

    private final EquipementRepository repository;
    private final InfrastructureRepository infrastructureRepository;

    public EquipementController(EquipementRepository repository, InfrastructureRepository infrastructureRepository) {
        this.repository = repository;
        this.infrastructureRepository = infrastructureRepository;
    }

    @GetMapping
    public ResponseEntity<?> getAll() {
        try {
            List<Equipement> equipements = repository.findAll();
            return ResponseEntity.ok(equipements);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération des équipements: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return repository.findById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "Équipement non trouvé avec l'ID: " + id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération de l'équipement: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','SUPERVISOR')")
    public ResponseEntity<?> create(@RequestBody Equipement data) {
        try {
            // Validation des données
            if (data == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Les données de l'équipement sont requises"));
            }
            
            // Validation du nom
            if (data.getNom() == null || data.getNom().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nom de l'équipement est requis"));
            }
            
            // Validation du statut et de l'occupant
            if ("Occupé".equals(data.getStatut()) && (data.getOccupant() == null || data.getOccupant().trim().isEmpty())) {
                return ResponseEntity.badRequest().body(Map.of("message", "Un occupant est requis pour un équipement avec statut 'Occupé'"));
            }
            
            // Validation de l'infrastructure
            if (data.getInfrastructure() == null || data.getInfrastructure().getId() == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "L'infrastructure est requise"));
            }
            
            Infrastructure infra = infrastructureRepository.findById(data.getInfrastructure().getId()).orElse(null);
            if (infra == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "L'infrastructure spécifiée n'existe pas"));
            }
            data.setInfrastructure(infra);
            
            Equipement savedEquipement = repository.save(data);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedEquipement);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la création de l'équipement: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','SUPERVISOR')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Equipement data) {
        // Validation des données
        if (data == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Les données de l'équipement sont requises"));
        }
        
        // Validation du nom
        if (data.getNom() == null || data.getNom().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("message", "Le nom de l'équipement est requis"));
        }
        
        // Validation du statut et de l'occupant
        if ("Occupé".equals(data.getStatut()) && (data.getOccupant() == null || data.getOccupant().trim().isEmpty())) {
            return ResponseEntity.badRequest().body(Map.of("message", "Un occupant est requis pour un équipement avec statut 'Occupé'"));
        }
        
        return repository.findById(id)
                .map(existing -> {
                    try {
                        existing.setNom(data.getNom());
                        existing.setDescription(data.getDescription());
                        existing.setType(data.getType());
                        existing.setStatut(data.getStatut());
                        existing.setOccupant(data.getOccupant());
                        existing.setRedevance(data.getRedevance());
                        
                        // Validation et mise à jour de l'infrastructure
                        if (data.getInfrastructure() != null && data.getInfrastructure().getId() != null) {
                            Infrastructure infra = infrastructureRepository.findById(data.getInfrastructure().getId()).orElse(null);
                            if (infra == null) {
                                return ResponseEntity.badRequest().body(Map.of("message", "L'infrastructure spécifiée n'existe pas"));
                            }
                            existing.setInfrastructure(infra);
                        } else if (data.getInfrastructure() == null) {
                            return ResponseEntity.badRequest().body(Map.of("message", "L'infrastructure est requise"));
                        }
                        
                        return ResponseEntity.ok(repository.save(existing));
                    } catch (Exception e) {
                        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(Map.of("message", "Erreur lors de la mise à jour de l'équipement: " + e.getMessage()));
                    }
                })
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Équipement non trouvé avec l'ID: " + id)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            if (!repository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Équipement non trouvé avec l'ID: " + id));
            }
            repository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Équipement supprimé avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la suppression de l'équipement: " + e.getMessage()));
        }
    }
}



package com.gesmarche.eclipsebackend.infrastructure;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/infrastructures")
@CrossOrigin
public class InfrastructureController {

    private final InfrastructureRepository repository;

    public InfrastructureController(InfrastructureRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        try {
            List<Infrastructure> infrastructures = repository.findAll();
            return ResponseEntity.ok(infrastructures);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération des infrastructures: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) {
        try {
            return repository.findById(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "Infrastructure non trouvée avec l'ID: " + id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la récupération de l'infrastructure: " + e.getMessage()));
        }
    }

    @PostMapping
    @PreAuthorize("hasAnyAuthority('ADMIN','SUPERVISOR')")
    public ResponseEntity<?> create(@RequestBody Infrastructure infra) {
        try {
            // Validation des données
            if (infra == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Les données de l'infrastructure sont requises"));
            }
            
            // Validation du nom
            if (infra.getNom() == null || infra.getNom().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nom de l'infrastructure est requis"));
            }
            
            // Validation du type
            if (infra.getType() == null || infra.getType().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le type de l'infrastructure est requis"));
            }
            
            // Validation du statut
            if (infra.getStatut() == null || infra.getStatut().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le statut de l'infrastructure est requis"));
            }
            
            // Validation de la zone
            if (infra.getZone() == null || infra.getZone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "La zone de l'infrastructure est requise"));
            }
            
            // Validation des coordonnées géographiques
            if (infra.getLatitude() != null && (infra.getLatitude() < -90 || infra.getLatitude() > 90)) {
                return ResponseEntity.badRequest().body(Map.of("message", "La latitude doit être comprise entre -90 et 90"));
            }
            
            if (infra.getLongitude() != null && (infra.getLongitude() < -180 || infra.getLongitude() > 180)) {
                return ResponseEntity.badRequest().body(Map.of("message", "La longitude doit être comprise entre -180 et 180"));
            }
            
            infra.setId(null); // Assurer qu'il s'agit d'une création
            Infrastructure savedInfra = repository.save(infra);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedInfra);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la création de l'infrastructure: " + e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ADMIN','SUPERVISOR')")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Infrastructure infra) {
        try {
            // Validation des données
            if (infra == null) {
                return ResponseEntity.badRequest().body(Map.of("message", "Les données de l'infrastructure sont requises"));
            }
            
            // Validation du nom
            if (infra.getNom() == null || infra.getNom().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le nom de l'infrastructure est requis"));
            }
            
            // Validation du type
            if (infra.getType() == null || infra.getType().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le type de l'infrastructure est requis"));
            }
            
            // Validation du statut
            if (infra.getStatut() == null || infra.getStatut().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Le statut de l'infrastructure est requis"));
            }
            
            // Validation de la zone
            if (infra.getZone() == null || infra.getZone().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "La zone de l'infrastructure est requise"));
            }
            
            return repository.findById(id)
                    .map(existing -> {
                        try {
                            existing.setNom(infra.getNom());
                            existing.setType(infra.getType());
                            existing.setStatut(infra.getStatut());
                            existing.setZone(infra.getZone());
                            existing.setAdresse(infra.getAdresse());
                            existing.setLatitude(infra.getLatitude());
                            existing.setLongitude(infra.getLongitude());
                            return ResponseEntity.ok(repository.save(existing));
                        } catch (Exception e) {
                            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                    .body(Map.of("message", "Erreur lors de la mise à jour de l'infrastructure: " + e.getMessage()));
                        }
                    })
                    .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("message", "Infrastructure non trouvée avec l'ID: " + id)));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors du traitement de la requête: " + e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            if (!repository.existsById(id)) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("message", "Infrastructure non trouvée avec l'ID: " + id));
            }
            repository.deleteById(id);
            return ResponseEntity.ok(Map.of("message", "Infrastructure supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Erreur lors de la suppression de l'infrastructure: " + e.getMessage()));
        }
    }
}




package com.sesame.produits;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitRepository repository;

    public ProduitController(ProduitRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public List<Produit> lister(
            @RequestParam(required = false) String nom) {

        if (nom == null || nom.trim().isEmpty()) {
            return repository.findAll();
        }

        return repository.findByNomContainingIgnoreCase(nom);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Produit> trouver(
            @PathVariable Long id) {

        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Produit> creer(
            @Valid @RequestBody Produit produit) {
        produit.setId(null);

        Produit nouveau = repository.save(produit);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(nouveau);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Produit> modifier(
            @PathVariable Long id,
            @Valid @RequestBody Produit produit) {

        return repository.findById(id)
                .map(existant -> {

                    existant.setNom(produit.getNom());
                    existant.setPrix(produit.getPrix());
                    existant.setStock(produit.getStock());

                    Produit modifie = repository.save(existant);

                    return ResponseEntity.ok(modifie);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimer(
            @PathVariable Long id) {

        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}

package com.monentreprise.exemple.produit;

import java.net.URI;
import java.util.List;

// Point de migration Boot 3 : javax.validation -> jakarta.validation
import javax.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService service;
    private final ProduitMapper mapper;

    public ProduitController(ProduitService service, ProduitMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public List<ProduitDto> lister() {
        return mapper.toDtos(service.lister());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProduitDto> trouver(@PathVariable("id") Long id) {
        return service.trouver(id)
                .map(mapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProduitDto> creer(@Valid @RequestBody ProduitDto dto) {
        Produit cree = service.creer(mapper.toEntity(dto));
        return ResponseEntity
                .created(URI.create("/api/produits/" + cree.getId()))
                .body(mapper.toDto(cree));
    }
}

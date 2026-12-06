package com.bank.virement.app;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bank.virement.api.StatutVirement;
import com.bank.virement.api.VirementRequest;
import com.bank.virement.api.VirementResponse;
import com.bank.virement.domain.VirementService;

// MIGRATION : javax.validation.Valid -> jakarta.validation.Valid
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/virements")
public class VirementController {

    private final VirementService service;

    public VirementController(VirementService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<VirementResponse> emettre(@Valid @RequestBody VirementRequest demande) {
        VirementResponse reponse = service.executer(demande);
        HttpStatus statut = reponse.getStatut() == StatutVirement.ACCEPTE
                ? HttpStatus.CREATED
                : HttpStatus.UNPROCESSABLE_ENTITY;
        return ResponseEntity.status(statut).body(reponse);
    }
}

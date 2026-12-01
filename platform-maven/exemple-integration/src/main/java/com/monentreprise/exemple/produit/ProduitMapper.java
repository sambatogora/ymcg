package com.monentreprise.exemple.produit;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

/**
 * Vérifie que le processeur MapStruct (version fournie par le parent)
 * tourne bien à la compilation : l'implémentation est générée dans
 * target/generated-sources/annotations.
 */
@Mapper(componentModel = "spring")
public interface ProduitMapper {

    ProduitDto toDto(Produit produit);

    List<ProduitDto> toDtos(List<Produit> produits);

    @Mapping(target = "id", ignore = true)
    Produit toEntity(ProduitDto dto);
}

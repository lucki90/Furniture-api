package pl.lucki.furniture_api.domain.material;

import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;
import pl.lucki.furniture_api.domain.material.dto.BoardVariantDto;
import pl.lucki.furniture_api.domain.material.dto.MaterialDto;
import pl.lucki.furniture_api.domain.material.dto.MaterialTypeDto;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.BoardVariantEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.material.MaterialTypeEntity;
import pl.lucki.furniture_api.infrastructure.persistence.entity.user.AppUserEntity;

@Component
@RequiredArgsConstructor
public class EntityDtoMapper {

    private final ModelMapper mapper;

    /* =======================
       MaterialType
     ======================= */

    public MaterialTypeDto toDto(MaterialTypeEntity entity) {
        return mapper.map(entity, MaterialTypeDto.class);
    }

    public MaterialTypeEntity toEntity(MaterialTypeDto dto) {
        return mapper.map(dto, MaterialTypeEntity.class);
    }

    /* =======================
       Material
     ======================= */

    public MaterialDto toDto(MaterialEntity entity) {
        MaterialDto dto = mapper.map(entity, MaterialDto.class);
        dto.setMaterialTypeId(entity.getMaterialType().getId());
        return dto;
    }

    public MaterialEntity toEntity(MaterialDto dto, MaterialTypeEntity materialType) {
        MaterialEntity entity = mapper.map(dto, MaterialEntity.class);
        entity.setMaterialType(materialType);
        return entity;
    }

    /* =======================
       BoardVariant
     ======================= */

    public BoardVariantDto toDto(BoardVariantEntity entity) {
        BoardVariantDto dto = mapper.map(entity, BoardVariantDto.class);
        dto.setMaterialId(entity.getMaterial().getId());
        dto.setCreatedBy(
                entity.getCreatedBy() != null ? entity.getCreatedBy().getId() : null
        );
        return dto;
    }

    public BoardVariantEntity toEntity(
            BoardVariantDto dto,
            MaterialEntity material,
            AppUserEntity createdBy
    ) {
        BoardVariantEntity entity = mapper.map(dto, BoardVariantEntity.class);
        entity.setMaterial(material);
        entity.setCreatedBy(createdBy);
        return entity;
    }

    // VeneerVariant przeniesiony do component_variant (ComponentService)
}

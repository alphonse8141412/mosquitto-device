package com.faal.mappers;

import com.faal.entities.MemoryValueEntity;
import com.faal.model.MemoryValueDto;
import org.mapstruct.Mapper;

/**
 * Mapper for the entity {@link MemoryValueEntity} and its DTO {@link MemoryValueDto}.
 */
@Mapper(componentModel = "spring", uses = {})
public interface MemoryValueMapper extends EntityMapper<MemoryValueDto, MemoryValueEntity> {

}

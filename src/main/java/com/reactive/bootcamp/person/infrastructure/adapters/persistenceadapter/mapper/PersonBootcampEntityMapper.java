package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonBootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PersonBootcampEntityMapper {

    @Mapping(target = "id", ignore = true)
    PersonBootcampEntity toEntity(Long personId, Long bootcampId);
}
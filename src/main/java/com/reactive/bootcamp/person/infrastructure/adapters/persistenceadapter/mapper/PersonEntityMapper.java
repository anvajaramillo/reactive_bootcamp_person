package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder.PersonEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PersonEntityMapper {

    Person toModel(PersonEntity entity);

    PersonEntity toEntity(Person person);
}
package com.reactive.bootcamp.person.infrastructure.entrypoints.rest.mapper;

import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.domain.model.PersonBootcamps;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonRequest;
import com.reactive.bootcamp.person.infrastructure.entrypoints.rest.dto.PersonResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PersonMapper {

    @Mapping(target = "person", source = "request")
    PersonBootcamps toModel(PersonRequest request);

    @Mapping(target = "id", ignore = true)
    Person toPerson(PersonRequest request);

    @Mapping(target = "id", source = "person.id")
    @Mapping(target = "name", source = "person.name")
    @Mapping(target = "email", source = "person.email")
    @Mapping(target = "age", source = "person.age")
    PersonResponse toResponse(PersonBootcamps personBootcamps);
}
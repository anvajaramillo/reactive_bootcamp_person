package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.mapper;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.domain.model.Person;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.BootcampPersonDetailEntity;
import com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.PersonBootcampEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PersonBootcampEntityMapper {

    @Mapping(target = "id", ignore = true)
    PersonBootcampEntity toEntity(Long personId, Long bootcampId);

    @Mapping(target = "id", source = "personId")
    Person toPerson(BootcampPersonDetailEntity entity);

    BootcampPeople toBootcampPeople(Long bootcampId, List<Person> people);
}
package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.mapper;

import com.reactive.bootcamp.person.domain.model.Bootcamp;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.bootcamp.dto.BootcampResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface BootcampResponseMapper {

    Bootcamp toModel(BootcampResponse response);
}
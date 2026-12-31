package com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.mapper;

import com.reactive.bootcamp.person.domain.model.BootcampPeople;
import com.reactive.bootcamp.person.infrastructure.adapters.webclientadapter.report.dto.BootcampPeopleRequest;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface BootcampPeopleMapper {

    List<BootcampPeopleRequest> toRequests(List<BootcampPeople> bootcampPeople);
}
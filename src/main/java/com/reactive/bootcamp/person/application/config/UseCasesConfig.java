package com.reactive.bootcamp.person.application.config;

import com.reactive.bootcamp.person.domain.api.PersonBootcampsServicePort;
import com.reactive.bootcamp.person.domain.spi.BootcampGateway;
import com.reactive.bootcamp.person.domain.spi.PersonBootcampsPersistencePort;
import com.reactive.bootcamp.person.domain.spi.ReportGateway;
import com.reactive.bootcamp.person.domain.usecase.PersonBootcampsUseCase;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCasesConfig {

    @Bean
    public PersonBootcampsServicePort personBootcampsServicePort(
            PersonBootcampsPersistencePort personBootcampsPersistencePort, BootcampGateway bootcampGateway,
            ReportGateway reportGateway) {
        return new PersonBootcampsUseCase(personBootcampsPersistencePort, bootcampGateway, reportGateway);
    }
}
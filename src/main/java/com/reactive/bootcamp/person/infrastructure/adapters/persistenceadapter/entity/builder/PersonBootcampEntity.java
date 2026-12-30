package com.reactive.bootcamp.person.infrastructure.adapters.persistenceadapter.entity.builder;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table("person_bootcamp")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PersonBootcampEntity {

    @Id
    private Long id;
    private Long personId;
    private Long bootcampId;
}
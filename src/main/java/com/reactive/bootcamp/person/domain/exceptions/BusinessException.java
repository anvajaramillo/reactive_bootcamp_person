package com.reactive.bootcamp.person.domain.exceptions;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;
import lombok.Getter;

@Getter
public class BusinessException extends ProcessorException {

    private final String param;

    public BusinessException(TechnicalMessage technicalMessage, String message, String param) {
        super(message, technicalMessage);
        this.param = param;
    }
}
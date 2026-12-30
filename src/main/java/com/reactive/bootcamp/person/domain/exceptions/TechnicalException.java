package com.reactive.bootcamp.person.domain.exceptions;

import com.reactive.bootcamp.person.domain.enums.TechnicalMessage;

public class TechnicalException extends ProcessorException {

    public TechnicalException(Throwable cause, TechnicalMessage technicalMessage) {
        super(cause, technicalMessage);
    }
}
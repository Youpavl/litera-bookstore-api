package com.litera.bookstore.exception;

import org.springframework.http.HttpStatus;

/** 409 — дія суперечить бізнес-правилам (не можна видалити, недопустимий перехід статусу тощо). */
public class BusinessRuleException extends ApiException {

    public BusinessRuleException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}

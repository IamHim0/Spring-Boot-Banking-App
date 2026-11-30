package com.cfkiatong.springbootbankingapp.exception.business;

import org.springframework.http.HttpStatus;

import java.util.UUID;

public class TransactionNotFoundException extends BusinessException {
    public TransactionNotFoundException(UUID id) {
        super("The transaction with id '" + id + "' does not exist");
    }

    public HttpStatus getStatus() {
        return HttpStatus.NOT_FOUND;
    }
}

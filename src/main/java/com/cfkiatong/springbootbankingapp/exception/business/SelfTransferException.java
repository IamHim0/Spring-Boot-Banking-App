package com.cfkiatong.springbootbankingapp.exception.business;

import org.springframework.http.HttpStatus;

public class SelfTransferException extends BusinessException {

    public SelfTransferException() {
        super("Source and target accounts must be different");
    }

    public HttpStatus getStatus() {
        return HttpStatus.UNPROCESSABLE_CONTENT;
    }

}

package com.cfkiatong.springbootbankingapp.dto.response;

import com.cfkiatong.springbootbankingapp.dto.AccountStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record AccountResponse(UUID accountId, String accountOwner, BigDecimal balance, AccountStatus accountStatus) {

}
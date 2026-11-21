package net.elhimar.tp4axon.dto;

import net.elhimar.tp4axon.enums.AccountStatus;

public record UpdateAccountStatusRequestDTO(String accountId, AccountStatus status) {}

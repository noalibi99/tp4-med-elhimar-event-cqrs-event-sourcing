package net.elhimar.tp4axon.dto;

import net.elhimar.tp4axon.query.entities.Account;
import net.elhimar.tp4axon.query.entities.AccountOperation;

import java.util.List;

public record AccountStatementResponseDTO(Account account, List<AccountOperation> operations) {}

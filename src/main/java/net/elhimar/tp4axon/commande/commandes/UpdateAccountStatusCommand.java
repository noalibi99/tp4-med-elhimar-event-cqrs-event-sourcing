package net.elhimar.tp4axon.commande.commandes;

import lombok.AllArgsConstructor;
import lombok.Getter;
import net.elhimar.tp4axon.enums.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor

public class UpdateAccountStatusCommand {
    @TargetAggregateIdentifier
    private String id;
    private AccountStatus status;
}

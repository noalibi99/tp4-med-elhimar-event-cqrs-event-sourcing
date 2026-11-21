package net.elhimar.tp4axon.query.repository;

import net.elhimar.tp4axon.query.entities.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, String> {
}

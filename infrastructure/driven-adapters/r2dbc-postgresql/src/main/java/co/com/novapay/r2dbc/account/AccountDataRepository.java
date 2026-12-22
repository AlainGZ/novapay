package co.com.novapay.r2dbc.account;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;

import java.util.UUID;

public interface AccountDataRepository extends ReactiveCrudRepository<AccountData, UUID> {
}

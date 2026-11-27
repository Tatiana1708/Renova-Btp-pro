package com.renova.gestion.cash;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashAccountRepository extends JpaRepository<CashAccount, Long> {

    List<CashAccount> findAllByOrderByNomAsc();

    long countByActifTrue();
}

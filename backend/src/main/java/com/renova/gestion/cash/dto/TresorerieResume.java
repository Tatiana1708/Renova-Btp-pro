package com.renova.gestion.cash.dto;

import java.math.BigDecimal;
import java.util.List;

public record TresorerieResume(
        List<CashAccountResponse> comptes,
        BigDecimal soldeTotal,
        BigDecimal recettesMois,
        BigDecimal depensesMois
) {
}

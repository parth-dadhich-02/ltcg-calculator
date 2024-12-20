package com.mutualFund.ltcg_calculator.Repository;

import com.mutualFund.ltcg_calculator.entity.ExitLoadEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface ExitLoadRepository extends JpaRepository<ExitLoadEntity, String> {
    // Custom query methods (optional)

    @Query("SELECT eld.exitLoadTime FROM ExitLoadEntity eld WHERE eld.isin = :isin")
    Optional<String> findExitLoadDetails(@Param("isin") String isin);
}

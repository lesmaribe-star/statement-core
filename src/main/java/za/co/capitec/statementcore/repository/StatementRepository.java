package za.co.capitec.statementcore.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import za.co.capitec.statementcore.model.data.StatementEntity;

import java.time.LocalDate;
import java.util.Optional;

public interface StatementRepository extends JpaRepository<StatementEntity, Long> {

    /**
     * Finds a statement entity based on the provided customer ID, from date, and to date.
     *
     * @param customerId the ID of the customer for whom the statement is being searched
     * @param fromDate   the starting date of the statement period
     * @param toDate     the ending date of the statement period
     * @return an Optional containing the found StatementEntity if it exists, or an empty Optional if not found
     */
    Optional<StatementEntity> findByCustomerIdAndFromDateAndToDate(
            String customerId,
            LocalDate fromDate,
            LocalDate toDate
    );

    /**
     * Finds a statement entity based on the provided statement ID.
     *
     * @param statementId the unique identifier of the statement
     * @return an Optional containing the found StatementEntity if it exists, or an empty Optional if not found
     */
    Optional<StatementEntity> findByStatementId(String statementId);
}

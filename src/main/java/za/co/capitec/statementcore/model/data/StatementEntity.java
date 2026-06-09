package za.co.capitec.statementcore.model.data;

import jakarta.persistence.*;
import lombok.*;
import za.co.capitec.statementcore.model.StatementStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "statement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatementEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "statement_id", length = 36, nullable = false, unique = true, updatable = false)
    private String statementId;

    @Column(name = "customer_id", nullable = false, length = 64)
    private String customerId;

    @Column(name = "from_date", nullable = false)
    private LocalDate fromDate;

    @Column(name = "to_date", nullable = false)
    private LocalDate toDate;

    @Column(name = "storage_path", nullable = false, length = 512)
    private String storagePath;

    @Column(name = "file_size_bytes", nullable = false)
    private long fileSizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private StatementStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
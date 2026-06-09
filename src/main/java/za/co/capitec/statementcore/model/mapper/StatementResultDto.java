package za.co.capitec.statementcore.model.mapper;

import java.net.URI;
import java.time.LocalDateTime;

public record StatementResultDto (String statementId,
                                  URI downloadUrl,
                                  LocalDateTime expiresAt) {
}

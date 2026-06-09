package za.co.capitec.statementcore.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import za.co.capitec.statementcore.model.mapper.StatementResultDto;
import za.co.statement.core.model.StatementResponse;

@Mapper(componentModel = "spring")
public interface StatementMapper {

    @Mapping(source = "statementId", target = "statementId")
    @Mapping(source = "downloadUrl", target = "downloadUrl")
    @Mapping(source = "expiresAt",   target = "expiresAt")
    StatementResponse toResponse(StatementResultDto result);
}

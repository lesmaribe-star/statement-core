package za.co.capitec.statementcore.model;

import za.co.statement.core.model.StatementRequest;

public enum StatementDeliveryMethod {
    ONLINE,
    EMAIL;

    public static StatementDeliveryMethod fromApiEnum(StatementRequest.DeliveryMethodEnum apiMethod) {
        return switch (apiMethod) {
            case ONLINE -> ONLINE;
            case EMAIL -> EMAIL;
            default -> throw new IllegalArgumentException("Unsupported delivery method: " + apiMethod);
        };
    }
}

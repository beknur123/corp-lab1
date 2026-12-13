package dto;

public record ErrorResponse(
    String code,
    String message,
    String correlationId
) {}
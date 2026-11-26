package com.bellasoft.api.exception;

import java.time.LocalDateTime;
import java.util.List;

/** Formato único de respuesta cuando algo sale mal. */
public record ApiError(LocalDateTime fecha, int estado, String error, String mensaje, List<String> detalles) {
}

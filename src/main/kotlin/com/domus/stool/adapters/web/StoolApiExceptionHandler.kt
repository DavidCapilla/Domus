package com.domus.stool.adapters.web

import com.domus.stool.adapters.web.dto.ApiErrorResponse
import com.domus.stool.application.exception.NotFoundException
import com.domus.stool.application.exception.ValidationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice(basePackages = ["com.domus.stool.adapters.web"])
class StoolApiExceptionHandler {

    @ExceptionHandler(ValidationException::class)
    fun handleValidation(exception: ValidationException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.badRequest().body(
            ApiErrorResponse(
                message = exception.message ?: "Validation failed",
                field = exception.field,
            ),
        )

    @ExceptionHandler(NotFoundException::class)
    fun handleNotFound(exception: NotFoundException): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ApiErrorResponse(message = exception.message ?: "Not found"),
        )

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleRequestValidation(exception: MethodArgumentNotValidException): ResponseEntity<ApiErrorResponse> {
        val fieldError = exception.bindingResult.fieldErrors.firstOrNull()
        return ResponseEntity.badRequest().body(
            ApiErrorResponse(
                message = fieldError?.defaultMessage ?: "Validation failed",
                field = fieldError?.field,
            ),
        )
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException::class)
    fun handleTypeMismatch(exception: MethodArgumentTypeMismatchException): ResponseEntity<ApiErrorResponse> {
        val name = exception.name ?: "parameter"
        return ResponseEntity.badRequest().body(
            ApiErrorResponse(
                message = "Invalid value for '$name'",
                field = name,
            ),
        )
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadableRequest(): ResponseEntity<ApiErrorResponse> =
        ResponseEntity.badRequest().body(
            ApiErrorResponse(message = "Malformed request body"),
        )
}

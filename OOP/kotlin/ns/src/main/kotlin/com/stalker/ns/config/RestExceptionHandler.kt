package com.stalker.ns.config

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class RestExceptionHandler {

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleConflict(): ResponseEntity<Map<String, String>> =
    ResponseEntity.status(HttpStatus.CONFLICT)
    .body(mapOf("error" to "Нарушение ограничений БД: дубликат имени или есть связанные записи"))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(e: MethodArgumentNotValidException): ResponseEntity<Map<String, String?>> =
    ResponseEntity.badRequest()
    .body(e.bindingResult.fieldErrors.associate { it.field to it.defaultMessage })
}

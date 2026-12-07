
package com.shopwise.product.controller;

import com.shopwise.product.exception.DuplicateSkuException;
import com.shopwise.product.exception.ProductNotFoundException;

import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.HttpRequestMethodNotSupportedException;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ApiExceptionHandler {

 private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);


 // Common ProblemDetail builder
 private ProblemDetail problem( HttpStatus status,String title, String detail,
                                HttpServletRequest request) {
     ProblemDetail response = ProblemDetail.forStatusAndDetail(status, detail);
     response.setTitle(title);
     response.setInstance(URI.create(request.getRequestURI()));

     return response;
 }

 // 404 - Product not found
 @ExceptionHandler(ProductNotFoundException.class)
 public ProblemDetail notFound( ProductNotFoundException e, HttpServletRequest request) {

  return problem(HttpStatus.NOT_FOUND, "Product not found",
          e.getMessage(),  request  );
 }

 // 409 - Duplicate SKU
 @ExceptionHandler(DuplicateSkuException.class)
 public ProblemDetail duplicate(DuplicateSkuException e,HttpServletRequest request) {

  return problem(HttpStatus.CONFLICT,"Duplicate SKU",
          e.getMessage(),request);
 }

 // 400 - Bean validation errors
 @ExceptionHandler(MethodArgumentNotValidException.class)
 public ProblemDetail validation(
         MethodArgumentNotValidException e,
         HttpServletRequest request) {

  List<String> errors = e.getBindingResult()
          .getFieldErrors()
          .stream()
          .map(error ->
                  error.getField() + ": " + error.getDefaultMessage())
          .collect(Collectors.toList());

  ProblemDetail response = problem(
          HttpStatus.BAD_REQUEST,
          "Validation failed",
          "One or more request fields contain invalid values.",
          request
  );

  response.setProperty("errors", errors);

  return response;
 }

 // 400 - Invalid JSON request body
 @ExceptionHandler(HttpMessageNotReadableException.class)
 public ProblemDetail invalidJson(
         HttpMessageNotReadableException e,
         HttpServletRequest request) {

  return problem(
          HttpStatus.BAD_REQUEST,
          "Invalid request body",
          "The request body is missing or contains invalid JSON.",
          request
  );
 }

 // 400 - Missing request parameter
 @ExceptionHandler(MissingServletRequestParameterException.class)
 public ProblemDetail missingParameter(
         MissingServletRequestParameterException e,
         HttpServletRequest request) {

  return problem(
          HttpStatus.BAD_REQUEST,
          "Missing request parameter",
          "Required parameter is missing: " + e.getParameterName(),
          request
  );
 }

 // 405 - Unsupported HTTP method
 @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
 public ProblemDetail methodNotAllowed(
         HttpRequestMethodNotSupportedException e,
         HttpServletRequest request) {

  return problem(
          HttpStatus.METHOD_NOT_ALLOWED,
          "Method not allowed",
          "The requested HTTP method is not supported for this endpoint.",
          request
  );
 }

 // 409 - Database constraint violation
 @ExceptionHandler(DataIntegrityViolationException.class)
 public ProblemDetail integrity(
         DataIntegrityViolationException e,
         HttpServletRequest request) {

  log.warn("Database integrity violation", e);

  return problem(
          HttpStatus.CONFLICT,
          "Data integrity violation",
          "The request conflicts with existing data or database constraints.",
          request
  );
 }

 // 500 - Unexpected application error
 @ExceptionHandler(Exception.class)
 public ProblemDetail internalError(
         Exception e,
         HttpServletRequest request) {

  log.error("Unexpected error while processing request", e);

  return problem(
          HttpStatus.INTERNAL_SERVER_ERROR,
          "Internal server error",
          "An unexpected error occurred. Please contact support if the problem persists.",
          request
  );
 }

}

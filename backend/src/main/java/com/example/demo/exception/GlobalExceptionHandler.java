package com.example.demo.exception;

import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    public record ApiError(String code,String message,Map<String,String> fieldErrors){}

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiError> handleApi(ApiException ex){
        return ResponseEntity.status(ex.getStatus()).body(new ApiError(ex.getCode(),ex.getMessage(),ex.getFieldErrors()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleConflict(DataIntegrityViolationException ex){
        if(!(ex.getCause() instanceof ConstraintViolationException cause)) return internalError();
        String key = cause.getConstraintName();
        if(key==null) return internalError();

        // kabhi MySQL table ka naam bhi bhejta hai, last dot ke baad wali key chahiye
        key = key.substring(key.lastIndexOf('.')+1);
        if(key.equals("uq_users_email")){
            String message = "This email is already registered.";
            return handleApi(new ApiException(HttpStatus.CONFLICT,"EMAIL_TAKEN",message,Map.of("email",message)));
        }
        if(key.equals("uq_categories_ws_name")){
            return handleApi(new ApiException(HttpStatus.CONFLICT,"CATEGORY_NAME_TAKEN",
                    "Category name already exists.",Map.of("name","Choose a different category name.")));
        }
        if(key.equals("uq_members_ws_user")) return handleApi(ApiException.alreadyMember());
        if(key.equals("uq_tickets_one_active_per_user")) return handleApi(ApiException.agentBusy());
        return internalError();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex){
        Map<String,String> errors = new LinkedHashMap<>();
        for(var f : ex.getBindingResult().getFieldErrors()){
            errors.putIfAbsent(f.getField(),f.getDefaultMessage());
        }
        return handleApi(ApiException.validation(errors));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleOther(Exception ex){
        if(ex instanceof AuthenticationException){
            return error(HttpStatus.UNAUTHORIZED,"UNAUTHORIZED","Please sign in.");
        }
        if(ex instanceof AccessDeniedException){
            return error(HttpStatus.FORBIDDEN,"FORBIDDEN","Access denied.");
        }
        if(ex instanceof HttpMessageNotReadableException){
            return error(HttpStatus.BAD_REQUEST,"INVALID_REQUEST","Expected a valid JSON request.");
        }
        if(ex instanceof ErrorResponse response && response.getStatusCode() instanceof HttpStatus status
                && status.is4xxClientError()){
            return error(status,status.name(),status.getReasonPhrase());
        }
        return internalError();
    }

    private ResponseEntity<ApiError> error(HttpStatus status,String code,String message){
        return ResponseEntity.status(status).body(new ApiError(code,message,Map.of()));
    }

    private ResponseEntity<ApiError> internalError(){
        return error(HttpStatus.INTERNAL_SERVER_ERROR,"INTERNAL_ERROR","Something went wrong.");
    }
}

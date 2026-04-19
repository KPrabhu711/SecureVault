package com.securevault.controller;

import com.securevault.exception.MalformedQrException;
import com.securevault.exception.ResourceNotFoundException;
import com.securevault.exception.UnauthorizedActionException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ResourceNotFoundException.class, MalformedQrException.class, UnauthorizedActionException.class, IllegalArgumentException.class})
    public String handleKnown(RuntimeException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/general";
    }

    @ExceptionHandler(Exception.class)
    public String handleUnknown(Exception ex, Model model) {
        model.addAttribute("message", "An unexpected error occurred while processing the request.");
        return "error/general";
    }
}

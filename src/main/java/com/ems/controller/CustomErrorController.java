package com.ems.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.webmvc.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping({ "/error", "/403" })
    public String handleError(HttpServletRequest request, Model model) {
        int statusCode = resolveStatusCode(request);
        HttpStatus status = HttpStatus.resolve(statusCode);
        String reasonPhrase = (status != null) ? status.getReasonPhrase() : "Unexpected Error";

        String requestedUri = (String) request.getAttribute(RequestDispatcher.ERROR_REQUEST_URI);
        if (requestedUri == null) {
            requestedUri = request.getRequestURI();
        }

        // Default values for any uncommon error code
        String title = reasonPhrase;
        String message = "An unexpected error occurred while processing your request. Please try again.";
        String icon = "bi-exclamation-circle";
        String color = "secondary";

        switch (statusCode) {
            case 400 -> {
                title = "Bad Request";
                message = "The request could not be understood by the server due to invalid syntax or parameters.";
                icon = "bi-exclamation-triangle";
                color = "warning";
            }
            case 401 -> {
                title = "Unauthorized";
                message = "You need to sign in to access this resource.";
                icon = "bi-lock";
                color = "warning";
            }
            case 403 -> {
                title = "Access Denied";
                message = "You don't have permission to view this page or perform this action.";
                icon = "bi-shield-exclamation";
                color = "danger";
            }
            case 404 -> {
                title = "Page Not Found";
                message = "The page or resource you are looking for doesn't exist or has been moved.";
                icon = "bi-compass";
                color = "info";
            }
            case 405 -> {
                title = "Method Not Allowed";
                message = "This HTTP action is not supported for the requested URL.";
                icon = "bi-slash-circle";
                color = "warning";
            }
            case 408 -> {
                title = "Request Timeout";
                message = "The server timed out waiting for the request. Please try again.";
                icon = "bi-hourglass-split";
                color = "warning";
            }
            case 500 -> {
                title = "Internal Server Error";
                message = "Something went wrong on our end. Please try again later or contact support.";
                icon = "bi-bug";
                color = "danger";
            }
            case 503 -> {
                title = "Service Unavailable";
                message = "The application is temporarily unavailable. Please try again in a moment.";
                icon = "bi-cloud-slash";
                color = "danger";
            }
            default -> {
                if (statusCode >= 500) {
                    icon = "bi-bug";
                    color = "danger";
                } else if (statusCode >= 400) {
                    icon = "bi-exclamation-triangle";
                    color = "warning";
                }
            }
        }

        model.addAttribute("statusCode", statusCode);
        model.addAttribute("errorTitle", title);
        model.addAttribute("errorMessage", message);
        model.addAttribute("errorIcon", icon);
        model.addAttribute("errorColor", color);
        model.addAttribute("requestedPath", requestedUri);
        model.addAttribute("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));

        return "error/error";
    }

    private int resolveStatusCode(HttpServletRequest request) {
        if ("/403".equals(request.getRequestURI())) {
            return HttpStatus.FORBIDDEN.value();
        }
        Object statusAttr = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        if (statusAttr != null) {
            try {
                return Integer.parseInt(statusAttr.toString());
            } catch (NumberFormatException ignored) {
                return HttpStatus.INTERNAL_SERVER_ERROR.value();
            }
        }
        return HttpStatus.INTERNAL_SERVER_ERROR.value();
    }
}
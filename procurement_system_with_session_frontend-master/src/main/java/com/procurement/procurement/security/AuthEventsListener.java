package com.procurement.procurement.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.security.authentication.event.AuthenticationFailureBadCredentialsEvent;
import org.springframework.security.authentication.event.AuthenticationSuccessEvent;
import org.springframework.stereotype.Component;

@Component
public class AuthEventsListener {

    private final Logger logger = LoggerFactory.getLogger(AuthEventsListener.class);

    @EventListener
    public void handleAuthSuccess(AuthenticationSuccessEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        logger.info("Authentication success: {}", principal);
    }

    @EventListener
    public void handleAuthFailure(AuthenticationFailureBadCredentialsEvent event) {
        Object principal = event.getAuthentication().getPrincipal();
        logger.warn("Authentication failure for user: {}", principal);
    }
}

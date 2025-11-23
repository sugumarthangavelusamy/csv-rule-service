package com.example.ruleservice.exception

class RulePublishingException extends RuntimeException {
    RulePublishingException(String message) {
        super(message)
    }

    RulePublishingException(String message, Throwable cause) {
        super(message, cause)
    }
}

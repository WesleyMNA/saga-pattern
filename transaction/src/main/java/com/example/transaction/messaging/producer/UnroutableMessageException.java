package com.example.transaction.messaging.producer;

class UnroutableMessageException extends IllegalStateException {

    UnroutableMessageException(String message) {
        super(message);
    }
}

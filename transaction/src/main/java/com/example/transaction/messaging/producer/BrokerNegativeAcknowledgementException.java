package com.example.transaction.messaging.producer;

class BrokerNegativeAcknowledgementException extends IllegalStateException {

    BrokerNegativeAcknowledgementException(String message) {
        super(message);
    }
}

package com.technova.notificationlab.sender;

/**
 * Abstraction for outbound notification channels (Email, SMS, etc.).
 */
public interface NotificationSender {

    String channel();

    String send(String recipient, String message);
}

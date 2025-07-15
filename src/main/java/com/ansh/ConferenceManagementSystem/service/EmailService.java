package com.ansh.ConferenceManagementSystem.service;

public interface EmailService {

    public void sendEmail(String to, String subject, String body);
}

package com.tournament.manager.models;

public class RegisteredPlayer extends Player {

    private static final long serialVersionUID = 1L;

    private String contact;
    private String email;
    private String receiptPath;

    public RegisteredPlayer(
            String name,
            String contact,
            String email,
            String receiptPath) {

        super(name);
        this.contact = contact;
        this.email = email;
        this.receiptPath = receiptPath;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    public String getReceiptPath() {
        return receiptPath;
    }

    @Override
    public String getDetails() {
        return name + " | " + contact + " | " + email;
    }

    // FIX: Removed the UnsupportedOperationException placeholder 
    // and correctly returned the contact string.
    public String getContactNo() {
        return contact;
    }
}
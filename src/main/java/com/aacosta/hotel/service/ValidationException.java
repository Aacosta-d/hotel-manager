package com.aacosta.hotel.service;

import com.aacosta.hotel.I18n;

/** A business rule was broken. The message is written for the person using the app. */
public class ValidationException extends RuntimeException {

    private final String text;
    private final transient Object[] args;

    public ValidationException(String text, Object... args) {
        super(text);
        this.text = text;
        this.args = args;
    }

    @Override
    public String getLocalizedMessage() {
        return I18n.t(text, args);
    }
}

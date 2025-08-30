package com.doj.enums;

public enum LanguageType {
    ME("ME"), HDU("HDU"), POJ("POJ");

    private final String value;

    LanguageType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}

package com.doj.enums;

public enum IssueStatus {
    SUBMITTED(0, "已提交"),
    PENDING(1, "待解决"),
    IN_PROGRESS(2, "解决中"),
    RESOLVED(3, "已解决"),
    CLOSED(4, "已关闭");

    private final int value;
    private final String label;

    IssueStatus(int value, String label) {
        this.value = value;
        this.label = label;
    }

    public int getValue() {
        return value;
    }

    public String getLabel() {
        return label;
    }

    public static IssueStatus fromValue(int value) {
        for (IssueStatus status : IssueStatus.values()) {
            if (status.value == value) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown IssueStatus value: " + value);
    }
}

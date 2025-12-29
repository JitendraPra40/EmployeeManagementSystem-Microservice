package com.antsskill.auth_service.enums;

public enum Role {
    USER,
    ADMIN,
    HR,
    MANAGER;

    public String getAuthority() {
        return "ROLE_" + this.name();
    }
}

package org.com.camerquiz.security;

import lombok.Getter;

@Getter
public enum Permission {

    // ─── USER ────────────────────────────────────────────────────────
    USER_CREATE("user:create"),
    USER_READ("user:read"),
    USER_UPDATE("user:update"),
    USER_DELETE("user:delete"),

    // ─── QUIZ ────────────────────────────────────────────────────────
    QUIZ_CREATE("quiz:create"),
    QUIZ_READ("quiz:read"),
    QUIZ_UPDATE("quiz:update"),
    QUIZ_DELETE("quiz:delete"),
    QUIZ_VALIDATE("quiz:validate"),

    // ─── QUESTION ────────────────────────────────────────────────────
    QUESTION_CREATE("question:create"),
    QUESTION_READ("question:read"),
    QUESTION_UPDATE("question:update"),
    QUESTION_DELETE("question:delete"),

    // ─── CATEGORY ────────────────────────────────────────────────────
    CATEGORY_CREATE("category:create"),
    CATEGORY_READ("category:read"),
    CATEGORY_UPDATE("category:update"),
    CATEGORY_DELETE("category:delete"),

    // ─── DIFFICULTY ──────────────────────────────────────────────────
    DIFFICULTY_CREATE("difficulty:create"),
    DIFFICULTY_READ("difficulty:read"),
    DIFFICULTY_UPDATE("difficulty:update"),
    DIFFICULTY_DELETE("difficulty:delete"),

    // ─── PARTY ───────────────────────────────────────────────────────
    PARTY_CREATE("party:create"),
    PARTY_READ("party:read"),
    PARTY_UPDATE("party:update"),
    PARTY_DELETE("party:delete"),

    // ─── GAIN ────────────────────────────────────────────────────────
    GAIN_CREATE("gain:create"),
    GAIN_READ("gain:read"),
    GAIN_UPDATE("gain:update"),
    GAIN_DELETE("gain:delete"),

    // ─── RESPONSE ────────────────────────────────────────────────────
    RESPONSE_CREATE("response:create"),
    RESPONSE_READ("response:read"),
    RESPONSE_UPDATE("response:update"),
    RESPONSE_DELETE("response:delete"),

    // ─── RESSOURCE ───────────────────────────────────────────────────
    RESSOURCE_CREATE("ressource:create"),
    RESSOURCE_READ("ressource:read"),
    RESSOURCE_UPDATE("ressource:update"),
    RESSOURCE_DELETE("ressource:delete");

    private final String permission;

    Permission(String permission) {
        this.permission = permission;
    }
}

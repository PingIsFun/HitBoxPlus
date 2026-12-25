package io.github.pingisfun.hitboxplus.config;

public enum HitboxPattern {
    FULL("Full"),
    DOTTED("Dotted");

    private final String displayName;

    HitboxPattern(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}

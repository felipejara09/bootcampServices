package com.example.bootcamp.domain.constants;

public final class DomainConstants {

    public static final int MAX_NAME_LENGTH = 50;
    public static final int MAX_DESCRIPTION_LENGTH = 90;
    public static final int MIN_CAPABILITIES = 1;
    public static final int MAX_CAPABILITIES = 4;
    public static final int MIN_DURATION_WEEKS = 1;
    public static final int CAPABILITY_NONE = 0;

    private DomainConstants() {
        throw new IllegalStateException("Utility class");
    }
}

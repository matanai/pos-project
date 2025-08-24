package com.example.pos.constant;

/**
 * Shared header and environment constants
 */
public final class Constant {

    private Constant() {}

    /**
     * Custom HTTP headers used by the API
     */
    public static final class Headers {
        private Headers() {}

        public static final String X_TERMINAL_ID = "X-Terminal-Id";
        public static final String X_IDEMPOTENCY_KEY = "X-Idempotency-Key";
    }

    /**
     * Environment flags for simulating payment outages
     */
    public static final class Env {
        private Env() {}

        public static final String CASH_DOWN = "CASH_DOWN";
        public static final String CARD_DOWN = "CARD_DOWN";
        public static final String MOBILE_DOWN = "MOBILE_DOWN";
    }
}


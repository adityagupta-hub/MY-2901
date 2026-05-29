package com.foodorder.app.util;

import java.util.UUID;

public final class TransactionReferenceGenerator {

    private TransactionReferenceGenerator() {
    }

    public static String mockReference() {
        return "MOCK-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}

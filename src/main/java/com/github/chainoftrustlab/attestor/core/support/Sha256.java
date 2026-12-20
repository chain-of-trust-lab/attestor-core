package com.github.chainoftrustlab.attestor.core.support;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class Sha256 {
    private static final String SHA_256 = "SHA-256";

    private Sha256() {}

    public static String digest(byte[] bytes) {
        try {
            var hash = MessageDigest
                    .getInstance(SHA_256)
                    .digest(bytes);
            return "sha256:%s".formatted(HexFormat.of().formatHex(hash));
        } catch (NoSuchAlgorithmException e) {
            // every JDK has SHA-256
            throw new IllegalStateException(e);
        }
    }
}

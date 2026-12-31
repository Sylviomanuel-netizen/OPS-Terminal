package com.termux.app.style;

/** Compare complete SHA-256 keys, rejecting missing or malformed values. */
final class MotionIdentity {
    private MotionIdentity() {}
    static boolean sameDigest(byte[] a, byte[] b) {
        return a != null && b != null && a.length == 32 && b.length == 32
            && java.security.MessageDigest.isEqual(a, b);
    }
}

package com.termux.app.style;

import org.junit.Test;
import static org.junit.Assert.*;

public class MotionIdentityTest {
    @Test public void exactDigestsMatch() {
        byte[] a = new byte[32];
        a[5] = 7;
        assertTrue(MotionIdentity.sameDigest(a, a.clone()));
    }
    @Test public void changedSourceOrLoopCannotMatch() {
        byte[] a = new byte[32];
        byte[] b = a.clone();
        b[31] = 1;
        assertFalse(MotionIdentity.sameDigest(a, b));
    }
    @Test public void missingOrTruncatedDigestsCannotMatch() {
        assertFalse(MotionIdentity.sameDigest(null, new byte[32]));
        assertFalse(MotionIdentity.sameDigest(new byte[32], null));
        assertFalse(MotionIdentity.sameDigest(new byte[31], new byte[31]));
        assertFalse(MotionIdentity.sameDigest(new byte[0], new byte[0]));
    }
}

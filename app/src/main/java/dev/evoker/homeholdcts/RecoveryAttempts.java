// SPDX-License-Identifier: GPL-3.0-only
package dev.evoker.homeholdcts;

/** Three quick retries, then a gradual, bounded retry interval while recovery remains enabled.
 * Duplicate discoveries cannot renew the budget; a genuinely new endpoint can. */
final class RecoveryAttempts {
    private int attempts;
    private long readyAt;
    private int port;
    void reset() { attempts = 0; readyAt = 0; port = 0; }
    void endpoint(int value) {
        if (value != port) { reset(); port = value; }
    }
    boolean begin(long now) {
        if (now < readyAt) return false;
        attempts = Math.min(7, attempts + 1);
        long[] intervals = {3000L, 10000L, 60000L, 120000L, 300000L, 600000L, 900000L};
        readyAt = now + intervals[attempts - 1];
        return true;
    }
    boolean exhausted() { return attempts >= 3; } // fast burst exhausted, not a permanent stop
    long delay(long now) { return Math.max(0, readyAt - now); }
    int count() { return attempts; }
}

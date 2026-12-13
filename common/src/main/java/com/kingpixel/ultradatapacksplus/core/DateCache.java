package com.kingpixel.ultradatapacksplus.core;

import java.time.LocalDate;

/**
 * Lightweight cached {@link LocalDate} provider avoiding repeated calendar allocations
 * on hot server paths (such as Cobblemon spawning and berry growth checks).
 * Refreshes at most once every 60 seconds.
 */
public final class DateCache {

  private static final long REFRESH_INTERVAL_MS = 60_000L;

  private static volatile LocalDate cachedDate = LocalDate.now();
  private static volatile long lastRefreshMs = System.currentTimeMillis();

  private DateCache() {
  }

  public static LocalDate today() {
    long now = System.currentTimeMillis();
    if (now - lastRefreshMs >= REFRESH_INTERVAL_MS) {
      cachedDate = LocalDate.now();
      lastRefreshMs = now;
    }
    return cachedDate;
  }

  public static void refresh() {
    cachedDate = LocalDate.now();
    lastRefreshMs = System.currentTimeMillis();
  }
}

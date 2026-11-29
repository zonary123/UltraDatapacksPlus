package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.kingpixel.ultradatapacksplus.core.DatapackRule;
import lombok.Data;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;

/**
 * Server-side extension model for Cobblemon fossils loaded from
 * {@code data/<namespace>/fossil_extensions/<name>.json}.
 * Never alters {@code FossilRegistrySyncPacket}, keeping unmodified clients 100% compatible.
 */
@Data
public class FossilExtension {

  /** Target Cobblemon fossil identifier (e.g. {@code "cobblemon:helix"}). */
  @Nullable
  private String fossil;

  /** Optional weighted pool of PokemonProperties strings replacing the default fossil result. */
  @Nullable
  private List<WeightedResult> results = Collections.emptyList();

  /** Optional custom revival duration in ticks (20 ticks = 1 second). 0 or negative keeps default. */
  private int reviveTimeTicks = -1;

  /** Composable rules applied to this fossil (condition, economy, cooldown, fail_chance, on_success). */
  @Nullable
  private List<DatapackRule> rules = Collections.emptyList();

  @Data
  public static class WeightedResult {
    private String properties;
    private double weight = 1.0;
  }
}

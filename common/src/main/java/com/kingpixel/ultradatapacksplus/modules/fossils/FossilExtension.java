package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.google.gson.JsonElement;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import lombok.Data;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Server-side extension model for Cobblemon fossils loaded from
 * {@code data/<namespace>/fossil_extensions/<name>.json}.
 * Never alters {@code FossilRegistrySyncPacket}, keeping unmodified clients 100% compatible.
 */
@Data
public class FossilExtension {

  /** Target Cobblemon fossil identifier (e.g. {@code "cobblemon:helix"}). */
  private String fossil;

  /** Optional CobbleUtils conditions required for the player to extract/revive this fossil. */
  private JsonElement conditions;

  /** Optional custom denial message when conditions fail (falls back to Lang). */
  private String denyMessage;

  /** Optional weighted pool of PokemonProperties strings replacing the default fossil result. */
  private List<WeightedResult> results = Collections.emptyList();

  /** Optional custom revival duration in ticks (20 ticks = 1 second). 0 or negative keeps default. */
  private int reviveTimeTicks = -1;

  /** Optional failure chance between 0.0 and 1.0 when completing revival. */
  private double failChance = 0.0;

  /** Optional custom failure message when failChance triggers. */
  private String failMessage;

  /** Optional commands executed when revival fails. */
  private List<String> failCommands = Collections.emptyList();

  /** Optional commands executed when revival succeeds. Supports %player%, %fossil%, %pokemon%. */
  private List<String> commands = Collections.emptyList();

  /** Optional economy cost charged to the player upon extracting the revived Pokemon. */
  private double economyCost = 0.0;

  /** Optional CobbleUtils economy ID (defaults to "impactor"). */
  private String economyId = "impactor";

  /** Optional currency name (defaults to "dollars"). */
  private String currency = "dollars";

  private transient List<Condition> parsedConditions;

  @Data
  public static class WeightedResult {
    private String properties;
    private double weight = 1.0;
  }

  public List<Condition> getParsedConditions() {
    if (parsedConditions == null) {
      parsedConditions = ConditionJsonHelper.parse(conditions, "FossilExtension:" + fossil);
    }
    return parsedConditions;
  }

  public String rollWeightedProperties() {
    if (results == null || results.isEmpty()) {
      return null;
    }
    double totalWeight = 0.0;
    for (WeightedResult entry : results) {
      if (entry != null && entry.getProperties() != null && !entry.getProperties().isBlank() && entry.getWeight() > 0.0) {
        totalWeight += entry.getWeight();
      }
    }
    if (totalWeight <= 0.0) {
      return null;
    }
    double roll = ThreadLocalRandom.current().nextDouble(totalWeight);
    double cumulative = 0.0;
    for (WeightedResult entry : results) {
      if (entry == null || entry.getProperties() == null || entry.getProperties().isBlank() || entry.getWeight() <= 0.0) {
        continue;
      }
      cumulative += entry.getWeight();
      if (roll < cumulative) {
        return entry.getProperties();
      }
    }
    return results.get(results.size() - 1).getProperties();
  }
}

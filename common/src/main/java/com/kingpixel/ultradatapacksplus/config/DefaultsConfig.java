package com.kingpixel.ultradatapacksplus.config;

import com.google.gson.JsonPrimitive;
import com.kingpixel.cobbleutils.util.Utils;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionHook;
import lombok.Data;

import java.io.File;
import java.util.List;

/**
 * Configurable fallback {@link ActionHook}s stored in
 * {@code config/cobbleutils/ultradatapacksplus/defaults.json}.
 * Used automatically whenever a datapack rule omits its reaction hook (e.g. {@code onDeny},
 * {@code onFail}, {@code onCooldown}, {@code onInsufficientFunds}, {@code onSuccess}).
 */
@Data
public class DefaultsConfig {

  private ActionHook onDeny = createDefault(
    List.of("&cYou do not meet the requirements to do this."),
    "minecraft:entity.villager.no"
  );

  private ActionHook onInsufficientFunds = createDefault(
    List.of("&cYou do not have enough funds (%cost% %currency%)."),
    "minecraft:entity.villager.no"
  );

  private ActionHook onCooldown = createDefault(
    List.of("&eYou must wait &f%seconds%s &ebefore doing this again."),
    "minecraft:block.note_block.bass"
  );

  private ActionHook onFail = createDefault(
    List.of("&cThe action failed!"),
    "minecraft:entity.item.break"
  );

  private ActionHook onSuccess = createDefault(
    List.of("&aAction completed successfully!"),
    "minecraft:entity.experience_orb.pickup"
  );

  private static ActionHook createDefault(List<String> messages, String sound) {
    ActionHook hook = new ActionHook();
    hook.setMessages(messages);
    hook.setSound(new JsonPrimitive(sound));
    return hook;
  }

  public static void init() {
    File file = UltraDatapacksPlus.getPath().resolve("defaults.json").toFile();
    boolean loaded = Utils.readFileSync(file, content -> {
      try {
        DefaultsConfig parsed = UtilsFile.getGson().fromJson(content, DefaultsConfig.class);
        if (parsed != null) {
          UltraDatapacksPlus.defaults = parsed;
        }
      } catch (Exception e) {
        UltraDatapacksPlus.LOGGER.error("Failed to parse defaults.json, using defaults.", e);
      }
    });

    if (!loaded || UltraDatapacksPlus.defaults == null) {
      UltraDatapacksPlus.defaults = new DefaultsConfig();
    }
    ensureNonNullHooks(UltraDatapacksPlus.defaults);
    save();
  }

  public static void save() {
    File file = UltraDatapacksPlus.getPath().resolve("defaults.json").toFile();
    Utils.writeFileAsync(file, UtilsFile.getGson().toJson(UltraDatapacksPlus.defaults));
  }

  private static void ensureNonNullHooks(DefaultsConfig config) {
    DefaultsConfig fallback = new DefaultsConfig();
    if (config.getOnDeny() == null) {
      config.setOnDeny(fallback.getOnDeny());
    }
    if (config.getOnInsufficientFunds() == null) {
      config.setOnInsufficientFunds(fallback.getOnInsufficientFunds());
    }
    if (config.getOnCooldown() == null) {
      config.setOnCooldown(fallback.getOnCooldown());
    }
    if (config.getOnFail() == null) {
      config.setOnFail(fallback.getOnFail());
    }
    if (config.getOnSuccess() == null) {
      config.setOnSuccess(fallback.getOnSuccess());
    }
  }
}

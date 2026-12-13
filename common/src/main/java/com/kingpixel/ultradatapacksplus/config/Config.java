package com.kingpixel.ultradatapacksplus.config;

import com.kingpixel.cobbleutils.util.Utils;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Data;

import java.io.File;
import java.util.List;

/**
 * Main configuration for UltraDatapacksPlus.
 * Controls individual datapack extension modules, command aliases, and debug logging.
 */
@Data
public class Config {
  private boolean debug = false;
  private String lang = "en";
  private List<String> commands = List.of("ultradatapacksplus", "udp");
  private CalendarConfig calendar = new CalendarConfig();
  private ModulesConfig modules = new ModulesConfig();

  @Data
  public static class CalendarConfig {
    private int daysPerMonth = 30;
    private int monthsPerYear = 12;
  }

  @Data
  public static class ModulesConfig {
    private boolean tmObtainMethods = true;
    private boolean fossils = true;
    private boolean spawning = true;
    private boolean spawnRules = true;
    private boolean drops = true;
    private boolean interactions = true;
    private boolean baits = true;
    private boolean requirements = true;
    private boolean dialogues = true;
    private boolean molang = true;
    private boolean berries = true;
  }

  public static void init() {
    File file = UltraDatapacksPlus.getPath().resolve("config.json").toFile();
    boolean loaded = Utils.readFileSync(file, content -> {
      try {
        Config parsed = UtilsFile.getGson().fromJson(content, Config.class);
        if (parsed != null) {
          UltraDatapacksPlus.config = parsed;
        }
      } catch (Exception e) {
        UltraDatapacksPlus.LOGGER.error("Failed to parse config.json, using defaults.", e);
      }
    });

    if (!loaded || UltraDatapacksPlus.config == null) {
      UltraDatapacksPlus.config = new Config();
    }
    if (UltraDatapacksPlus.config.getModules() == null) {
      UltraDatapacksPlus.config.setModules(new ModulesConfig());
    }
    if (UltraDatapacksPlus.config.getCalendar() == null) {
      UltraDatapacksPlus.config.setCalendar(new CalendarConfig());
    }
    save();
  }

  public static void save() {
    File file = UltraDatapacksPlus.getPath().resolve("config.json").toFile();
    Utils.writeFileAsync(file, UtilsFile.getGson().toJson(UltraDatapacksPlus.config));
  }
}

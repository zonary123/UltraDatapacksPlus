package com.kingpixel.ultradatapacksplus.config;

import com.kingpixel.cobbleutils.util.Utils;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Data;

import java.io.File;

/**
 * Externalized player-facing and admin-facing messages for UltraDatapacksPlus.
 */
@Data
public class Lang {
  private String prefix = "&7[&bUltraDatapacks+&7] ";
  private String reloadSuccess = "&aUltraDatapacksPlus reloaded successfully! Active modules: &f%modules%";
  private String statusHeader = "&bUltraDatapacksPlus Status &7(&f%count% active modules&7):";
  private String statusEntry = " &7- &f%module%&7: %state%";
  private String stateEnabled = "&aENABLED";
  private String stateDisabled = "&cDISABLED";
  private String moduleToggled = "&aModule &f%module% &ais now %state%&a.";
  private String moduleNotFound = "&cUnknown module '&f%module%&c'. Available: &f%available%";
  private String exampleExportSuccess = "&aExported example datapack (&f%files% files&a) to &f%path%&a. Run &f/reload &ato load it!";
  private String exampleExportFailed = "&cFailed to export example datapack: &f%error%";
  private String noPermission = "&cYou do not have permission to use this command.";
  private String fossilConditionDenied = "&cYou do not meet the requirements to revive this fossil.";
  private String fossilInsufficientFunds = "&cYou do not have enough funds (%cost% %currency%) to revive this fossil.";
  private String fossilRevivalFailed = "&cThe fossil revival failed and the specimen could not be recovered!";
  private String interactionConditionDenied = "&cYou do not meet the requirements to perform this interaction.";
  private String interactionInsufficientFunds = "&cYou do not have enough funds (%cost% %currency%) to perform this interaction.";
  private String interactionOnCooldown = "&eYou must wait &f%seconds%s &ebefore doing this again.";

  public static void init() {
    String langCode = UltraDatapacksPlus.config.getLang();
    if (langCode == null || langCode.isBlank()) {
      langCode = "en";
    }
    File file = UltraDatapacksPlus.getPath().resolve("lang").resolve(langCode + ".json").toFile();
    boolean loaded = Utils.readFileSync(file, content -> {
      try {
        Lang parsed = UtilsFile.getGson().fromJson(content, Lang.class);
        if (parsed != null) {
          UltraDatapacksPlus.lang = parsed;
        }
      } catch (Exception e) {
        UltraDatapacksPlus.LOGGER.error("Failed to parse lang file, using defaults.", e);
      }
    });

    if (!loaded || UltraDatapacksPlus.lang == null) {
      UltraDatapacksPlus.lang = new Lang();
    }
    Utils.writeFileAsync(file, UtilsFile.getGson().toJson(UltraDatapacksPlus.lang));
  }
}

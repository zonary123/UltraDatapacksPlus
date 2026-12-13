package com.kingpixel.ultradatapacksplus;

import com.kingpixel.cobbleutils.CobbleUtils;
import com.kingpixel.cobbleutils.util.UtilsFile;
import com.kingpixel.cobbleutils.util.UtilsLogger;
import com.kingpixel.ultradatapacksplus.command.CommandTree;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.config.DefaultsConfig;
import com.kingpixel.ultradatapacksplus.config.Lang;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.DateCache;
import com.kingpixel.ultradatapacksplus.core.ModuleRegistry;
import com.kingpixel.ultradatapacksplus.modules.baits.BaitsModule;
import com.kingpixel.ultradatapacksplus.modules.berries.BerriesModule;
import com.kingpixel.ultradatapacksplus.modules.dialogues.DialoguesModule;
import com.kingpixel.ultradatapacksplus.modules.drops.DropsModule;
import com.kingpixel.ultradatapacksplus.modules.fossils.FossilsModule;
import com.kingpixel.ultradatapacksplus.modules.interactions.InteractionsModule;
import com.kingpixel.ultradatapacksplus.modules.molang.MoLangModule;
import com.kingpixel.ultradatapacksplus.modules.requirements.RequirementsModule;
import com.kingpixel.ultradatapacksplus.modules.spawning.SpawningModule;
import com.kingpixel.ultradatapacksplus.modules.spawnrules.SpawnRulesModule;
import com.kingpixel.ultradatapacksplus.modules.tm.TMObtainMethodModule;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.Logger;

import java.nio.file.Path;
import java.util.List;

/**
 * Main entry point for UltraDatapacksPlus.
 * Bridges CobbleUtils conditions, permissions, economy, and actions into
 * Cobblemon's
 * server-side datapack registries without requiring any client-side mod
 * installation.
 */
public class UltraDatapacksPlus {

  public static final String MOD_ID = "ultradatapacksplus";
  public static final String MOD_NAME = "UltraDatapacksPlus";
  public static final Logger LOGGER = UtilsLogger.getLogger(MOD_NAME);

  public static Config config = new Config();
  public static Lang lang = new Lang();
  public static DefaultsConfig defaults = new DefaultsConfig();
  public static MinecraftServer server;
  public static final ModuleRegistry moduleRegistry = new ModuleRegistry();

  private static Path path;

  public static void init() {
    Config.init();
    Lang.init();
    DefaultsConfig.init();
    UtilsFile.extractWiki(UltraDatapacksPlus.class, getPath());

    moduleRegistry.registerAll(
        List.of(
            new TMObtainMethodModule(),
            new FossilsModule(),
            new SpawningModule(),
            new SpawnRulesModule(),
            new DropsModule(),
            new InteractionsModule(),
            new BaitsModule(),
            new RequirementsModule(),
            new DialoguesModule(),
            new MoLangModule(),
            new BerriesModule()),
        config.getModules());

    CommandRegistrationEvent.EVENT
        .register((dispatcher, registry, selection) -> CommandTree.register(dispatcher, registry));

    LifecycleEvent.SERVER_STARTING.register(mcServer -> server = mcServer);
    LifecycleEvent.SERVER_STOPPED.register(mcServer -> {
      server = null;
      ActionExecutor.clearCooldowns();
    });

    LOGGER.info(
        "{} initialized ({} / {} modules active).",
        MOD_NAME,
        moduleRegistry.getActiveCount(),
        moduleRegistry.getStatuses().size());
  }

  public static void reload() {
    Config.init();
    Lang.init();
    DefaultsConfig.init();
    DateCache.refresh();
    moduleRegistry.reload(config.getModules());
    UtilsFile.extractWiki(UltraDatapacksPlus.class, getPath());
  }

  public static Path getPath() {
    if (path == null) {
      path = CobbleUtils.getPath().resolve(MOD_ID);
    }
    return path;
  }
}

package com.kingpixel.ultradatapacksplus.command;

import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.ExampleDatapackExporter;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Map;

/**
 * Administrative commands for UltraDatapacksPlus
 * ({@code /ultradatapacksplus reload|status|toggle <module>}).
 */
public final class CommandTree {

  private static final String ADMIN_PERMISSION = "ultradatapacksplus.admin";

  private static final SuggestionProvider<ServerCommandSource> MODULE_SUGGESTIONS =
    (ctx, builder) -> CommandSource.suggestMatching(UltraDatapacksPlus.moduleRegistry.getStatuses().keySet(), builder);

  private CommandTree() {
  }

  public static void register(
    CommandDispatcher<ServerCommandSource> dispatcher,
    CommandRegistryAccess registryAccess
  ) {
    List<String> aliases = UltraDatapacksPlus.config.getCommands();
    if (aliases == null || aliases.isEmpty()) {
      aliases = List.of("ultradatapacksplus", "udp");
    }
    for (String literal : aliases) {
      dispatcher.register(
        CommandManager.literal(literal)
          .requires(CommandTree::hasAdminPermission)
          .then(CommandManager.literal("reload").executes(ctx -> executeReload(ctx.getSource())))
          .then(CommandManager.literal("status").executes(ctx -> executeStatus(ctx.getSource())))
          .then(CommandManager.literal("example").executes(ctx -> executeExportExample(ctx.getSource())))
          .then(CommandManager.literal("importexample").executes(ctx -> executeExportExample(ctx.getSource())))
          .then(CommandManager.literal("toggle")
            .then(CommandManager.argument("module", StringArgumentType.word())
              .suggests(MODULE_SUGGESTIONS)
              .executes(ctx -> executeToggle(ctx.getSource(), StringArgumentType.getString(ctx, "module")))))
      );
    }
  }

  private static boolean hasAdminPermission(ServerCommandSource source) {
    if (source.getPlayer() == null) {
      return source.hasPermissionLevel(2);
    }
    return PermissionApi.hasPermission(source.getPlayer(), ADMIN_PERMISSION, 2);
  }

  private static int executeReload(ServerCommandSource source) {
    UltraDatapacksPlus.reload();
    String msg = UltraDatapacksPlus.lang.getReloadSuccess()
      .replace("%modules%", String.valueOf(UltraDatapacksPlus.moduleRegistry.getActiveCount()));
    sendFeedback(source, msg);
    return Command.SINGLE_SUCCESS;
  }

  private static int executeStatus(ServerCommandSource source) {
    Map<String, Boolean> statuses = UltraDatapacksPlus.moduleRegistry.getStatuses();
    String header = UltraDatapacksPlus.lang.getStatusHeader()
      .replace("%count%", String.valueOf(UltraDatapacksPlus.moduleRegistry.getActiveCount()));
    sendFeedback(source, header);
    for (Map.Entry<String, Boolean> entry : statuses.entrySet()) {
      String state = Boolean.TRUE.equals(entry.getValue())
        ? UltraDatapacksPlus.lang.getStateEnabled()
        : UltraDatapacksPlus.lang.getStateDisabled();
      String line = UltraDatapacksPlus.lang.getStatusEntry()
        .replace("%module%", entry.getKey())
        .replace("%state%", state);
      sendFeedback(source, line);
    }
    return Command.SINGLE_SUCCESS;
  }

  private static int executeExportExample(ServerCommandSource source) {
    ExampleDatapackExporter.ExportResult result = ExampleDatapackExporter.exportToWorld(source.getServer());
    if (result.success()) {
      String msg = UltraDatapacksPlus.lang.getExampleExportSuccess()
        .replace("%files%", String.valueOf(result.filesWritten()))
        .replace("%path%", result.targetDirectory().toString());
      sendFeedback(source, msg);
      return Command.SINGLE_SUCCESS;
    }
    String err = UltraDatapacksPlus.lang.getExampleExportFailed()
      .replace("%error%", result.error() != null ? result.error() : "unknown error");
    sendFeedback(source, err);
    return 0;
  }

  private static int executeToggle(ServerCommandSource source, String rawModuleId) {
    String moduleId = rawModuleId.trim().toLowerCase();
    Config.ModulesConfig modules = UltraDatapacksPlus.config.getModules();
    Boolean nextState = toggleModuleConfig(modules, moduleId);
    if (nextState == null) {
      String available = String.join(", ", UltraDatapacksPlus.moduleRegistry.getStatuses().keySet());
      String msg = UltraDatapacksPlus.lang.getModuleNotFound()
        .replace("%module%", rawModuleId)
        .replace("%available%", available);
      sendFeedback(source, msg);
      return 0;
    }

    Config.save();
    UltraDatapacksPlus.moduleRegistry.reload(modules);

    String stateLabel = Boolean.TRUE.equals(UltraDatapacksPlus.moduleRegistry.getStatuses().get(moduleId))
      ? UltraDatapacksPlus.lang.getStateEnabled()
      : UltraDatapacksPlus.lang.getStateDisabled();
    String msg = UltraDatapacksPlus.lang.getModuleToggled()
      .replace("%module%", moduleId)
      .replace("%state%", stateLabel);
    sendFeedback(source, msg);
    return Command.SINGLE_SUCCESS;
  }

  private static Boolean toggleModuleConfig(Config.ModulesConfig modules, String moduleId) {
    return switch (moduleId) {
      case "tm" -> {
        boolean next = !modules.isTmObtainMethods();
        modules.setTmObtainMethods(next);
        yield next;
      }
      case "fossils" -> {
        boolean next = !modules.isFossils();
        modules.setFossils(next);
        yield next;
      }
      case "spawning" -> {
        boolean next = !modules.isSpawning();
        modules.setSpawning(next);
        yield next;
      }
      case "spawn_rules" -> {
        boolean next = !modules.isSpawnRules();
        modules.setSpawnRules(next);
        yield next;
      }
      case "drops" -> {
        boolean next = !modules.isDrops();
        modules.setDrops(next);
        yield next;
      }
      case "interactions" -> {
        boolean next = !modules.isInteractions();
        modules.setInteractions(next);
        yield next;
      }
      case "baits" -> {
        boolean next = !modules.isBaits();
        modules.setBaits(next);
        yield next;
      }
      case "requirements" -> {
        boolean next = !modules.isRequirements();
        modules.setRequirements(next);
        yield next;
      }
      case "dialogues" -> {
        boolean next = !modules.isDialogues();
        modules.setDialogues(next);
        yield next;
      }
      case "molang" -> {
        boolean next = !modules.isMolang();
        modules.setMolang(next);
        yield next;
      }
      case "berries" -> {
        boolean next = !modules.isBerries();
        modules.setBerries(next);
        yield next;
      }
      default -> null;
    };
  }

  private static void sendFeedback(ServerCommandSource source, String message) {
    ServerPlayerEntity player = source.getPlayer();
    if (player != null) {
      ActionExecutor.sendMessage(player, message);
    } else {
      source.sendMessage(Text.literal(message.replaceAll("&[0-9a-fk-or]", "")));
    }
  }
}

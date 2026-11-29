package com.kingpixel.ultradatapacksplus.command;

import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.command.CommandRegistryAccess;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.List;
import java.util.Map;

/**
 * Administrative commands for UltraDatapacksPlus ({@code /ultradatapacksplus reload|status}).
 */
public final class CommandTree {

  private static final String ADMIN_PERMISSION = "ultradatapacksplus.admin";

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
          .requires(source -> hasAdminPermission(source))
          .then(CommandManager.literal("reload").executes(ctx -> executeReload(ctx.getSource())))
          .then(CommandManager.literal("status").executes(ctx -> executeStatus(ctx.getSource())))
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

  private static void sendFeedback(ServerCommandSource source, String message) {
    ServerPlayerEntity player = source.getPlayer();
    if (player != null) {
      ActionExecutor.sendMessage(player, message);
    } else {
      source.sendMessage(Text.literal(message.replaceAll("&[0-9a-fk-or]", "")));
    }
  }
}

package com.kingpixel.ultradatapacksplus.modules.molang;

import com.bedrockk.molang.runtime.MoParams;
import com.bedrockk.molang.runtime.value.DoubleValue;
import com.cobblemon.mod.common.api.molang.function.PlayerMoLangFunctions;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.google.gson.JsonParser;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import com.kingpixel.ultradatapacksplus.core.MinecraftCalendar;
import kotlin.jvm.functions.Function1;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Module registering custom player MoLang functions usable across Cobblemon NPCs,
 * dialogues, scripts, and interactions without any client-side mod requirement.
 * Includes bounded condition-JSON caching, runtime module gating, and defensive error handling.
 */
public final class MoLangModule implements DatapackModule {

  private static final Cache<String, List<Condition>> CONDITION_CACHE = Caffeine.newBuilder()
    .maximumSize(512)
    .expireAfterAccess(30, TimeUnit.MINUTES)
    .build();

  @Override
  public String getId() {
    return "molang";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isMolang();
  }

  @Override
  public void register() {
    PlayerMoLangFunctions.INSTANCE.getCustom().add(this::buildPlayerFunctions);
  }

  @Override
  public void onReload() {
    CONDITION_CACHE.invalidateAll();
  }

  private Map<String, Function1<MoParams, Object>> buildPlayerFunctions(PlayerEntity player) {
    Map<String, Function1<MoParams, Object>> functions = new HashMap<>();

    functions.put("has_permission", params -> runSafe(player, "has_permission", params, 1, serverPlayer -> {
      String node = params.getString(0);
      int level = params.getParams().size() > 1 ? params.getInt(1) : 2;
      return PermissionApi.hasPermission(serverPlayer, node, level) ? DoubleValue.ONE : DoubleValue.ZERO;
    }));

    functions.put("run_console_command", params -> runSafe(player, "run_console_command", params, 1, serverPlayer -> {
      String command = params.getString(0);
      ActionExecutor.runCommands(Collections.singletonList(command), serverPlayer, Collections.emptyMap());
      return DoubleValue.ONE;
    }));

    functions.put("send_message", params -> runSafe(player, "send_message", params, 1, serverPlayer -> {
      ActionExecutor.sendMessage(serverPlayer, params.getString(0));
      return DoubleValue.ONE;
    }));

    functions.put("has_money", params -> runSafe(player, "has_money", params, 1, serverPlayer -> {
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.hasEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    }));

    functions.put("remove_money", params -> runSafe(player, "remove_money", params, 1, serverPlayer -> {
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.chargeEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    }));

    functions.put("add_money", params -> runSafe(player, "add_money", params, 1, serverPlayer -> {
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.depositEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    }));

    functions.put("check_condition", params -> runSafe(player, "check_condition", params, 1, serverPlayer -> {
      String rawJson = params.getString(0);
      List<Condition> conditions = CONDITION_CACHE.get(rawJson, key ->
        ConditionJsonHelper.parse(JsonParser.parseString(key), "MoLang:check_condition")
      );
      return ConditionJsonHelper.check(conditions, serverPlayer, "MoLang:check_condition")
        ? DoubleValue.ONE
        : DoubleValue.ZERO;
    }));

    functions.put("minecraft_month", params -> runSafe(player, "minecraft_month", params, 0, serverPlayer ->
      new DoubleValue(MinecraftCalendar.getMonth(serverPlayer.getServerWorld()))
    ));

    functions.put("minecraft_day", params -> runSafe(player, "minecraft_day", params, 0, serverPlayer ->
      new DoubleValue(MinecraftCalendar.getMinecraftDay(serverPlayer.getServerWorld()))
    ));

    return functions;
  }

  private static Object runSafe(
    PlayerEntity player,
    String fnName,
    MoParams params,
    int minArgs,
    Function<ServerPlayerEntity, Object> body
  ) {
    if (!UltraDatapacksPlus.config.getModules().isMolang()) {
      return DoubleValue.ZERO;
    }
    if (!(player instanceof ServerPlayerEntity serverPlayer)) {
      return DoubleValue.ZERO;
    }
    if (params == null || params.getParams().size() < minArgs) {
      UltraDatapacksPlus.LOGGER.warn("MoLang function 'q.player.{}' requires at least {} argument(s).", fnName, minArgs);
      return DoubleValue.ZERO;
    }
    try {
      return body.apply(serverPlayer);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Error executing MoLang function 'q.player.{}' for player '{}'",
        fnName,
        serverPlayer.getName().getString(),
        e
      );
      return DoubleValue.ZERO;
    }
  }
}

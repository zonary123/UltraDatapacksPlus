package com.kingpixel.ultradatapacksplus.modules.molang;

import com.bedrockk.molang.runtime.MoParams;
import com.bedrockk.molang.runtime.value.DoubleValue;
import com.cobblemon.mod.common.api.molang.function.PlayerMoLangFunctions;
import com.google.gson.JsonParser;
import com.kingpixel.cobbleutils.Model.conditions.Condition;
import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.ActionExecutor;
import com.kingpixel.ultradatapacksplus.core.ConditionJsonHelper;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;
import kotlin.jvm.functions.Function1;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Module registering custom player MoLang functions usable across Cobblemon NPCs,
 * dialogues, scripts, and interactions without any client-side mod requirement.
 */
public final class MoLangModule implements DatapackModule {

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

  private Map<String, Function1<MoParams, Object>> buildPlayerFunctions(PlayerEntity player) {
    Map<String, Function1<MoParams, Object>> functions = new HashMap<>();

    functions.put("has_permission", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      String node = params.getString(0);
      int level = params.getParams().size() > 1 ? params.getInt(1) : 2;
      return PermissionApi.hasPermission(serverPlayer, node, level) ? DoubleValue.ONE : DoubleValue.ZERO;
    });

    functions.put("run_console_command", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      String command = params.getString(0);
      ActionExecutor.runCommands(Collections.singletonList(command), serverPlayer, Collections.emptyMap());
      return DoubleValue.ONE;
    });

    functions.put("send_message", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      ActionExecutor.sendMessage(serverPlayer, params.getString(0));
      return DoubleValue.ONE;
    });

    functions.put("has_money", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.hasEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    });

    functions.put("remove_money", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.chargeEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    });

    functions.put("add_money", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      double amount = params.getDouble(0);
      String currency = params.getParams().size() > 1 ? params.getString(1) : "dollars";
      String economyId = params.getParams().size() > 2 ? params.getString(2) : "impactor";
      return ActionExecutor.depositEconomy(serverPlayer, amount, economyId, currency) ? DoubleValue.ONE : DoubleValue.ZERO;
    });

    functions.put("check_condition", params -> {
      if (!(player instanceof ServerPlayerEntity serverPlayer)) {
        return DoubleValue.ZERO;
      }
      String rawJson = params.getString(0);
      List<Condition> conditions = ConditionJsonHelper.parse(JsonParser.parseString(rawJson), "MoLang:check_condition");
      return ConditionJsonHelper.check(conditions, serverPlayer, "MoLang:check_condition")
        ? DoubleValue.ONE
        : DoubleValue.ZERO;
    });

    return functions;
  }
}

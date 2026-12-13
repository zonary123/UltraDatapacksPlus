package com.kingpixel.ultradatapacksplus.modules.dialogues;

import com.cobblemon.mod.common.api.dialogue.ActiveDialogue;
import com.cobblemon.mod.common.api.dialogue.DialogueAction;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.DatapackRule;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Native Cobblemon {@link DialogueAction} ({@code ultradatapacksplus:action}) usable directly
 * inside {@code data/<namespace>/dialogues/*.json}. Executes composable {@link DatapackRule}s
 * (conditions, economy, cooldowns, fail_chance, on_success) with {@code %input%} support.
 */
@Getter
@Setter
public class RuleDialogueAction implements DialogueAction {

  public static final String ID = UltraDatapacksPlus.MOD_ID + ":action";

  @Nullable
  private String id;

  @Nullable
  private List<DatapackRule> rules = Collections.emptyList();

  private transient boolean validated;

  @Override
  public void invoke(@NotNull ActiveDialogue dialogue, @Nullable String input) {
    if (!UltraDatapacksPlus.config.getModules().isDialogues()) {
      return;
    }
    try {
      ServerPlayerEntity player = dialogue.getPlayerEntity();
      if (player == null) {
        return;
      }
      String context = ID + ":" + (id != null && !id.isBlank() ? id : "default");
      if (!validated) {
        validated = true;
        RuleEngine.validate(rules, context);
      }

      Map<String, String> placeholders = Map.of("%input%", input != null ? input : "");
      if (RuleEngine.evaluate(rules, player, context, placeholders) != RuleEngine.EvaluationResult.PASSED) {
        return;
      }
      RuleEngine.runSuccessHooks(rules, player, placeholders);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error("Error executing DialogueAction '{}'", ID, e);
    }
  }
}

package com.kingpixel.ultradatapacksplus.modules.dialogues;

import com.cobblemon.mod.common.api.dialogue.DialogueAction;
import com.cobblemon.mod.common.api.dialogue.DialoguePredicate;
import com.kingpixel.ultradatapacksplus.config.Config;
import com.kingpixel.ultradatapacksplus.core.DatapackModule;

/**
 * Module registering CobbleUtils-powered {@link DialoguePredicate} and {@link DialogueAction}
 * types into Cobblemon's native dialogue datapack system.
 */
public final class DialoguesModule implements DatapackModule {

  @Override
  public String getId() {
    return "dialogues";
  }

  @Override
  public boolean isEnabled(Config.ModulesConfig modules) {
    return modules.isDialogues();
  }

  @Override
  public void register() {
    DialoguePredicate.Companion.getTypes().put(ConditionDialoguePredicate.ID, ConditionDialoguePredicate.class);
    DialogueAction.Companion.getTypes().put(RuleDialogueAction.ID, RuleDialogueAction.class);
  }
}

package com.kingpixel.ultradatapacksplus.mixins;

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.pokemon.adapters.CobblemonRequirementAdapter;
import com.cobblemon.mod.common.pokemon.requirements.LevelRequirement;
import com.kingpixel.ultradatapacksplus.modules.requirements.UltraRequirementMarker;
import net.minecraft.network.PacketByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Ensures custom UltraDatapacksPlus {@link Requirement} implementations serialize over the network
 * using a safe vanilla Cobblemon fallback ({@link LevelRequirement}) so unmodified clients never
 * disconnect when receiving synced interaction/evolution packets.
 */
@Mixin(value = CobblemonRequirementAdapter.class, remap = false)
public abstract class PokemonInteractionEncodingMixin {

  private static final LevelRequirement SAFE_CLIENT_FALLBACK = new LevelRequirement();

  @ModifyVariable(method = "encode", at = @At("HEAD"), argsOnly = true)
  private Requirement udp$replaceCustomRequirementForClientWire(Requirement requirement, PacketByteBuf buffer) {
    if (requirement instanceof UltraRequirementMarker) {
      return SAFE_CLIENT_FALLBACK;
    }
    return requirement;
  }
}

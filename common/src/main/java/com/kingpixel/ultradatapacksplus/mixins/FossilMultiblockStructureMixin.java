package com.kingpixel.ultradatapacksplus.mixins;

import com.cobblemon.mod.common.api.fossil.Fossil;
import com.cobblemon.mod.common.api.pokemon.PokemonProperties;
import com.cobblemon.mod.common.api.tags.CobblemonItemTags;
import com.cobblemon.mod.common.block.multiblock.FossilMultiblockStructure;
import com.cobblemon.mod.common.item.PokeBallItem;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import com.kingpixel.ultradatapacksplus.modules.fossils.FossilExtension;
import com.kingpixel.ultradatapacksplus.modules.fossils.FossilExtensionService;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.UUID;

/**
 * Patches {@link FossilMultiblockStructure} to apply server-side {@link FossilExtension} rules:
 * custom revival duration, player conditions, economy cost, failure chance, weighted result pools,
 * and post-revival commands.
 */
@Mixin(value = FossilMultiblockStructure.class, remap = false)
public abstract class FossilMultiblockStructureMixin {

  @Shadow private Fossil resultingFossil;
  @Shadow private int timeRemaining;
  @Shadow private boolean hasCreatedPokemon;
  @Shadow private UUID fossilOwnerUUID;
  @Shadow private int protectionTime;

  @Shadow public abstract void updateFossilType(World world);
  @Shadow public abstract void syncToClient(World world);
  @Shadow public abstract void markDirty(World world);

  @Unique
  private FossilExtension udp$activeExtension;

  @Unique
  private String udp$lastRevivedSpecies;

  @Inject(method = "startMachine", at = @At("RETURN"))
  private void udp$applyCustomReviveTime(World world, CallbackInfo ci) {
    FossilExtension ext = FossilExtensionService.getExtension(this.resultingFossil);
    if (ext != null && ext.getReviveTimeTicks() > 0) {
      this.timeRemaining = ext.getReviveTimeTicks();
    }
  }

  @Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
  private void udp$checkFossilConditionsAndFailure(
    BlockState blockState,
    World world,
    BlockPos blockPos,
    PlayerEntity player,
    BlockHitResult blockHitResult,
    CallbackInfoReturnable<ActionResult> cir
  ) {
    this.udp$activeExtension = null;
    this.udp$lastRevivedSpecies = null;
    if (!this.hasCreatedPokemon || !(player instanceof ServerPlayerEntity serverPlayer)) {
      return;
    }

    ItemStack stack = player.getStackInHand(Hand.MAIN_HAND);
    if (!stack.isIn(CobblemonItemTags.POKE_BALLS) && !(stack.getItem() instanceof PokeBallItem)) {
      return;
    }

    if (this.fossilOwnerUUID != null && !player.getUuid().equals(this.fossilOwnerUUID)) {
      return;
    }

    FossilExtension ext = FossilExtensionService.getExtension(this.resultingFossil);
    if (ext == null) {
      return;
    }

    RuleEngine.EvaluationResult eval = FossilExtensionService.evaluateExtraction(ext, serverPlayer);
    if (eval == RuleEngine.EvaluationResult.DENIED) {
      cir.setReturnValue(ActionResult.FAIL);
      return;
    }

    if (eval == RuleEngine.EvaluationResult.FAILED) {
      stack.decrementUnlessCreative(1, serverPlayer);
      this.hasCreatedPokemon = false;
      this.fossilOwnerUUID = null;
      this.protectionTime = -1;
      this.updateFossilType(world);
      this.syncToClient(world);
      this.markDirty(world);
      cir.setReturnValue(ActionResult.SUCCESS);
      return;
    }

    this.udp$activeExtension = ext;
  }

  @Redirect(
    method = "useWithoutItem",
    at = @At(
      value = "INVOKE",
      target = "Lcom/cobblemon/mod/common/api/fossil/Fossil;getResult()Lcom/cobblemon/mod/common/api/pokemon/PokemonProperties;"
    )
  )
  private PokemonProperties udp$resolveWeightedFossilResult(Fossil fossil) {
    FossilExtension ext = this.udp$activeExtension;
    PokemonProperties resolved = ext != null
      ? FossilExtensionService.resolveResultProperties(ext, fossil.getResult())
      : fossil.getResult();
    if (resolved != null && resolved.getSpecies() != null) {
      this.udp$lastRevivedSpecies = resolved.getSpecies();
    }
    return resolved;
  }

  @Inject(method = "useWithoutItem", at = @At("RETURN"))
  private void udp$runFossilSuccessCommands(
    BlockState blockState,
    World world,
    BlockPos blockPos,
    PlayerEntity player,
    BlockHitResult blockHitResult,
    CallbackInfoReturnable<ActionResult> cir
  ) {
    FossilExtension ext = this.udp$activeExtension;
    String species = this.udp$lastRevivedSpecies != null ? this.udp$lastRevivedSpecies : "pokemon";
    this.udp$activeExtension = null;
    this.udp$lastRevivedSpecies = null;
    if (ext != null && player instanceof ServerPlayerEntity serverPlayer && cir.getReturnValue() == ActionResult.SUCCESS) {
      FossilExtensionService.runSuccessActions(ext, serverPlayer, species);
    }
  }
}

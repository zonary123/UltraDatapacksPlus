package com.kingpixel.ultradatapacksplus.modules.requirements;

import com.cobblemon.mod.common.api.pokemon.requirement.Requirement;
import com.cobblemon.mod.common.pokemon.Pokemon;
import com.kingpixel.cobbleutils.api.PermissionApi;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import org.jetbrains.annotations.NotNull;

/**
 * Cobblemon evolution and interaction {@link Requirement} gated by a LuckPerms permission node.
 */
@Getter
@Setter
public class PermissionRequirement implements Requirement, UltraRequirementMarker {

  public static final String ADAPTER_VARIANT = "ultradatapacksplus:permission";

  private String permission = "";
  private int level = 2;

  public PermissionRequirement() {
  }

  @Override
  public boolean check(@NotNull Pokemon pokemon) {
    if (permission == null || permission.isBlank()) {
      return true;
    }
    ServerPlayerEntity owner = pokemon.getOwnerPlayer();
    if (owner == null) {
      return false;
    }
    return PermissionApi.hasPermission(owner, permission, level);
  }
}

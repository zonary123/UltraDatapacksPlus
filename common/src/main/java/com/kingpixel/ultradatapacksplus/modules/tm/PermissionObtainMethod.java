package com.kingpixel.ultradatapacksplus.modules.tm;

import com.kingpixel.cobbleutils.api.PermissionApi;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Custom Cobblemon TM {@code ObtainMethod} gated by LuckPerms or operator permission level.
 * Registered under {@code ultradatapacksplus:permission} and legacy {@code cobbleutils:permission}.
 */
@Getter
@Setter
public class PermissionObtainMethod extends BaseObtainMethod {

  public static final Identifier ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "permission");
  public static final Identifier LEGACY_ID = Identifier.of("cobbleutils", "permission");

  private String permission = "ultradatapacksplus.tm.default";
  private int level = 2;

  public PermissionObtainMethod() {
    super();
  }

  public PermissionObtainMethod(String permission, int level, boolean passive) {
    super(passive);
    this.permission = permission;
    this.level = level;
  }

  public static void register() {
    register(PermissionObtainMethod.class, ID, LEGACY_ID);
  }

  @Override
  public boolean matches(@NotNull ServerPlayerEntity player) {
    if (!UltraDatapacksPlus.config.getModules().isTmObtainMethods()) {
      return false;
    }
    try {
      if (permission == null || permission.isEmpty()) {
        return true;
      }
      return PermissionApi.hasPermission(player, permission, level);
    } catch (Exception e) {
      UltraDatapacksPlus.LOGGER.error(
        "Error checking TM permission '{}' for player '{}'",
        permission,
        player.getName().getString(),
        e
      );
      return false;
    }
  }
}

package com.kingpixel.ultradatapacksplus.modules.tm;

import com.cobblemon.mod.common.api.tms.ObtainMethod;
import com.cobblemon.mod.common.util.adapters.TMObtainMethodAdapter;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import kotlin.jvm.internal.Reflection;
import kotlin.reflect.KClass;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

/**
 * Base class for UltraDatapacksPlus custom Cobblemon {@link ObtainMethod} implementations.
 * Writes {@code "cobblemon:impossible"} over the wire so unmodified clients never disconnect
 * and never falsely display conditional passive TMs as universally unlocked.
 */
@Getter
@Setter
public abstract class BaseObtainMethod implements ObtainMethod {

  protected boolean passive = false;

  public BaseObtainMethod() {
  }

  public BaseObtainMethod(boolean passive) {
    this.passive = passive;
  }

  @Override
  public boolean getPassive() {
    return passive;
  }

  @Override
  public void writeToBuffer(@NotNull RegistryByteBuf registryByteBuf) {
    registryByteBuf.writeString("cobblemon:impossible");
  }

  public static void register(@NotNull Class<? extends ObtainMethod> clazz, @NotNull Identifier... identifiers) {
    try {
      KClass<? extends ObtainMethod> kClass = Reflection.getOrCreateKotlinClass(clazz);
      for (Identifier id : identifiers) {
        TMObtainMethodAdapter.INSTANCE.register(kClass, id);
      }
    } catch (Throwable t) {
      UltraDatapacksPlus.LOGGER.error(
        "Failed to register TM ObtainMethod {} into Cobblemon TMObtainMethodAdapter",
        clazz.getSimpleName(),
        t
      );
    }
  }
}

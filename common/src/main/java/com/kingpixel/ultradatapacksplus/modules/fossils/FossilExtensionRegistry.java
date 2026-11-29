package com.kingpixel.ultradatapacksplus.modules.fossils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import com.kingpixel.ultradatapacksplus.core.RuleEngine;
import dev.architectury.registry.ReloadListenerRegistry;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side datapack reload listener loading {@code data/<namespace>/fossil_extensions/*.json}.
 */
public final class FossilExtensionRegistry implements SynchronousResourceReloader {

  private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
  private static final Identifier RELOAD_ID = Identifier.of(UltraDatapacksPlus.MOD_ID, "fossil_extensions");
  private static final Map<Identifier, FossilExtension> EXTENSIONS = new ConcurrentHashMap<>();

  public static void register() {
    ReloadListenerRegistry.register(ResourceType.SERVER_DATA, new FossilExtensionRegistry(), RELOAD_ID);
  }

  public static @Nullable FossilExtension getByFossilId(@Nullable Identifier fossilId) {
    if (fossilId == null) {
      return null;
    }
    return EXTENSIONS.get(fossilId);
  }

  public static int size() {
    return EXTENSIONS.size();
  }

  @Override
  public void reload(ResourceManager manager) {
    EXTENSIONS.clear();
    Map<Identifier, Resource> resources = manager.findResources(
      "fossil_extensions",
      path -> path.getPath().endsWith(".json")
    );
    for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
      try (InputStreamReader reader = new InputStreamReader(entry.getValue().getInputStream(), StandardCharsets.UTF_8)) {
        FossilExtension ext = GSON.fromJson(reader, FossilExtension.class);
        if (ext == null || ext.getFossil() == null || ext.getFossil().isBlank()) {
          UltraDatapacksPlus.LOGGER.warn("Skipping fossil extension {} with missing 'fossil' field.", entry.getKey());
          continue;
        }
        Identifier fossilId = Identifier.tryParse(ext.getFossil());
        if (fossilId == null) {
          UltraDatapacksPlus.LOGGER.warn("Skipping fossil extension {} with invalid fossil ID '{}'.", entry.getKey(), ext.getFossil());
          continue;
        }
        RuleEngine.validate(ext.getRules(), "Fossil:" + fossilId);
        EXTENSIONS.put(fossilId, ext);
      } catch (Exception e) {
        UltraDatapacksPlus.LOGGER.error("Failed to load fossil extension {}", entry.getKey(), e);
      }
    }
    UltraDatapacksPlus.LOGGER.info("Loaded {} server-side fossil extensions.", EXTENSIONS.size());
  }
}

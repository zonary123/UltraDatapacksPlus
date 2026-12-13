package com.kingpixel.ultradatapacksplus.core;

import com.kingpixel.ultradatapacksplus.UltraDatapacksPlus;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.WorldSavePath;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Extracts the bundled example datapack ({@code /example_datapack/...}) into the active world's
 * {@code datapacks/ultradatapacksplus_example/} directory so server admins can inspect and test
 * every native Cobblemon extension immediately.
 */
public final class ExampleDatapackExporter {

  public static final String PACK_FOLDER_NAME = "ultradatapacksplus_example";
  private static final String RESOURCE_ROOT = "/example_datapack/";

  private static final List<String> BUNDLED_FILES = List.of(
    "pack.mcmeta",
    "data/cobblemon/berries/aguav_berry.json",
    "data/cobblemon/tms/seedbomb.json",
    "data/udp_example/fossils/mewtwo_dna.json",
    "data/udp_example/fossil_extensions/mewtwo_dna.json",
    "data/udp_example/spawn_pool_world/example_spawns.json",
    "data/udp_example/spawn_rules/example_vip_boost.json",
    "data/udp_example/species_additions/example_pikachu.json",
    "data/udp_example/pokemon_interactions/example_pet_reward.json",
    "data/udp_example/spawn_bait_effects/example_golden_carrot.json",
    "data/udp_example/dialogues/example_guide.json"
  );

  private ExampleDatapackExporter() {
  }

  public record ExportResult(boolean success, Path targetDirectory, int filesWritten, String error) {
  }

  public static ExportResult exportToWorld(@NotNull MinecraftServer server) {
    Path datapacksDir = server.getSavePath(WorldSavePath.DATAPACKS);
    Path targetDir = datapacksDir.resolve(PACK_FOLDER_NAME);
    int written = 0;

    try {
      Files.createDirectories(targetDir);
      for (String relativePath : BUNDLED_FILES) {
        String resourcePath = RESOURCE_ROOT + relativePath;
        try (InputStream in = UltraDatapacksPlus.class.getResourceAsStream(resourcePath)) {
          if (in == null) {
            UltraDatapacksPlus.LOGGER.warn("Bundled example resource not found: {}", resourcePath);
            continue;
          }
          Path dest = targetDir.resolve(relativePath);
          Files.createDirectories(dest.getParent());
          Files.copy(in, dest, StandardCopyOption.REPLACE_EXISTING);
          written++;
        }
      }
      UltraDatapacksPlus.LOGGER.info(
        "Exported example datapack ({} files) to '{}'. Run /reload to load it.",
        written,
        targetDir
      );
      return new ExportResult(true, targetDir, written, null);
    } catch (IOException e) {
      UltraDatapacksPlus.LOGGER.error("Failed to export example datapack to '{}'.", targetDir, e);
      return new ExportResult(false, targetDir, written, e.getMessage());
    }
  }
}

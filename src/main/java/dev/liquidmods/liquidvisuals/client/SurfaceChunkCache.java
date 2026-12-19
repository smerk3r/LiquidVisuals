package dev.liquidmods.liquidvisuals.client;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Port of Liquidum's local surface-snapshot cache to Mojang mappings.
 * Captures only chunks already delivered to the client; it never creates or
 * renders phantom chunks and never changes server-side chunk delivery.
 */
final class SurfaceChunkCache {
    private static final Logger LOGGER = LoggerFactory.getLogger("su35opt-cache");
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "SU-35-OPT-Cache-IO");
        thread.setDaemon(true);
        return thread;
    });

    private SurfaceChunkCache() {}

    static void capture(ClientLevel world, LevelChunk chunk) {
        ChunkPos pos = chunk.getPos();
        int[] heights = new int[256];
        String[] blocks = new String[256];

        // Read world state on the client thread; only immutable data goes to IO.
        for (int z = 0; z < 16; z++) {
            for (int x = 0; x < 16; x++) {
                int index = z * 16 + x;
                int worldX = pos.getMinBlockX() + x;
                int worldZ = pos.getMinBlockZ() + z;
                int y = world.getHeight(Heightmap.Types.WORLD_SURFACE, worldX, worldZ);
                heights[index] = y;
                if (y > world.getMinY()) {
                    blocks[index] = BuiltInRegistries.BLOCK.getKey(
                            world.getBlockState(new BlockPos(worldX, y - 1, worldZ)).getBlock()
                    ).toString();
                } else {
                    blocks[index] = "minecraft:air";
                }
            }
        }

        // ResourceKey's mapped accessor differs between Minecraft mapping sets;
        // toString() is available on every supported mapping and remains unique.
        String dimension = world.dimension().toString()
                .replaceAll("[^a-zA-Z0-9._-]", "_");
        Path file = FabricLoader.getInstance().getConfigDir()
                .resolve("su35opt/cache")
                .resolve(dimension)
                .resolve(pos.x + "_" + pos.z + ".csv");

        IO.execute(() -> {
            try {
                Files.createDirectories(file.getParent());
                try (BufferedWriter writer = Files.newBufferedWriter(file,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    writer.write("# SU-35 OPT surface snapshot v1; chunk=" + pos.x + "," + pos.z);
                    writer.newLine();
                    for (int i = 0; i < 256; i++) {
                        writer.write(heights[i] + "," + blocks[i]);
                        writer.newLine();
                    }
                }
            } catch (Exception exception) {
                LOGGER.error("Failed to cache chunk {}", pos, exception);
            }
        });
    }
}

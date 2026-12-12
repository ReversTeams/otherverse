package com.shermansplanet.otherverse.devtest;

import com.shermansplanet.otherverse.Otherverse;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Port smoke test, run with `gradlew runGameTestServer`. Not shipped: excluded from the jar in build.gradle.
 * Creates every Pact Magic item stack, places every block, and spawns every entity type on a real server.
 */
@GameTestHolder(Otherverse.MODID)
@PrefixGameTestTemplate(false)
public class BootTests {
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    @GameTest(template = "devtest_empty", timeoutTicks = 200)
    public static void registryContent(GameTestHelper helper) {
        List<String> failures = new ArrayList<>();
        int items = 0, blocks = 0, entities = 0;

        for (var item : BuiltInRegistries.ITEM) {
            var id = BuiltInRegistries.ITEM.getKey(item);
            if (!id.getNamespace().equals(Otherverse.MODID)) continue;
            items++;
            try {
                var stack = new ItemStack(item);
                stack.getHoverName();
                item.getDefaultInstance();
            } catch (Throwable t) {
                failures.add("item " + id + ": " + t);
            }
        }

        var pos = new BlockPos(2, 2, 2);
        for (var block : BuiltInRegistries.BLOCK) {
            var id = BuiltInRegistries.BLOCK.getKey(block);
            if (!id.getNamespace().equals(Otherverse.MODID)) continue;
            blocks++;
            try {
                helper.setBlock(pos, block.defaultBlockState());
                helper.setBlock(pos, Blocks.AIR.defaultBlockState());
            } catch (Throwable t) {
                failures.add("block " + id + ": " + t);
            }
        }

        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            var id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
            if (!id.getNamespace().equals(Otherverse.MODID)) continue;
            entities++;
            try {
                var e = type.create(helper.getLevel());
                if (e == null) {
                    failures.add("entity " + id + ": create() returned null");
                    continue;
                }
                var abs = helper.absolutePos(pos);
                e.moveTo(abs.getX() + 0.5, abs.getY(), abs.getZ() + 0.5, 0, 0);
                helper.getLevel().addFreshEntity(e);
                e.tick();
            } catch (Throwable t) {
                failures.add("entity " + id + ": " + t);
            }
        }

        final int fi = items, fb = blocks, fe = entities;
        LOGGER.info("[BootTests] checked {} items, {} blocks, {} entity types; {} failures", fi, fb, fe, failures.size());
        failures.forEach(f -> LOGGER.error("[BootTests] FAIL {}", f));

        // let spawned entities live a few ticks so their AI/tick code runs, then clean up
        helper.runAfterDelay(40, () -> {
            helper.killAllEntities();
            if (failures.isEmpty()) helper.succeed();
            else helper.fail(failures.size() + " registry content failures, see log ([BootTests])");
        });
    }
}

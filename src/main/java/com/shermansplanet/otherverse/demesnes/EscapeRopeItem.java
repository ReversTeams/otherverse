package com.shermansplanet.otherverse.demesnes;
import net.minecraft.world.level.portal.DimensionTransition;
import com.shermansplanet.otherverse.ItemData;

import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.diagrams.DiagramManager;
import com.shermansplanet.otherverse.ruins.RuinsManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class EscapeRopeItem extends Item {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int[] cooldowns = new int[]{20, 5, 1};
    private static final String cooldownKey = "escape_rope_cooldown";

    public EscapeRopeItem(Properties p_41383_) {
        super(p_41383_);
    }

    public static void removeCooldown(ServerPlayer player) {
        player.getPersistentData().remove(cooldownKey);
    }

    @Override
    public InteractionResult useOn(UseOnContext ctx) {
        return onUse(ctx.getLevel(), ctx.getPlayer(), ctx.getHand(), ctx.getClickLocation(), true).getResult();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return onUse(level, player, hand, player.position(), false);
    }

    private InteractionResultHolder<ItemStack> onUse(Level level, Player player, InteractionHand hand, Vec3 pos, boolean fromBlock) {
        var demesne = DemesnesManager.getData(player);
        var itemstack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel sl)) {
            return InteractionResultHolder.success(itemstack);
        }

        var playerLevelId = DiagramManager.getDimensionHash(level);
        if (demesne != null && DemesnesManager.getData(sl, BlockPos.containing(pos)) == demesne) {
            var tag = ItemData.getOrCreateTag(itemstack);
            tag.putFloat("escape_rope_x", (float) pos.x);
            tag.putFloat("escape_rope_y", (float) pos.y);
            tag.putFloat("escape_rope_z", (float) pos.z);
            tag.putInt("level_id", playerLevelId);
            for (var i = 0; i < 8; i++) {
                sl.sendParticles(ParticleTypes.GLOW, pos.x, pos.y, pos.z, 1, 0, 0.1f, 0, 0.02D);
            }
            player.displayClientMessage(Component.translatable(fromBlock
                    ? "otherverse.escape_rope.destination_clicked"
                    : "otherverse.escape_rope.destination_current"), true);
            return InteractionResultHolder.consume(itemstack);
        }

        if (!ItemData.hasTag(itemstack) || !ItemData.getTag(itemstack).contains("escape_rope_x")) {
            if (player instanceof ServerPlayer sp && sp.level().dimension().location().getPath().equals("ruins")) {
                if (!player.getAbilities().instabuild) {
                    itemstack.shrink(1);
                    if (itemstack.isEmpty()) player.getInventory().removeItem(itemstack);
                }
                RuinsManager.returnFromRuins(sp);
                return InteractionResultHolder.success(itemstack);
            }
        }

        if (demesne == null) {
            return InteractionResultHolder.success(itemstack);
        }

        if (demesne.getPerkLevel(DemesnesManager.DemesnePerk.HOME) == 0)
            return InteractionResultHolder.success(itemstack);

        long currentTime = System.currentTimeMillis();
        if (!player.getAbilities().instabuild && player.getPersistentData().contains(cooldownKey)) {
            var t = player.getPersistentData().getLong(cooldownKey);
            if (currentTime < t) {
                long minutes = TimeUnit.MILLISECONDS.toMinutes(t - currentTime);
                long seconds = TimeUnit.MILLISECONDS.toSeconds(t - currentTime - TimeUnit.MINUTES.toMillis(minutes));
                player.displayClientMessage(Component.translatable("otherverse.escape_rope.cooldown", minutes, seconds), false);
                return InteractionResultHolder.pass(itemstack);
            }
        }

        var x = (demesne.minPos.getX() + demesne.maxPos.getX()) / 2f;
        var z = (demesne.minPos.getZ() + demesne.maxPos.getZ()) / 2f;
        var y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) x, (int) z) + 1f;
        var fromSetPosition = false;

        var destLevel = DiagramManager.levelFromHash(sl, demesne.levelId);

        if (ItemData.hasTag(itemstack) && ItemData.getTag(itemstack).contains("escape_rope_x")) {
            var newx = ItemData.getTag(itemstack).getFloat("escape_rope_x");
            var newy = ItemData.getTag(itemstack).getFloat("escape_rope_y");
            var newz = ItemData.getTag(itemstack).getFloat("escape_rope_z");
            var levelId = ItemData.getTag(itemstack).getInt("level_id");
            if (levelId == demesne.levelId && DemesnesManager.getData(destLevel, BlockPos.containing(newx, newy, newz)) == demesne) {
                x = newx;
                y = newy;
                z = newz;
                fromSetPosition = true;
            }
        }

        if (playerLevelId != demesne.levelId) {
            var playerPos = new Vec3(x, y, z);
            boolean finalFromSetPosition = fromSetPosition;
            var dstPos = playerPos;
            if (!finalFromSetPosition) {
                destLevel.getPoiManager().ensureLoadedAndValid(destLevel, BlockPos.containing(dstPos), 16);
                var airBlocks = 0;
                var blockX = (int) Math.round(dstPos.x);
                var blockZ = (int) Math.round(dstPos.z);
                for (var blockY = destLevel.getMaxBuildHeight(); blockY >= destLevel.getMinBuildHeight(); blockY--) {
                    var blockState = destLevel.getBlockState(new BlockPos(blockX, blockY, blockZ));
                    if (blockState.is(Blocks.BEDROCK) || blockState.is(Blocks.LAVA)) {
                        airBlocks = 0;
                        continue;
                    }
                    if (airBlocks >= 2 && !blockState.isAir()) {
                        dstPos = new Vec3(blockX + 0.5f, blockY + 1, blockZ + 0.5f);
                        break;
                    }
                    if (blockState.isAir()) airBlocks++;
                }
            }
            player = (Player) player.changeDimension(new DimensionTransition(destLevel, dstPos, Vec3.ZERO,
                    player.getYRot(), player.getXRot(), DimensionTransition.DO_NOTHING));
        } else {
            player.teleportTo(x, y, z);
            sl.playSound(null, x, y, z, SoundEvents.PORTAL_TRAVEL, SoundSource.PLAYERS, 1, 1);
        }

        player.getPersistentData().putLong(cooldownKey, currentTime +
                cooldowns[demesne.getPerkLevel(DemesnesManager.DemesnePerk.HOME) - 1] * 1000 * 60);

        if (!player.getAbilities().instabuild) {
            itemstack.shrink(1);
            if (itemstack.isEmpty()) player.getInventory().removeItem(itemstack);
        }

        return InteractionResultHolder.consume(itemstack);
    }

}

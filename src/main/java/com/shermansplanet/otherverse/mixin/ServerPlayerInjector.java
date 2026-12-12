package com.shermansplanet.otherverse.mixin;

import com.shermansplanet.otherverse.demesnes.DemesnesManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** Was in PlayerInjector: Player#findRespawnPositionAndUseSpawnBlock moved to ServerPlayer in 1.21. */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerInjector {
    @Inject(method = "findRespawnAndUseSpawnBlock", at = @At(value = "HEAD"), cancellable = true)
    private static void otherverse$demesneBedRespawn(ServerLevel level, BlockPos pos, float angle, boolean forced, boolean keepInventory,
                                                     CallbackInfoReturnable<Optional<ServerPlayer.RespawnPosAngle>> ci) {
        BlockState blockstate = level.getBlockState(pos);
        if (!(blockstate.getBlock() instanceof BedBlock)) return;
        var demesne = DemesnesManager.getData(level, pos);
        if (demesne == null || demesne.getPerkLevel(DemesnesManager.DemesnePerk.SPAWN_SET) == 0) return;
        ci.setReturnValue(BedBlock.findStandUpPosition(EntityType.PLAYER, level, pos, blockstate.getValue(BedBlock.FACING), angle)
                .map(standUp -> new ServerPlayer.RespawnPosAngle(standUp, angle)));
    }
}

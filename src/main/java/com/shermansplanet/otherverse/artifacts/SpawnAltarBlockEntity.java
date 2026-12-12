package com.shermansplanet.otherverse.artifacts;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;

import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Otherverse;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;

public class SpawnAltarBlockEntity extends BlockEntity {

    private static final Logger LOGGER = LogUtils.getLogger();

    public EntityType<? extends LivingEntity> spawnType;
    public LivingEntity displayEntity;

    @Override
    public void onLoad() {
        super.onLoad();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (spawnType != null) {
            tag.putString("spawn_altar_type", BuiltInRegistries.ENTITY_TYPE.getKey(spawnType).toString());
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("spawn_altar_type")) {
            spawnType = (EntityType<? extends LivingEntity>) BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(tag.getString("spawn_altar_type")));
            if (displayEntity != null) {
                displayEntity.discard();
            }
            if (level != null) {
                displayEntity = spawnType.create(level);
            }
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        loadAdditional(tag, registries);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider registries) {
        CompoundTag tag = pkt.getTag();
        if (tag != null) {
            loadAdditional(tag, registries);
        }
    }

    public SpawnAltarBlockEntity(BlockPos pos, BlockState state) {
        super(Otherverse.SPAWN_ALTAR_ENTITY.get(), pos, state);
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos blockPos, BlockState blockState, T t) {
        var altar = (SpawnAltarBlockEntity) t;
        if (altar.displayEntity == null && level != null && altar.spawnType != null) {
            altar.displayEntity = altar.spawnType.create(level);
        }
        if(level instanceof ServerLevel sl && sl.getGameTime() % 20 == 5) ArtifactManager.trySpawn(sl, blockPos);
    }
}

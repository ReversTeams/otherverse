package com.shermansplanet.otherverse.echoes;
import net.minecraft.core.registries.BuiltInRegistries;

import javax.annotation.Nullable;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class EchoSyncedData extends EchoData {

  private SynchedEntityData dataManager;

  /** Wraps the already-built synced data (1.21 defines entries up front through a Builder). */
  public EchoSyncedData(SynchedEntityData dataManager) {
    super();
    this.dataManager = dataManager;
  }

  /** Called from EchoEntity#defineSynchedData(Builder): same defaults as the 1.20 register(). */
  public static void define(SynchedEntityData.Builder builder, @Nullable EntityType<?> innerEntity) {
    builder.define(EchoEntity.WATCHERID_INNER,
        innerEntity == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(innerEntity).toString());
    builder.define(EchoEntity.WATCHERID_PLAYERID, "");
    builder.define(EchoEntity.WATCHERID_PLAYERNAME, "");
  }

  @Nullable
  @Override
  public EntityType<?> getInnerEntityType() {
    String entityName = dataManager.get(EchoEntity.WATCHERID_INNER);
    return entityName.isEmpty() ? null
        : BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(entityName));
  }

  @Override
  public void setInnerEntityType(EntityType<?> innerEntityType) {
    dataManager.set(EchoEntity.WATCHERID_INNER, innerEntityType == null ? "" : BuiltInRegistries.ENTITY_TYPE.getKey(innerEntityType).toString());
  }

  @Override
  public String getPlayerId() {
    return dataManager.get(EchoEntity.WATCHERID_PLAYERID);
  }

  @Override
  public void setPlayerId(String playerId) {
    this.dataManager.set(EchoEntity.WATCHERID_PLAYERID, playerId);
  }

  @Override
  public String getPlayerName() {
    return dataManager.get(EchoEntity.WATCHERID_PLAYERNAME);
  }

  @Override
  public void setPlayerName(String playerName) {
    this.dataManager.set(EchoEntity.WATCHERID_PLAYERNAME, playerName);
  }

}

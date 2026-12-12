package com.shermansplanet.otherverse.mixin;
import net.minecraft.tags.BlockTags;
import net.minecraft.client.resources.PlayerSkin;

import com.mojang.authlib.GameProfile;
import com.shermansplanet.otherverse.Otherverse;
import com.shermansplanet.otherverse.familiar.FamiliarManager;
import com.shermansplanet.otherverse.familiar.ITextureSetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.ProfilePublicKey;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerInjector extends Player implements ITextureSetter {
    private ResourceLocation overrideTexture;

    public AbstractClientPlayerInjector(Level p_219727_, BlockPos p_219728_, float p_219729_, GameProfile p_219730_, @Nullable ProfilePublicKey p_219731_) {
        super(p_219727_, p_219728_, p_219729_, p_219730_);
    }

    @Override
    public boolean isSpectator() {
        PlayerInfo playerinfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getGameProfile().getId());
        return playerinfo != null && playerinfo.getGameMode() == GameType.SPECTATOR;
    }

    @Override
    public boolean isCreative() {
        PlayerInfo playerinfo = Minecraft.getInstance().getConnection().getPlayerInfo(this.getGameProfile().getId());
        return playerinfo != null && playerinfo.getGameMode() == GameType.CREATIVE;
    }

    // 1.20.2+ replaced getSkinTextureLocation() with getSkin() returning a PlayerSkin record
    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    public void onGetSkin(CallbackInfoReturnable<PlayerSkin> ci) {
        if (overrideTexture != null) {
            var skin = ci.getReturnValue();
            ci.setReturnValue(new PlayerSkin(overrideTexture, skin.textureUrl(), skin.capeTexture(),
                    skin.elytraTexture(), skin.model(), skin.secure()));
        }
    }

    @Override
    protected float getBlockSpeedFactor() {
        // Snuffer familiars walk on soul sand/soil like Soul Speed (vanilla now handles the enchantment itself)
        if (FamiliarManager.hasFamiliarType(this, Otherverse.SNUFFER.get())
                && this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).is(BlockTags.SOUL_SPEED_BLOCKS)) {
            return 1.0F;
        }
        return super.getBlockSpeedFactor();
    }

    @Override
    public void setTexture(ResourceLocation rl) {
        if (overrideTexture != null && rl == null) {
            Minecraft.getInstance().getTextureManager().release(overrideTexture);
        }
        overrideTexture = rl;
    }

    @Shadow
    protected PlayerInfo getPlayerInfo() {
        return null;
    }

    public boolean isSkinLoadedForReskin() {
        var playerInfo = getPlayerInfo();
        if (playerInfo == null) return false;
        return !playerInfo.getSkin().texture().equals(DefaultPlayerSkin.get(playerInfo.getProfile().getId()).texture());
    }
}

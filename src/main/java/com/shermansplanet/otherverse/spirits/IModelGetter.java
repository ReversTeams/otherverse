package com.shermansplanet.otherverse.spirits;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;

import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;

public interface IModelGetter {
    public BlockModel loadBlockModelPublic(ResourceLocation p_119365_) throws IOException;

    public ItemModelGenerator getItemModelGenerator();

    /** Blockstate variant models are keyed by ModelResourceLocation in 1.21 (no longer reachable via getModel). */
    public UnbakedModel getTopLevelModelPublic(ModelResourceLocation location);
}

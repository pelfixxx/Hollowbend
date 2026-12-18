package com.hollowbend.client;

import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.EnderMan;

/**
 * Uses the Enderman model (tall and thin, close to Slender Man's silhouette)
 * with a dedicated texture. The texture shipped here is a placeholder.
 */
public class SlenderManRenderer extends EndermanRenderer {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("hollowbend", "textures/entity/slender_man.png");

    public SlenderManRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation getTextureLocation(EnderMan entity) {
        return TEXTURE;
    }
}

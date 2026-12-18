package com.hollowbend.client;

import net.minecraft.client.renderer.entity.EndermanRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EndermanRenderState;
import net.minecraft.resources.ResourceLocation;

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
    public ResourceLocation getTextureLocation(EndermanRenderState state) {
        return TEXTURE;
    }
}

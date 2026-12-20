package com.hollowbend.client;

import com.hollowbend.entity.SlenderManEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.ResourceLocation;

public class SlenderManRenderer extends MobRenderer<SlenderManEntity, LivingEntityRenderState, SlenderManModel> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("hollowbend", "textures/entity/slender_man.png");

    public SlenderManRenderer(EntityRendererProvider.Context context) {
        super(context, new SlenderManModel(context.bakeLayer(SlenderManModel.LAYER)), 0.5F);
    }

    @Override
    public LivingEntityRenderState createRenderState() {
        return new LivingEntityRenderState();
    }

    @Override
    public ResourceLocation getTextureLocation(LivingEntityRenderState state) {
        return TEXTURE;
    }
}

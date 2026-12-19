package com.hollowbend.client;

import com.hollowbend.HollowBend;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

public class HollowBendClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(HollowBend.SLENDER_MAN, SlenderManRenderer::new);
    }
}

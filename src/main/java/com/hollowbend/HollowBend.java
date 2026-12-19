package com.hollowbend;

import com.hollowbend.entity.SlenderManEntity;
import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

public class HollowBend implements ModInitializer {
    public static final String MOD_ID = "hollowbend";
    public static final int NOTE_COUNT = 6;

    public static final EntityType<SlenderManEntity> SLENDER_MAN = registerSlenderMan();

    public static final SoundEvent WHISPER = Registry.register(
            BuiltInRegistries.SOUND_EVENT, id("whisper"), SoundEvent.createVariableRangeEvent(id("whisper")));

    // Per-player data, saved with the player (Fabric's replacement for NeoForge persistent data).
    public static final AttachmentType<Integer> TICKS =
            AttachmentRegistry.create(id("ticks"), b -> b.initializer(() -> 0).persistent(Codec.INT));
    public static final AttachmentType<Integer> SANITY =
            AttachmentRegistry.create(id("sanity"), b -> b.initializer(() -> HorrorMath.MAX_SANITY).persistent(Codec.INT));
    public static final AttachmentType<List<Integer>> NOTES =
            AttachmentRegistry.create(id("notes"), b -> b.initializer(ArrayList::new).persistent(Codec.INT.listOf()));

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private static EntityType<SlenderManEntity> registerSlenderMan() {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id("slender_man"));
        EntityType<SlenderManEntity> type = EntityType.Builder.of(SlenderManEntity::new, MobCategory.MONSTER)
                .sized(0.6F, 2.9F)
                .clientTrackingRange(10)
                .build(key);
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, type);
    }

    @Override
    public void onInitialize() {
        FabricDefaultAttributeRegistry.register(SLENDER_MAN, SlenderManEntity.createAttributes());

        for (int i = 1; i <= NOTE_COUNT; i++) {
            ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id("field_note_" + i));
            Registry.register(BuiltInRegistries.ITEM, key,
                    new FieldNoteItem(i, new Item.Properties().setId(key).stacksTo(1)));
        }

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                HorrorController.tickPlayer(player);
            }
        });
    }
}

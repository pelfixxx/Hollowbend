package com.hollowbend;

import com.hollowbend.entity.SlenderManEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(HollowBend.MOD_ID)
public class HollowBend {
    public static final String MOD_ID = "hollowbend";
    public static final int NOTE_COUNT = 6;

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MOD_ID);

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, MOD_ID);

    public static final DeferredHolder<EntityType<?>, EntityType<SlenderManEntity>> SLENDER_MAN =
            ENTITIES.register("slender_man", () -> EntityType.Builder
                    .of(SlenderManEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 2.9F)
                    .clientTrackingRange(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE,
                            ResourceLocation.fromNamespaceAndPath(MOD_ID, "slender_man"))));

    public static final DeferredHolder<SoundEvent, SoundEvent> WHISPER =
            SOUNDS.register("whisper", () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(MOD_ID, "whisper")));

    public HollowBend(IEventBus modBus) {
        ENTITIES.register(modBus);
        SOUNDS.register(modBus);
        ITEMS.register(modBus);

        for (int i = 1; i <= NOTE_COUNT; i++) {
            final int noteId = i;
            ITEMS.register("field_note_" + i,
                    () -> new FieldNoteItem(noteId, new Item.Properties().stacksTo(1)));
        }

        modBus.addListener(this::onEntityAttributes);
        NeoForge.EVENT_BUS.register(new HorrorController());
    }

    private void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(SLENDER_MAN.get(), SlenderManEntity.createAttributes().build());
    }
}

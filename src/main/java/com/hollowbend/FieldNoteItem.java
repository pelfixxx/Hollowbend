package com.hollowbend;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * A found note. Reading it shows the text in chat and records it in the player's log,
 * so the collected story survives logging out.
 */
public class FieldNoteItem extends Item {
    private final int noteId;

    public FieldNoteItem(int noteId, Properties properties) {
        super(properties);
        this.noteId = noteId;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            HorrorController.recordNote(serverPlayer, noteId);
            serverPlayer.sendSystemMessage(Component.translatable("hollowbend.note." + noteId));
        }
        return InteractionResultHolder.success(held);
    }
}

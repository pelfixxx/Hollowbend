package com.hollowbend;

import com.hollowbend.entity.SlenderManEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.List;

/**
 * Runs the Slender Man state machine for each server player.
 * Phase rises with play time (see HorrorMath). Sanity drops while the creature is seen
 * and recovers while it is not. Each creature belongs to one player.
 */
public final class HorrorController {
    private static final int SPAWN_CHANCE = 200;       // 1 in N checks when none is nearby
    private static final double SEARCH_RADIUS = 128.0; // must be larger than DESPAWN_DISTANCE
    private static final double DESPAWN_DISTANCE = 96.0;
    private static final String TAG_TICKS = "hollowbend.ticks";
    private static final String TAG_SANITY = "hollowbend.sanity";
    private static final String TAG_NOTES = "hollowbend.notes";

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (player.tickCount % HorrorMath.UPDATE_INTERVAL != 0) return;

        CompoundTag data = player.getPersistentData();
        int ticks = data.getInt(TAG_TICKS) + HorrorMath.UPDATE_INTERVAL;
        data.putInt(TAG_TICKS, ticks);

        int sanity = data.contains(TAG_SANITY) ? data.getInt(TAG_SANITY) : HorrorMath.MAX_SANITY;
        int phase = HorrorMath.phaseFor(ticks);
        ServerLevel level = player.serverLevel();
        RandomSource rnd = player.getRandom();

        SlenderManEntity sm = findOwned(player, level);

        if (sm == null) {
            if (rnd.nextInt(SPAWN_CHANCE) == 0) {
                sm = spawnOnRing(player, level, 24 + rnd.nextDouble() * 8);
            }
            sanity = HorrorMath.regenerate(sanity, ticks);
        } else {
            double dist = sm.distanceTo(player);
            if (dist > DESPAWN_DISTANCE) {
                sm.discard();
                sm = null;
                player.displayClientMessage(Component.translatable("hollowbend.message.gone"), true);
                sanity = HorrorMath.regenerate(sanity, ticks);
            } else {
                sm.setPhase(phase);
                boolean seen = isLookedAt(player, sm);
                if (seen) {
                    sanity = HorrorMath.drain(sanity, ticks, phase);
                    sm.getLookControl().setLookAt(player);
                    if (ticks % 200 == 0) {
                        player.displayClientMessage(Component.translatable("hollowbend.message.watched"), true);
                    }
                    if (dist < 8) {
                        // Approaching while it is watched makes it vanish, as the design requires.
                        sm.getNavigation().stop();
                        teleportToRing(player, sm, level, 30 + rnd.nextDouble() * 6);
                        player.displayClientMessage(Component.translatable("hollowbend.message.gone"), true);
                    }
                } else {
                    sanity = HorrorMath.regenerate(sanity, ticks);
                    if (phase >= 2 && dist > 10 && rnd.nextInt(60) == 0) {
                        teleportBehind(player, sm, level);
                    }
                    if (phase >= 4) {
                        sm.getNavigation().moveTo(player, 1.0D);
                    }
                }
                if (phase >= 4 && dist < 3) {
                    player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60));
                }
            }
        }

        sanity += Anomalies.tick(player, level, phase, ticks, sm);
        sanity = HorrorMath.clamp(sanity);
        data.putInt(TAG_SANITY, sanity);

        if (sanity == 0) {
            player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100));
            if (ticks % 400 == 0) {
                player.displayClientMessage(Component.translatable("hollowbend.message.collapse"), true);
            }
        }
    }

    /** Saves a read note in the player's log, once per note. */
    public static void recordNote(ServerPlayer player, int noteId) {
        CompoundTag data = player.getPersistentData();
        ListTag notes = data.getList(TAG_NOTES, Tag.TAG_INT);
        for (Tag tag : notes) {
            if (tag instanceof NumericTag number && number.intValue() == noteId) return;
        }
        notes.add(IntTag.valueOf(noteId));
        data.put(TAG_NOTES, notes);
    }

    /**
     * Finds the creature that belongs to this player. Creatures with no owner (lost after a
     * world reload) are removed when a player is near them, so they cannot pile up.
     */
    private static SlenderManEntity findOwned(ServerPlayer player, ServerLevel level) {
        AABB box = player.getBoundingBox().inflate(SEARCH_RADIUS);
        List<SlenderManEntity> nearby = level.getEntitiesOfClass(SlenderManEntity.class, box);
        SlenderManEntity mine = null;
        for (SlenderManEntity sm : nearby) {
            if (sm.getTargetId() == null) {
                sm.discard();
            } else if (mine == null && player.getUUID().equals(sm.getTargetId())) {
                mine = sm;
            }
        }
        return mine;
    }

    private static boolean isLookedAt(ServerPlayer player, SlenderManEntity sm) {
        Vec3 toSm = sm.position()
                .add(0, sm.getBbHeight() * 0.5, 0)
                .subtract(player.getEyePosition())
                .normalize();
        return player.getViewVector(1.0F).dot(toSm) > 0.6 && player.hasLineOfSight(sm);
    }

    private static SlenderManEntity spawnOnRing(ServerPlayer player, ServerLevel level, double distance) {
        RandomSource rnd = player.getRandom();
        double angle = rnd.nextDouble() * Math.PI * 2.0;
        double x = player.getX() + Math.cos(angle) * distance;
        double z = player.getZ() + Math.sin(angle) * distance;
        double y = groundY(level, x, z);
        float yaw = (float) Math.toDegrees(Math.atan2(player.getZ() - z, player.getX() - x)) - 90.0F;

        SlenderManEntity sm = new SlenderManEntity(HollowBend.SLENDER_MAN.get(), level);
        sm.moveTo(x, y, z, yaw, 0.0F);
        sm.setTargetId(player.getUUID());
        level.addFreshEntity(sm);
        return sm;
    }

    private static void teleportToRing(ServerPlayer player, SlenderManEntity sm, ServerLevel level, double distance) {
        double angle = player.getRandom().nextDouble() * Math.PI * 2.0;
        double x = player.getX() + Math.cos(angle) * distance;
        double z = player.getZ() + Math.sin(angle) * distance;
        sm.moveTo(x, groundY(level, x, z), z);
    }

    private static void teleportBehind(ServerPlayer player, SlenderManEntity sm, ServerLevel level) {
        Vec3 back = player.getLookAngle().multiply(-1, 0, -1).normalize().scale(10);
        double x = player.getX() + back.x;
        double z = player.getZ() + back.z;
        sm.moveTo(x, groundY(level, x, z), z);
    }

    private static double groundY(ServerLevel level, double x, double z) {
        return level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z));
    }
}

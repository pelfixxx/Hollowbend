package com.hollowbend;

import com.hollowbend.entity.SlenderManEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Short, unscripted events that happen when the player is not expecting them.
 * Returns the sanity change so the controller can apply it.
 */
public final class Anomalies {
    private static final int TORCH_RADIUS = 12;
    private static final int MAX_TORCHES_PER_DISTORTION = 6;
    private static final int DISTORTION_INTERVAL = 600;       // ticks

    private Anomalies() {
    }

    public static int tick(ServerPlayer player, ServerLevel level, int phase, int ticks, SlenderManEntity sm) {
        RandomSource rnd = player.getRandom();
        int sanityDelta = 0;

        // Roughly one event every few minutes, and more often in later phases.
        int chance = 900 - phase * 150;
        if (rnd.nextInt(chance) == 0) {
            switch (rnd.nextInt(3)) {
                case 0 -> {
                    // A whisper from a point the player cannot see.
                    double angle = rnd.nextDouble() * Math.PI * 2.0;
                    double x = player.getX() + Math.cos(angle) * 5.0;
                    double z = player.getZ() + Math.sin(angle) * 5.0;
                    level.playSound(null, x, player.getY(), z, HollowBend.WHISPER.get(),
                            SoundSource.AMBIENT, 1.0F, 0.8F + rnd.nextFloat() * 0.4F);
                    sanityDelta -= 2;
                }
                case 1 -> {
                    // Footsteps behind the player, with nothing making them.
                    double yawRad = Math.toRadians(player.getYRot());
                    double x = player.getX() + Math.sin(yawRad) * 4.0;
                    double z = player.getZ() - Math.cos(yawRad) * 4.0;
                    level.playSound(null, x, player.getY(), z, SoundEvents.STONE_STEP,
                            SoundSource.AMBIENT, 0.8F, 0.7F);
                }
                case 2 -> {
                    // A brief blackout of the view, from phase 1 on.
                    if (phase >= 1) {
                        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40));
                        sanityDelta -= 1;
                    }
                }
                default -> {
                }
            }
        }

        // Distortion from phase 3: torches near the creature go out.
        if (phase >= 3 && sm != null && ticks % DISTORTION_INTERVAL == 0) {
            distort(level, sm.blockPosition());
        }
        return sanityDelta;
    }

    private static void distort(ServerLevel level, BlockPos center) {
        int removed = 0;
        for (BlockPos pos : BlockPos.betweenClosed(
                center.offset(-TORCH_RADIUS, -3, -TORCH_RADIUS),
                center.offset(TORCH_RADIUS, 3, TORCH_RADIUS))) {
            if (removed >= MAX_TORCHES_PER_DISTORTION) break;
            BlockState state = level.getBlockState(pos);
            if (state.is(Blocks.TORCH) || state.is(Blocks.WALL_TORCH)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                removed++;
            }
        }
    }
}

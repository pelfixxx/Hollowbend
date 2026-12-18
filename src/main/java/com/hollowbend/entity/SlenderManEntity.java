package com.hollowbend.entity;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Slender Man is a server-driven presence, not a combat mob.
 * It has no vanilla Enderman goals and cannot be damaged.
 * HorrorController decides when it appears, watches, teleports or hunts.
 * Each instance belongs to one player (targetId), so multiplayer worlds get separate creatures.
 */
public class SlenderManEntity extends EnderMan {
    private int phase = 0;
    private UUID targetId;

    public SlenderManEntity(EntityType<? extends EnderMan> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    @Override
    protected void registerGoals() {
        // Intentionally empty: behaviour is driven by HorrorController.
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    public int getPhase() {
        return phase;
    }

    public void setPhase(int phase) {
        this.phase = Math.max(0, Math.min(4, phase));
    }

    public UUID getTargetId() {
        return targetId;
    }

    public void setTargetId(UUID targetId) {
        this.targetId = targetId;
    }
}

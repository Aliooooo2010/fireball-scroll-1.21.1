package com.drawer.fireballscroll.entity;

import com.drawer.fireballscroll.client.ScreenShakeManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FireballProjectileEntity extends Projectile {
    private static final EntityDataAccessor<Float> DATA_CHARGE =
            SynchedEntityData.defineId(FireballProjectileEntity.class, EntityDataSerializers.FLOAT);

    private int ticksInAir = 0;

    public FireballProjectileEntity(EntityType<? extends Projectile> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(DATA_CHARGE, 0.0f);
    }

    public void setChargeAmount(float charge) {
        float clamped = Mth.clamp(charge, 0.0f, 1.0f);
        this.entityData.set(DATA_CHARGE, clamped);
        float visualScale = getVisualScale(clamped);
        this.refreshDimensions();
        this.setBoundingBox(this.makeBoundingBox().inflate((visualScale - 1.0) * 0.25));
    }

    public float getChargeAmount() {
        return this.entityData.get(DATA_CHARGE);
    }

    public static float getVisualScale(float charge) {
        return 0.45f + (float) Math.pow(Mth.clamp(charge, 0.0f, 1.0f), 1.25) * 2.95f;
    }

    public float getExplosionRadius() {
        return 1.5f + (getChargeAmount() * 6.0f);
    }

    @Override
    public void tick() {
        super.tick();
        ticksInAir++;

        if (ticksInAir > 200) {
            this.discard();
            return;
        }

        HitResult hitResult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hitResult.getType() != HitResult.Type.MISS) {
            this.onHit(hitResult);
            return;
        }

        Vec3 motion = this.getDeltaMovement();
        this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);
        this.updateRotation();

        float scale = getVisualScale(getChargeAmount());
        if (this.level() instanceof ServerLevel serverLevel) {
            int count = Math.max(2, Math.round(scale * 5));
            double radius = 0.15 * scale;
            serverLevel.sendParticles(ParticleTypes.FLAME,
                    this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(),
                    count, radius, radius, radius, 0.02);

            if (getChargeAmount() > 0.4f) {
                serverLevel.sendParticles(ParticleTypes.SMOKE,
                        this.getX(), this.getY() + this.getBbHeight() * 0.5, this.getZ(),
                        count / 2, radius * 1.2, radius * 1.2, radius * 1.2, 0.01);
            }
        }
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (!super.canHitEntity(target)) {
            return false;
        }
        Entity owner = this.getOwner();
        return owner == null || !target.is(owner);
    }

    @Override
    protected void onHit(HitResult result) {
        if (result.getType() == HitResult.Type.MISS) {
            return;
        }
        super.onHit(result);

        if (!this.level().isClientSide) {
            float radius = getExplosionRadius();
            Entity owner = this.getOwner();
            LivingEntity livingOwner = owner instanceof LivingEntity le ? le : null;

            this.level().explode(
                    this,
                    LivingEntity.explosionDamageSource(this.level(), this, livingOwner),
                    null,
                    this.getX(),
                    this.getY(),
                    this.getZ(),
                    radius,
                    getChargeAmount() >= 0.35f,
                    Level.ExplosionInteraction.MOB
            );

            if (this.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER,
                        this.getX(), this.getY(), this.getZ(),
                        1 + (int) (getChargeAmount() * 2), 0.2, 0.2, 0.2, 0.0);
            }

            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS,
                    1.0f + getChargeAmount(), 0.85f - (getChargeAmount() * 0.25f));

            this.discard();
        } else {
            float intensity = 0.25f + (getChargeAmount() * 1.15f);
            ScreenShakeManager.triggerShake(intensity, 18 + Math.round(getChargeAmount() * 22));
        }
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        super.onSyncedDataUpdated(key);
        if (DATA_CHARGE.equals(key)) {
            this.refreshDimensions();
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putFloat("ChargeAmount", getChargeAmount());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        if (tag.contains("ChargeAmount")) {
            setChargeAmount(tag.getFloat("ChargeAmount"));
        }
    }
}

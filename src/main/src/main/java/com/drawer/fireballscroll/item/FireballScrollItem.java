package com.drawer.fireballscroll.item;

import com.drawer.fireballscroll.entity.FireballProjectileEntity;
import com.drawer.fireballscroll.registry.ModDataComponents;
import com.drawer.fireballscroll.registry.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class FireballScrollItem extends Item {
    public static final int MAX_CHARGE_TICKS = 140; // 7 seconds = 140 ticks

    public FireballScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.BOW;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        stack.set(ModDataComponents.CHARGE_PROGRESS.get(), 0.0f);
        player.startUsingItem(hand);

        if (!level.isClientSide) {
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_AMBIENT, SoundSource.PLAYERS, 0.8f, 0.7f);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }

        int elapsedTicks = this.getUseDuration(stack, livingEntity) - remainingUseDuration;
        float progress = Mth.clamp((float) elapsedTicks / (float) MAX_CHARGE_TICKS, 0.0f, 1.0f);
        stack.set(ModDataComponents.CHARGE_PROGRESS.get(), progress);

        Vec3 lookVec = player.getLookAngle().normalize();
        double weaveX = Math.sin(elapsedTicks * 0.45) * 0.04 * (0.2 + progress);
        double weaveY = Math.cos(elapsedTicks * 0.60) * 0.04 * (0.2 + progress);
        Vec3 orbPos = player.getEyePosition()
                .add(lookVec.scale(1.15 + progress * 0.45))
                .add(weaveX, weaveY - 0.12, 0.0);

        if (level instanceof ServerLevel serverLevel) {
            int particleCount = 1 + (int) (progress * 10);
            double spread = 0.03 + progress * 0.14;
            serverLevel.sendParticles(ParticleTypes.FLAME,
                    orbPos.x, orbPos.y, orbPos.z,
                    particleCount, spread, spread, spread, 0.015);

            if (progress > 0.55f) {
                serverLevel.sendParticles(ParticleTypes.SOUL_FIRE_FLAME,
                        orbPos.x, orbPos.y, orbPos.z,
                        2, spread * 0.8, spread * 0.8, spread * 0.8, 0.01);
            }

            if (elapsedTicks % 14 == 0) {
                float pitch = 0.7f + progress * 0.9f;
                serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.35f + progress * 0.45f, pitch);
            }
        }

        if (elapsedTicks >= MAX_CHARGE_TICKS) {
            launchFireball(level, player, stack, 1.0f);
            player.stopUsingItem();
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!(livingEntity instanceof Player player)) {
            return;
        }
        int elapsedTicks = this.getUseDuration(stack, livingEntity) - timeCharged;
        float progress = Mth.clamp((float) elapsedTicks / (float) MAX_CHARGE_TICKS, 0.0f, 1.0f);
        launchFireball(level, player, stack, progress);
    }

    private void launchFireball(Level level, Player player, ItemStack stack, float chargeProgress) {
        stack.set(ModDataComponents.CHARGE_PROGRESS.get(), 0.0f);
        player.getCooldowns().addCooldown(this, 15);
        player.awardStat(Stats.ITEM_USED.get(this));

        if (!level.isClientSide) {
            Vec3 lookVec = player.getLookAngle().normalize();
            Vec3 spawnPos = player.getEyePosition().add(lookVec.scale(1.2));

            FireballProjectileEntity fireball = new FireballProjectileEntity(ModEntities.CHARGING_FIREBALL.get(), level);
            fireball.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            fireball.setOwner(player);
            fireball.setChargeAmount(chargeProgress);

            double speed = 1.35 + (chargeProgress * 1.15);
            fireball.shoot(lookVec.x, lookVec.y, lookVec.z, (float) speed, 0.15f);

            level.addFreshEntity(fireball);

            float pitch = 1.15f - (chargeProgress * 0.45f);
            float volume = 0.9f + (chargeProgress * 0.9f);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, volume * 0.5f, pitch);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, volume, pitch);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        float charge = stack.getOrDefault(ModDataComponents.CHARGE_PROGRESS.get(), 0.0f);
        tooltipComponents.add(Component.translatable("tooltip.fireballscroll.charge")
                .withStyle(ChatFormatting.GOLD));
        if (charge > 0.0f) {
            tooltipComponents.add(Component.translatable("tooltip.fireballscroll.current_charge", Math.round(charge * 100))
                    .withStyle(ChatFormatting.YELLOW));
        }
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
}

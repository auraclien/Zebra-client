package com.zebra.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Comparator;
import java.util.List;
import java.util.Random;

public final class KillAura {
    public static boolean enabled = false;
    public static double range = 3.0;
    public static boolean critsOnly = true;
    public static float rotateSpeed = 60f;

    private static final Random RND = new Random();
    private static int delay = 0;

    private KillAura() {}

    public static void tick(MinecraftClient mc) {
        if (delay > 0) delay--;
        if (!enabled || mc.player == null || mc.world == null || mc.interactionManager == null) return;
        ClientPlayerEntity p = mc.player;
        if (p.isSpectator() || !p.isAlive() || p.isUsingItem()) return;

        List<LivingEntity> list = mc.world.getEntitiesByClass(LivingEntity.class,
            p.getBoundingBox().expand(range + 1),
            e -> e instanceof PlayerEntity && e != p && e.isAlive() && !e.isSpectator()
                && p.distanceTo(e) <= range);
        if (list.isEmpty()) return;
        list.sort(Comparator.comparingDouble(p::distanceTo));
        LivingEntity target = list.get(0);

        // Плавный GCD-довод прицела (как мышь)
        Vec3d eyes = p.getEyePos();
        Vec3d aim = new Vec3d(target.getX(), target.getY() + target.getHeight() * 0.5, target.getZ());
        float[] rot = rotations(eyes, aim);
        float g = gcd(mc);
        p.setYaw(p.getYaw() + quant(step(p.getYaw(), rot[0]), g));
        p.setPitch(MathHelper.clamp(p.getPitch() + quant(step(p.getPitch(), rot[1]), g), -90f, 90f));

        // Бьём ТОЛЬКО когда прицел уже на цели (поворот отправлен прошлым тиком)
        if (delay > 0) return;
        if (p.getAttackCooldownProgress(0.5f) < 1.0f) return; // 1.9 кулдаун, без закликивания
        if (!(mc.crosshairTarget instanceof EntityHitResult ehr) || ehr.getEntity() != target) return;
        if (p.distanceTo(target) > range) return;

        if (critsOnly) {
            if (p.isOnGround()) { p.jump(); return; }
            if (!critPossible(p)) return;
        }
        mc.interactionManager.attackEntity(p, target);
        p.swingHand(Hand.MAIN_HAND);
        delay = RND.nextInt(3); // 0-2 тика паузы, не идеально ровно
    }

    private static boolean critPossible(ClientPlayerEntity p) {
        return p.fallDistance > 0f && !p.isOnGround() && !p.isClimbing()
            && !p.isTouchingWater() && !p.isInLava() && !p.hasVehicle()
            && !p.hasStatusEffect(StatusEffects.BLINDNESS);
    }

    private static float gcd(MinecraftClient mc) {
        float s = mc.options.getMouseSensitivity().getValue().floatValue();
        float f = s * 0.6f + 0.2f;
        return f * f * f * 8f * 0.15f;
    }

    private static float quant(float d, float g) { return Math.round(d / g) * g; }

    private static float step(float from, float to) {
        return MathHelper.clamp(MathHelper.wrapDegrees(to - from), -rotateSpeed, rotateSpeed);
    }

    private static float[] rotations(Vec3d from, Vec3d to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        return new float[]{
            (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f,
            (float) -Math.toDegrees(Math.atan2(dy, h))
        };
    }
}

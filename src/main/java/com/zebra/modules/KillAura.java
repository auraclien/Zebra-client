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
    public static boolean critsOnly = true;
    public static double range = 3.0;

    private static final Random RND = new Random();
    private static int delay = 0, speedTimer = 0, offsetTimer = 0;
    private static float curSpeed = 45f;
    private static Vec3d aimOffset = Vec3d.ZERO;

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
        LivingEntity t = list.get(0);

        // переменная скорость и смещение точки прицела (не идеальное слежение)
        if (--speedTimer <= 0) { curSpeed = 30 + RND.nextFloat() * 40; speedTimer = 10 + RND.nextInt(20); }
        if (--offsetTimer <= 0) {
            aimOffset = new Vec3d((RND.nextDouble() - .5) * .4, (RND.nextDouble() - .5) * .3, (RND.nextDouble() - .5) * .4);
            offsetTimer = 20 + RND.nextInt(30);
        }
        Vec3d eyes = p.getEyePos();
        Vec3d aim = new Vec3d(t.getX(), t.getY() + t.getHeight() * .5, t.getZ()).add(aimOffset);
        float[] rot = rotations(eyes, aim);
        float g = gcd(mc);
        float dy = MathHelper.wrapDegrees(rot[0] - p.getYaw());
        float dp = MathHelper.wrapDegrees(rot[1] - p.getPitch());
        if (Math.abs(dy) > 2f) p.setYaw(p.getYaw() + quant(MathHelper.clamp(dy, -curSpeed, curSpeed) + noise(), g));
        if (Math.abs(dp) > 2f) p.setPitch(MathHelper.clamp(p.getPitch() + quant(MathHelper.clamp(dp, -curSpeed, curSpeed) + noise(), g), -90f, 90f));

        if (delay > 0) return;
        if (p.getAttackCooldownProgress(0.5f) < 1.0f) return;
        if (!(mc.crosshairTarget instanceof EntityHitResult ehr) || ehr.getEntity() != t) return;
        if (p.distanceTo(t) > range) return;
        if (RND.nextFloat() < 0.08f) { delay = 2; return; } // иногда пропускаем как человек

        if (critsOnly) {
            if (p.isOnGround()) { if (p.hurtTime == 0 && RND.nextFloat() < .85f) p.jump(); return; }
            if (!critPossible(p)) return;
        }
        mc.interactionManager.attackEntity(p, t);
        p.swingHand(Hand.MAIN_HAND);
        delay = 2 + RND.nextInt(4);
    }

    private static float noise() { return (RND.nextFloat() - .5f) * 1.0f; }

    private static boolean critPossible(ClientPlayerEntity p) {
        return p.fallDistance > 0f && !p.isOnGround() && !p.isClimbing()
            && !p.isTouchingWater() && !p.isInLava() && !p.hasVehicle()
            && !p.hasStatusEffect(StatusEffects.BLINDNESS);
    }

    private static float gcd(MinecraftClient mc) {
        float s = mc.options.getMouseSensitivity().getValue().floatValue();
        float f = s * .6f + .2f;
        return f * f * f * 8f * .15f;
    }

    private static float quant(float d, float g) { return Math.round(d / g) * g; }

    private static float[] rotations(Vec3d from, Vec3d to) {
        double dx = to.x - from.x, dy = to.y - from.y, dz = to.z - from.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        return new float[]{
            (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f,
            (float) -Math.toDegrees(Math.atan2(dy, h))
        };
    }
}

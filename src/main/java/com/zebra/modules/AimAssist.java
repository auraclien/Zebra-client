package com.zebra.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class AimAssist {
    public static boolean enabled = false;
    public static float strength = 0.35f;  // доля доводки за тик (0.05..1)
    public static double range = 3.5;      // радиус помощи
    public static float fov = 35f;         // конус помощи в градусах
    public static boolean vertical = true; // доводить по вертикали
    public static boolean onlyAttacking = true; // помогать только при зажатой атаке

    private AimAssist() {}

    public static void tick(MinecraftClient mc) {
        if (!enabled || mc.player == null || mc.world == null) return;
        ClientPlayerEntity p = mc.player;
        if (p.isSpectator() || !p.isAlive()) return;
        if (onlyAttacking && !mc.options.attackKey.isPressed()) return;

        Vec3d look = p.getRotationVec(1f).normalize();
        Vec3d eyes = p.getEyePos();
        LivingEntity best = null; double bestAng = fov;
        for (LivingEntity e : mc.world.getEntitiesByClass(LivingEntity.class,
                p.getBoundingBox().expand(range + 1),
                e -> e instanceof PlayerEntity && e != p && e.isAlive() && !e.isSpectator()
                    && p.distanceTo(e) <= range)) {
            Vec3d dir = new Vec3d(e.getX(), e.getY() + e.getHeight() * .5, e.getZ()).subtract(eyes).normalize();
            double ang = Math.toDegrees(Math.acos(MathHelper.clamp(look.dotProduct(dir), -1, 1)));
            if (ang <= bestAng) { bestAng = ang; best = e; }
        }
        if (best == null) return;

        Vec3d aim = new Vec3d(best.getX(), best.getY() + best.getHeight() * .5, best.getZ());
        double dx = aim.x - eyes.x, dy = aim.y - eyes.y, dz = aim.z - eyes.z;
        double h = Math.sqrt(dx * dx + dz * dz);
        float ty = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
        float tp = (float) -Math.toDegrees(Math.atan2(dy, h));

        float g = gcd(mc);
        float sy = MathHelper.clamp(MathHelper.wrapDegrees(ty - p.getYaw()) * strength, -8f, 8f);
        float sp = MathHelper.clamp(MathHelper.wrapDegrees(tp - p.getPitch()) * strength, -6f, 6f);
        p.setYaw(p.getYaw() + quant(sy, g));
        if (vertical) p.setPitch(MathHelper.clamp(p.getPitch() + quant(sp, g), -90f, 90f));
    }

    private static float gcd(MinecraftClient mc) {
        float s = mc.options.getMouseSensitivity().getValue().floatValue();
        float f = s * .6f + .2f;
        return f * f * f * 8f * .15f;
    }
    private static float quant(float d, float g) { return Math.round(d / g) * g; }
}

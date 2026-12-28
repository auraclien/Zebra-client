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
    public static String preset = "cakeworld";
    public static double range = 3.0;
    public static boolean critsOnly = true;
    public static float maxStep = 40f;
    public static int delayMin = 2, delayMax = 5;
    public static float skipChance = 0.06f;
    public static float jumpChance = 0.75f;

    private static final Random RND = new Random();
    private static int delay=0, speedTimer=0, offsetTimer=0, idleTimer=0;
    private static float curSpeed=50f;
    private static Vec3d aimOffset=Vec3d.ZERO;
    private static float yawNoise=0f, pitchNoise=0f;

    private KillAura(){}

    public static void setPreset(String p){
        preset=p;
        switch(p){
            case "polar":   range=3.5; critsOnly=false; maxStep=90; delayMin=0; delayMax=1; skipChance=0f;   jumpChance=0f;  break;
            case "funtime": range=3.0; critsOnly=true;  maxStep=30; delayMin=3; delayMax=6; skipChance=.10f; jumpChance=.6f; break;
            case "ghost":   range=2.8; critsOnly=true;  maxStep=25; delayMin=3; delayMax=6; skipChance=.12f; jumpChance=.6f; break;
            default:        range=3.0; critsOnly=true;  maxStep=40; delayMin=2; delayMax=5; skipChance=.06f; jumpChance=.75f;
        }
    }

    public static void tick(MinecraftClient mc){
        if(delay>0)delay--;
        if(idleTimer>0){idleTimer--;return;}
        if(!enabled||mc.player==null||mc.world==null||mc.interactionManager==null)return;
        ClientPlayerEntity p=mc.player;
        if(p.isSpectator()||!p.isAlive()||p.isUsingItem())return;

        List<LivingEntity> list=mc.world.getEntitiesByClass(LivingEntity.class,
            p.getBoundingBox().expand(range+1),
            e->e instanceof PlayerEntity && e!=p && e.isAlive() && !e.isSpectator() && p.distanceTo(e)<=range);
        if(list.isEmpty())return;
        list.sort(Comparator.comparingDouble(p::distanceTo));
        LivingEntity t=list.get(0);

        if(--speedTimer<=0){curSpeed=maxStep*(0.7f+RND.nextFloat()*0.6f);speedTimer=8+RND.nextInt(18);}
        if(--offsetTimer<=0){
            aimOffset=new Vec3d((RND.nextDouble()-.5)*.35,(RND.nextDouble()-.5)*.25,(RND.nextDouble()-.5)*.35);
            offsetTimer=15+RND.nextInt(25);
        }
        yawNoise+=(RND.nextFloat()-.5f)*.6f; yawNoise=MathHelper.clamp(yawNoise,-2.5f,2.5f);
        pitchNoise+=(RND.nextFloat()-.5f)*.4f; pitchNoise=MathHelper.clamp(pitchNoise,-1.8f,1.8f);

        Vec3d eyes=p.getEyePos();
        Vec3d aim=new Vec3d(t.getX(),t.getY()+t.getHeight()*.5,t.getZ()).add(aimOffset);
        float[] rot=rotations(eyes,aim);
        float g=gcd(mc);
        float dy=MathHelper.wrapDegrees(rot[0]-p.getYaw());
        float dp=MathHelper.wrapDegrees(rot[1]-p.getPitch());
        if(Math.abs(dy)>1.5f)p.setYaw(p.getYaw()+quant(MathHelper.clamp(dy+yawNoise,-curSpeed,curSpeed),g));
        if(Math.abs(dp)>1.5f)p.setPitch(MathHelper.clamp(p.getPitch()+quant(MathHelper.clamp(dp+pitchNoise,-curSpeed,curSpeed),g),-90f,90f));

        if(delay>0)return;
        if(p.getAttackCooldownProgress(0.5f)<1.0f)return;
        if(!(mc.crosshairTarget instanceof EntityHitResult ehr)||ehr.getEntity()!=t)return;
        if(p.distanceTo(t)>range)return;
        if(RND.nextFloat()<skipChance){idleTimer=2+RND.nextInt(3);return;}

        if(critsOnly){
            if(p.isOnGround()){ if(p.hurtTime==0&&RND.nextFloat()<jumpChance)p.jump(); return; }
            if(!critPossible(p))return;
        }
        mc.interactionManager.attackEntity(p,t);
        p.swingHand(Hand.MAIN_HAND);
        delay=delayMin+RND.nextInt(Math.max(1,delayMax-delayMin+1));
    }

    private static boolean critPossible(ClientPlayerEntity p){
        return p.fallDistance>0f&&!p.isOnGround()&&!p.isClimbing()
            &&!p.isTouchingWater()&&!p.isInLava()&&!p.hasVehicle()
            &&!p.hasStatusEffect(StatusEffects.BLINDNESS);
    }
    private static float gcd(MinecraftClient mc){
        float s=mc.options.getMouseSensitivity().getValue().floatValue();
        float f=s*.6f+.2f; return f*f*f*8f*.15f;
    }
    private static float quant(float d,float g){return Math.round(d/g)*g;}
    private static float[] rotations(Vec3d from,Vec3d to){
        double dx=to.x-from.x,dy=to.y-from.y,dz=to.z-from.z;
        double h=Math.sqrt(dx*dx+dz*dz);
        return new float[]{(float)Math.toDegrees(Math.atan2(dz,dx))-90f,(float)-Math.toDegrees(Math.atan2(dy,h))};
    }
}

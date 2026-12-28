package com.zebra;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public final class Modules {
    public static boolean sprint = false;
    public static boolean fullBright = false;
    public static float brightness = 3.0f;
    public static boolean airstake = false;
    public static boolean jumpcircle = false;
    public static float jcSpeed = 2.0f;
    public static float jcSize = 1.5f;
    public static int jcRings = 3;

    private static boolean prevBright = false;
    private static boolean prevOnGround = true;
    private static final List<Circle> circles = new ArrayList<>();

    private static final class Circle {
        double x,y,z; float age; float delay;
        Circle(double x,double y,double z,float delay){this.x=x;this.y=y;this.z=z;this.age=0;this.delay=delay;}
    }

    private Modules(){}

    public static void tick(MinecraftClient mc){
        if(mc.player!=null && sprint && mc.player.isAlive() && !mc.player.isSneaking()
            && mc.player.input.hasForwardMovement()) mc.player.setSprinting(true);

        if(fullBright!=prevBright){ prevBright=fullBright; }
        if(fullBright) mc.options.getGamma().setValue((double)brightness);
        else if(prevBrightOn()) mc.options.getGamma().setValue(0.5);

        if(mc.player!=null){
            if(airstake){ mc.player.setNoGravity(true); mc.player.setVelocity(0,0,0); }
            else mc.player.setNoGravity(false);

            boolean og = mc.player.isOnGround();
            if(prevOnGround && !og && mc.player.getVelocity().y>0 && jumpcircle){
                for(int i=0;i<jcRings;i++)
                    circles.add(new Circle(mc.player.getX(), mc.player.getY()+0.05, mc.player.getZ(), i*0.12f));
            }
            prevOnGround = og;
        }

        for(int i=circles.size()-1;i>=0;i--){
            Circle c=circles.get(i);
            if(c.delay>0){ c.delay-=0.05f; continue; }
            c.age+=jcSpeed*0.05f;
            if(c.age>=1f) circles.remove(i);
        }
    }
    private static boolean prevBrightOn(){ return !fullBright && prevBrightState; }
    private static boolean prevBrightState=false;

    public static void renderJumpCircles(WorldRenderContext ctx){
        if(!jumpcircle||circles.isEmpty())return;
        MatrixStack ms=ctx.matrixStack();
        VertexConsumerProvider cons=ctx.consumers();
        Camera cam=ctx.camera();
        ms.push();
        ms.translate(-cam.getPos().x,-cam.getPos().y,-cam.getPos().z);
        Matrix4f mat=ms.peek().getPositionMatrix();
        VertexConsumer buf=cons.getBuffer(RenderLayer.getLines());
        for(Circle c:circles){
            if(c.age<0)continue;
            float r=jcSize*c.age; float a=1f-c.age; int ai=(int)(a*255);
            int seg=24;
            for(int i=0;i<seg;i++){
                double t1=i/(double)seg*Math.PI*2, t2=(i+1)/(double)seg*Math.PI*2;
                float x1=(float)(c.x+Math.cos(t1)*r), z1=(float)(c.z+Math.sin(t1)*r);
                float x2=(float)(c.x+Math.cos(t2)*r), z2=(float)(c.z+Math.sin(t2)*r);
                buf.vertex(mat,x1,(float)c.y,z1).color(90,200,255,ai).next();
                buf.vertex(mat,x2,(float)c.y,z2).color(90,200,255,ai).next();
            }
        }
        ms.pop();
    }
}

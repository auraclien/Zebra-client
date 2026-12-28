package com.zebra;

import com.zebra.modules.AimAssist;
import com.zebra.modules.KillAura;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public class ClickGuiScreen extends Screen {
    public enum Category { COMBAT("Combat"), MOVEMENT("Movement"), PLAYER("Player"), VISUALS("Visuals"), MISC("Misc");
        public final String label; Category(String l){label=l;} }

    public static final class Module {
        public final String name; public final Category cat; public final boolean hasCfg;
        private final BooleanSupplier get; private final Consumer<Boolean> set;
        Module(String n, Category c, boolean cfg, BooleanSupplier g, Consumer<Boolean> s){name=n;cat=c;hasCfg=cfg;get=g;set=s;}
        boolean on(){return get.getAsBoolean();}
        void toggle(){set.accept(!on());}
    }

    private static final List<Module> MODULES = List.of(
        new Module("KillAura", Category.COMBAT, false, ()->KillAura.enabled, v->KillAura.enabled=v),
        new Module("AimAssist", Category.COMBAT, true, ()->AimAssist.enabled, v->AimAssist.enabled=v),
        new Module("Sprint", Category.MOVEMENT, false, ()->Modules.sprint, v->Modules.sprint=v),
        new Module("AirStake", Category.PLAYER, false, ()->Modules.airstake, v->Modules.airstake=v),
        new Module("FullBright", Category.VISUALS, true, ()->Modules.fullBright, v->Modules.fullBright=v)
    );

    private Category sel = Category.COMBAT;
    private boolean showCfg = false;
    private boolean prevLeft = false, prevRight = false;

    public ClickGuiScreen(){ super(Text.literal("Zebra Client")); }

    private int wx(){return (this.width-460)/2;}
    private int wy(){return (this.height-300)/2;}

    @Override
    public void tick(){
        super.tick();
        long h = this.client.getWindow().getHandle();
        double s = this.client.getWindow().getScaleFactor();
        double mx = this.client.mouse.getX()/s, my = this.client.mouse.getY()/s;
        boolean left = GLFW.glfwGetMouseButton(h, GLFW.GLFW_MOUSE_BUTTON_1) == GLFW.GLFW_PRESS;
        boolean right = GLFW.glfwGetMouseButton(h, GLFW.GLFW_MOUSE_BUTTON_2) == GLFW.GLFW_PRESS;
        if (left && !prevLeft) handleLeftClick(mx, my);
        if (right && !prevRight) handleRightClick(mx, my);
        prevLeft = left; prevRight = right;
    }

    @Override
    public void renderBackground(DrawContext ctx,int mx,int my,float d){}

    @Override
    public void render(DrawContext ctx,int mx,int my,float d){
        ctx.fill(0,0,this.width,this.height,0x80000000);
        int x=wx(),y=wy(),w=460,h=300,b=0xFF333344;
        ctx.fill(x,y,x+w,y+h,0xF2141419);
        ctx.fill(x,y,x+w,y+1,b);ctx.fill(x,y+h-1,x+w,y+h,b);
        ctx.fill(x,y,x+1,y+h,b);ctx.fill(x+w-1,y,x+w,y+h,b);
        ctx.drawText(textRenderer,Text.literal("ZEBRA"),x+14,y+12,0xFFFFFFFF,true);
        ctx.fill(x+120,y+30,x+121,y+h-1,0xFF26262F);

        Category[] cats=Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+38+i*26;
            if(cats[i]==sel)ctx.fill(x+8,cy,x+112,cy+22,0xFF262637);
            int cnt=0;for(Module m:MODULES)if(m.cat==cats[i])cnt++;
            ctx.drawText(textRenderer,Text.literal(cats[i].label),x+16,cy+7,cats[i]==sel?0xFF8FB8FF:0xFFAAAAAA,true);
            ctx.drawText(textRenderer,Text.literal(String.valueOf(cnt)),x+100,cy+7,0xFF666666,true);
        }

        int mi=0;
        for(Module m:MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            ctx.drawText(textRenderer,Text.literal(m.name),x+132,ry+7,0xFFDDDDDD,true);
            int tx=x+w-26,ty=ry+5;
            ctx.fill(tx,ty,tx+12,ty+12,m.on()?0xFF5B8CFF:0xFF3A3A4A);
            if(m.hasCfg){ctx.fill(tx-18,ty,tx-6,ty+12,0xFFB08A3A);}
            mi++;
        }
        if(mi==0)ctx.drawText(textRenderer,Text.literal("пока пусто"),x+132,y+44,0xFF777777,true);

        if(showCfg)renderCfg(ctx);
        super.render(ctx,mx,my,d);
    }

    private int px(){return 10;} private int pw(){return 190;} private int ph(){return 176;}
    private int py(){return (this.height-ph())/2;}

    private void renderCfg(DrawContext ctx){
        int x=px(),y=py(),w=pw(),h=ph(),b=0xFF333344;
        ctx.fill(x,y,x+w,y+h,0xF2141419);
        ctx.fill(x,y,x+w,y+1,b);ctx.fill(x,y+h-1,x+w,y+h,b);
        ctx.fill(x,y,x+1,y+h,b);ctx.fill(x+w-1,y,x+w,y+h,b);
        ctx.drawText(textRenderer,Text.literal("AimAssist"),x+10,y+8,0xFF8FB8FF,true);
        ctx.fill(x+w-18,y+6,x+w-6,y+18,0xFF552222);
        ctx.drawText(textRenderer,Text.literal("x"),x+w-15,y+8,0xFFFF8888,true);

        slider(ctx,"Сила",AimAssist.strength,0.05f,1f,y+30);
        slider(ctx,"Радиус",(float)AimAssist.range,1f,6f,y+62);
        slider(ctx,"Угол",AimAssist.fov,5f,90f,y+94);

        toggle(ctx,"Вертикаль",AimAssist.vertical,y+126);
        toggle(ctx,"Только атака",AimAssist.onlyAttacking,y+148);
    }

    private void slider(DrawContext ctx,String label,float val,float min,float max,int sy){
        int x=px(),w=pw();
        ctx.drawText(textRenderer,Text.literal(label+" "+(Math.round(val*100)/100f)),x+10,sy,0xFFBBBBBB,true);
        int tx=x+10,tw=w-20,ty=sy+12;
        ctx.fill(tx,ty,tx+tw,ty+6,0xFF2A2A33);
        float t=(val-min)/(max-min);
        ctx.fill(tx,ty,tx+(int)(tw*t),ty+6,0xFF5B8CFF);
        ctx.fill(tx+(int)(tw*t)-1,ty-2,tx+(int)(tw*t)+2,ty+8,0xFFFFFFFF);
    }

    private void toggle(DrawContext ctx,String label,boolean on,int ty){
        int x=px();
        ctx.drawText(textRenderer,Text.literal(label),x+10,ty+2,0xFFBBBBBB,true);
        ctx.fill(x+pw()-26,ty,x+pw()-14,ty+12,on?0xFF5B8CFF:0xFF3A3A4A);
    }

    private void handleLeftClick(double mx,double my){
        if(showCfg){
            int x=px(),y=py(),w=pw();
            if(mx>=x+w-18&&mx<=x+w-6&&my>=y+6&&my<=y+18){showCfg=false;return;}
            if(trySlider(mx,my,0.05f,1f,y+30,v->AimAssist.strength=v)){return;}
            if(trySlider(mx,my,1f,6f,y+62,v->AimAssist.range=v)){return;}
            if(trySlider(mx,my,5f,90f,y+94,v->AimAssist.fov=v)){return;}
            if(mx>=x+w-26&&mx<=x+w-14){
                if(my>=y+126&&my<=y+138){AimAssist.vertical=!AimAssist.vertical;return;}
                if(my>=y+148&&my<=y+160){AimAssist.onlyAttacking=!AimAssist.onlyAttacking;return;}
            }
            if(mx>=x&&mx<=x+w&&my>=y&&my<=y+ph())return;
        }

        int x=wx(),y=wy();
        Category[] cats=Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+38+i*26;
            if(mx>=x+8&&mx<=x+112&&my>=cy&&my<=cy+22){sel=cats[i];return;}
        }
        int mi=0;
        for(Module m:MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            int tx=x+460-26,ty=ry+5;
            if(mx>=tx&&mx<=tx+12&&my>=ty&&my<=ty+12){m.toggle();return;}
            if(m.hasCfg&&mx>=tx-18&&mx<=tx-6&&my>=ty&&my<=ty+12){showCfg=true;return;}
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22){
                if(m.hasCfg){showCfg=true;if(!m.on())m.toggle();}
                else m.toggle();
                return;
            }
            mi++;
        }
    }

    private void handleRightClick(double mx,double my){
        int x=wx(),y=wy();
        int mi=0;
        for(Module m:MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22){
                if(m.hasCfg){showCfg=true;if(!m.on())m.toggle();}
                return;
            }
            mi++;
        }
    }

    private boolean trySlider(double mx,double my,float min,float max,int sy,Consumer<Float> set){
        int x=px(),w=pw();int tx=x+10,tw=w-20,ty=sy+10;
        if(mx<tx||mx>tx+tw||my<ty||my>ty+12)return false;
        float t=(float)((mx-tx)/tw);
        t=t<0?0:(t>1?1:t);
        set.accept(min+t*(max-min));
        return true;
    }

    @Override public boolean shouldPause(){return false;}
}

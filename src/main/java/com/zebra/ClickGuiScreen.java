package com.zebra;

import com.zebra.modules.AimAssist;
import com.zebra.modules.KillAura;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ClickGuiScreen extends Screen {
    private ModuleManager.Category sel = ModuleManager.Category.COMBAT;
    private ModuleManager.Module cfgModule = null;
    private ModuleManager.Module hover = null;
    private boolean prevLeft=false, prevRight=false, prevMiddle=false;

    public ClickGuiScreen(){ super(Text.literal("Zebra Client")); }

    private int wx(){return (this.width-460)/2;}
    private int wy(){return (this.height-320)/2;}
    private int px(){return 10;} private int pw(){return 200;} private int ph(){return 230;}
    private int py(){return (this.height-ph())/2;}

    public static String desc(String n){
        switch(n){
            case "KillAura": return "Авто-атака ближайшего игрока в радиусе. Пресеты под разные античиты.";
            case "AimAssist": return "Мягко доводит прицел к цели, пока ты крутишь мышью. Как обычная игра.";
            case "Sprint": return "Постоянный спринт при движении вперёд.";
            case "AirStake": return "Фиксирует в воздухе. Серверный АЧ может откатывать/кикать.";
            case "FullBright": return "Максимальная яркость даже в темноте. Ползунок - сила света.";
            case "ItemScroller": return "Быстро забирает предметы из открытого сундука в инвентарь.";
            default: return "";
        }
    }

    @Override
    public void tick(){
        super.tick();
        long h=this.client.getWindow().getHandle();
        double s=this.client.getWindow().getScaleFactor();
        double mx=this.client.mouse.getX()/s, my=this.client.mouse.getY()/s;
        boolean L=GLFW.glfwGetMouseButton(h,GLFW.GLFW_MOUSE_BUTTON_1)==GLFW.GLFW_PRESS;
        boolean R=GLFW.glfwGetMouseButton(h,GLFW.GLFW_MOUSE_BUTTON_2)==GLFW.GLFW_PRESS;
        boolean M=GLFW.glfwGetMouseButton(h,GLFW.GLFW_MOUSE_BUTTON_3)==GLFW.GLFW_PRESS;
        if(L&&!prevLeft)leftClick(mx,my);
        if(R&&!prevRight)rightClick(mx,my);
        if(M&&!prevMiddle)middleClick(mx,my);
        prevLeft=L;prevRight=R;prevMiddle=M;
    }

    @Override public void renderBackground(DrawContext c,int a,int b,float d){}

    @Override
    public void render(DrawContext ctx,int mx,int my,float d){
        ctx.fill(0,0,this.width,this.height,0x80000000);
        int x=wx(),y=wy(),w=460,h=320,b=0xFF333344;
        ctx.fill(x,y,x+w,y+h,0xF2141419);
        ctx.fill(x,y,x+w,y+1,b);ctx.fill(x,y+h-1,x+w,y+h,b);
        ctx.fill(x,y,x+1,y+h,b);ctx.fill(x+w-1,y,x+w,y+h,b);
        ctx.drawText(textRenderer,Text.literal("ZEBRA"),x+14,y+12,0xFFFFFFFF,true);
        ctx.fill(x+120,y+30,x+121,y+h-30,0xFF26262F);

        hover=null;
        ModuleManager.Category[] cats=ModuleManager.Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+38+i*26;
            if(cats[i]==sel)ctx.fill(x+8,cy,x+112,cy+22,0xFF262637);
            int cnt=0;for(ModuleManager.Module m:ModuleManager.MODULES)if(m.cat==cats[i])cnt++;
            ctx.drawText(textRenderer,Text.literal(cats[i].name()),x+16,cy+7,cats[i]==sel?0xFF8FB8FF:0xFFAAAAAA,true);
            ctx.drawText(textRenderer,Text.literal(String.valueOf(cnt)),x+100,cy+7,0xFF666666,true);
        }

        int mi=0;
        for(ModuleManager.Module m:ModuleManager.MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22)hover=m;
            String label=m.name; int col=0xFFDDDDDD;
            if(ModuleManager.waitingBind==m){label="выберите клавишу...";col=0xFFFFCC44;}
            else if(m.bind>=0){String kn=GLFW.glfwGetKeyName(m.bind,0);label=m.name+" ["+(kn==null?"?":kn)+"]";}
            ctx.drawText(textRenderer,Text.literal(label),x+132,ry+7,col,true);
            int tx=x+w-26,ty=ry+5;
            ctx.fill(tx,ty,tx+12,ty+12,m.on()?0xFF5B8CFF:0xFF3A3A4A);
            if(m.cfg!=null)ctx.fill(tx-18,ty,tx-6,ty+12,0xFFB08A3A);
            ctx.fill(tx-36,ty,tx-24,ty+12,0xFF7A4AB0);
            mi++;
        }
        if(mi==0)ctx.drawText(textRenderer,Text.literal("пока пусто"),x+132,y+44,0xFF777777,true);

        ctx.fill(x+124,y+h-26,x+w-8,y+h-8,0xFF1A1A22);
        String dt = hover!=null?desc(hover.name):"Наведи на модуль. ЛКМ вкл, ПКМ настройки, фиолет/СКМ бинд.";
        ctx.drawText(textRenderer,Text.literal(dt),x+130,y+h-20,0xFF9AA0B0,true);

        if(cfgModule!=null)renderCfg(ctx);
        super.render(ctx,mx,my,d);
    }

    private void renderCfg(DrawContext ctx){
        int x=px(),y=py(),w=pw(),h=ph(),b=0xFF333344;
        ctx.fill(x,y,x+w,y+h,0xF2141419);
        ctx.fill(x,y,x+w,y+1,b);ctx.fill(x,y+h-1,x+w,y+h,b);
        ctx.fill(x,y,x+1,y+h,b);ctx.fill(x+w-1,y,x+w,y+h,b);
        ctx.drawText(textRenderer,Text.literal(cfgModule.name),x+10,y+8,0xFF8FB8FF,true);
        ctx.fill(x+w-18,y+6,x+w-6,y+18,0xFF552222);
        ctx.drawText(textRenderer,Text.literal("x"),x+w-15,y+8,0xFFFF8888,true);

        String c=cfgModule.cfg;
        if(c.equals("aim")){
            slider(ctx,"Сила",AimAssist.strength,0.1f,1f,y+30);
            slider(ctx,"Радиус",(float)AimAssist.range,1f,6f,y+62);
            slider(ctx,"Угол",AimAssist.fov,5f,90f,y+94);
            toggle(ctx,"Вертикаль",AimAssist.vertical,y+126);
            toggle(ctx,"Только атака",AimAssist.onlyAttacking,y+148);
        }else if(c.equals("aura")){
            ctx.drawText(textRenderer,Text.literal("Пресет: "+KillAura.preset),x+10,y+30,0xFFBBBBBB,true);
            presetBtn(ctx,"cakeworld",y+48);
            presetBtn(ctx,"polar",y+72);
            presetBtn(ctx,"funtime",y+96);
            presetBtn(ctx,"ghost",y+120);
        }else if(c.equals("bright")){
            slider(ctx,"Яркость",Modules.brightness,0f,1f,y+30);
        }

        String bn = cfgModule.bind>=0 ? GLFW.glfwGetKeyName(cfgModule.bind,0) : "нет";
        ctx.fill(x+10,y+178,x+w-10,y+196,0xFF2A2A3A);
        ctx.drawText(textRenderer,Text.literal("Бинд: "+(bn==null?"?":bn)),x+16,y+183,0xFFCCBBFF,true);
        ctx.drawText(textRenderer,Text.literal(desc(cfgModule.name)),x+10,y+206,0xFF8A90A0,true);
    }
    private void presetBtn(DrawContext ctx,String name,int by){
        int x=px(),w=pw();
        boolean on=KillAura.preset.equals(name);
        ctx.fill(x+10,by,x+w-10,by+18,on?0xFF2E4A6B:0xFF22222B);
        ctx.drawText(textRenderer,Text.literal(name),x+16,by+5,on?0xFFBBD9FF:0xFF999999,true);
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

    private void leftClick(double mx,double my){
        if(cfgModule!=null){
            int x=px(),y=py(),w=pw();
            if(mx>=x+w-18&&mx<=x+w-6&&my>=y+6&&my<=y+18){cfgModule=null;return;}
            if(mx>=x+10&&mx<=x+w-10&&my>=y+178&&my<=y+196){ModuleManager.waitingBind=cfgModule;return;}
            String c=cfgModule.cfg;
            if(c.equals("aim")){
                if(trySlider(mx,my,0.1f,1f,y+30,v->AimAssist.strength=v))return;
                if(trySlider(mx,my,1f,6f,y+62,v->AimAssist.range=v))return;
                if(trySlider(mx,my,5f,90f,y+94,v->AimAssist.fov=v))return;
                if(mx>=x+w-26&&mx<=x+w-14){
                    if(my>=y+126&&my<=y+138){AimAssist.vertical=!AimAssist.vertical;return;}
                    if(my>=y+148&&my<=y+160){AimAssist.onlyAttacking=!AimAssist.onlyAttacking;return;}
                }
            }else if(c.equals("aura")){
                if(hitPreset(mx,my,y+48)){KillAura.setPreset("cakeworld");return;}
                if(hitPreset(mx,my,y+72)){KillAura.setPreset("polar");return;}
                if(hitPreset(mx,my,y+96)){KillAura.setPreset("funtime");return;}
                if(hitPreset(mx,my,y+120)){KillAura.setPreset("ghost");return;}
            }else if(c.equals("bright")){
                if(trySlider(mx,my,0f,1f,y+30,v->Modules.brightness=v))return;
            }
            if(mx>=x&&mx<=x+w&&my>=y&&my<=y+ph())return;
        }

        int x=wx(),y=wy();
        ModuleManager.Category[] cats=ModuleManager.Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+38+i*26;
            if(mx>=x+8&&mx<=x+112&&my>=cy&&my<=cy+22){sel=cats[i];return;}
        }
        int mi=0;
        for(ModuleManager.Module m:ModuleManager.MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            int tx=x+460-26,ty=ry+5;
            if(mx>=tx&&mx<=tx+12&&my>=ty&&my<=ty+12){m.toggle();return;}
            if(mx>=tx-18&&mx<=tx-6&&my>=ty&&my<=ty+12&&m.cfg!=null){cfgModule=m;return;}
            if(mx>=tx-36&&mx<=tx-24&&my>=ty&&my<=ty+12){ModuleManager.waitingBind=m;return;}
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22){m.toggle();return;}
            mi++;
        }
    }

    private void rightClick(double mx,double my){
        int x=wx(),y=wy();int mi=0;
        for(ModuleManager.Module m:ModuleManager.MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22){
                if(m.cfg!=null){cfgModule=m;if(!m.on())m.toggle();}
                return;
            }
            mi++;
        }
    }

    private void middleClick(double mx,double my){
        int x=wx(),y=wy();int mi=0;
        for(ModuleManager.Module m:ModuleManager.MODULES){
            if(m.cat!=sel)continue;
            int ry=y+38+mi*26;
            if(mx>=x+124&&mx<=x+434&&my>=ry&&my<=ry+22){ModuleManager.waitingBind=m;return;}
            mi++;
        }
    }

    private boolean hitPreset(double mx,double my,int by){
        int x=px(),w=pw();
        return mx>=x+10&&mx<=x+w-10&&my>=by&&my<=by+18;
    }
    private boolean trySlider(double mx,double my,float min,float max,int sy,java.util.function.Consumer<Float> set){
        int x=px(),w=pw();int tx=x+10,tw=w-20,ty=sy+10;
        if(mx<tx||mx>tx+tw||my<ty||my>ty+12)return false;
        float t=(float)((mx-tx)/tw);t=t<0?0:(t>1?1:t);
        set.accept(min+t*(max-min));return true;
    }

    @Override public boolean shouldPause(){return false;}
}

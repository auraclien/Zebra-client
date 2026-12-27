package com.zebra;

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
        public final String name; public final Category cat;
        private final BooleanSupplier get; private final Consumer<Boolean> set;
        Module(String n, Category c, BooleanSupplier g, Consumer<Boolean> s){name=n;cat=c;get=g;set=s;}
        boolean on(){return get.getAsBoolean();}
        void toggle(){set.accept(!on());}
    }

    private static final List<Module> MODULES = List.of(
        new Module("KillAura", Category.COMBAT, ()->KillAura.enabled, v->KillAura.enabled=v),
        new Module("Sprint", Category.MOVEMENT, ()->Modules.sprint, v->Modules.sprint=v),
        new Module("FullBright", Category.VISUALS, ()->Modules.fullBright, v->Modules.fullBright=v)
    );

    private Category sel = Category.COMBAT;
    private boolean wasDown = false;

    public ClickGuiScreen(){ super(Text.literal("Zebra Client")); }

    private int wx(){return (this.width-440)/2;}
    private int wy(){return (this.height-280)/2;}

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta){
        ctx.fill(0,0,this.width,this.height,0x90000000);
        int x=wx(), y=wy(), w=440, h=280, b=0xFF2A2A3A;
        ctx.fill(x,y,x+w,y+h,0xF0101014);
        ctx.fill(x,y,x+w,y+1,b); ctx.fill(x,y+h-1,x+w,y+h,b);
        ctx.fill(x,y,x+1,y+h,b); ctx.fill(x+w-1,y,x+w,y+h,b);
        ctx.drawText(this.textRenderer, Text.literal("ZEBRA"), x+12, y+12, 0xFFFFFF, true);

        Category[] cats = Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+34+i*24;
            if(cats[i]==sel) ctx.fill(x+8,cy,x+108,cy+20,0xFF232336);
            ctx.drawText(this.textRenderer, Text.literal(cats[i].label), x+16, cy+6,
                cats[i]==sel?0x8FB8FF:0xAAAAAA, true);
        }

        int mi=0; boolean any=false;
        for(Module m:MODULES){
            if(m.cat!=sel) continue;
            any=true;
            int my2=y+34+mi*22;
            ctx.drawText(this.textRenderer, Text.literal(m.name), x+124, my2+6, 0xDDDDDD, true);
            int tx=x+w-30, ty=my2+4;
            ctx.fill(tx,ty,tx+12,ty+12, m.on()?0xFF4A9EFF:0xFF3A3A4A);
            mi++;
        }
        if(!any) ctx.drawText(this.textRenderer, Text.literal("пока пусто"), x+124, y+40, 0x777777, true);
        super.render(ctx,mx,my,delta);

        boolean down = GLFW.glfwGetMouseButton(this.client.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        if (down && !wasDown) handleClick(mx, my);
        wasDown = down;
    }

    private void handleClick(double mx, double my){
        int x=wx(), y=wy();
        Category[] cats=Category.values();
        for(int i=0;i<cats.length;i++){
            int cy=y+34+i*24;
            if(mx>=x+8&&mx<=x+108&&my>=cy&&my<=cy+20){ sel=cats[i]; return; }
        }
        int mi=0;
        for(Module m:MODULES){
            if(m.cat!=sel) continue;
            int my2=y+34+mi*22;
            if(mx>=x+120&&mx<=x+430&&my>=my2&&my<=my2+20){ m.toggle(); return; }
            mi++;
        }
    }

    @Override public boolean shouldPause(){return false;}
}

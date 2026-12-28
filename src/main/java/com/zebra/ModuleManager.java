package com.zebra;

import com.zebra.modules.AimAssist;
import com.zebra.modules.KillAura;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class ModuleManager {
    public enum Category { COMBAT, MOVEMENT, PLAYER, VISUALS, MISC }

    public static final class Module {
        public final String name; public final Category cat; public final String cfg;
        public int bind = -1;
        private final BooleanSupplier get; private final Consumer<Boolean> set;
        public Module(String n, Category c, String cfg, BooleanSupplier g, Consumer<Boolean> s){
            name=n; cat=c; this.cfg=cfg; get=g; set=s;
        }
        public boolean on(){return get.getAsBoolean();}
        public void toggle(){set.accept(!on());}
    }

    public static final List<Module> MODULES = new ArrayList<>(List.of(
        new Module("KillAura", Category.COMBAT, "aura", ()->KillAura.enabled, v->KillAura.enabled=v),
        new Module("AimAssist", Category.COMBAT, "aim", ()->AimAssist.enabled, v->AimAssist.enabled=v),
        new Module("Sprint", Category.MOVEMENT, null, ()->Modules.sprint, v->Modules.sprint=v),
        new Module("AirStake", Category.PLAYER, null, ()->Modules.airstake, v->Modules.airstake=v),
        new Module("JumpCircle", Category.VISUALS, "jump", ()->Modules.jumpcircle, v->Modules.jumpcircle=v),
        new Module("FullBright", Category.VISUALS, "bright", ()->Modules.fullBright, v->Modules.fullBright=v)
    ));

    public static Module waitingBind = null;

    public static Module byName(String n){
        for(Module m:MODULES) if(m.name.equalsIgnoreCase(n)) return m;
        return null;
    }

    private ModuleManager(){}
}

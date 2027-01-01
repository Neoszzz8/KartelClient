package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private final Config config;
    private final Screen parent;
    private Module dragging;
    private int dragOffsetX, dragOffsetY;
    public HudEditorScreen(Config config, Screen parent) { super(Component.literal("Edytor HUD")); this.config=config; this.parent=parent; }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        Draw.rounded(g, width/2-190, 12, 380, 42, 0xD91B2333);
        g.centeredText(font,"EDYTOR HUD • PRZECIĄGAJ ELEMENTY",width/2,24,config.accent());
        g.centeredText(font,"Zapis pozycji następuje automatycznie",width/2,39,Draw.GREY);
        Minecraft mc=Minecraft.getInstance();
        for (Module m: Module.values()) {
            if (!m.onHud() || !config.isEnabled(m)) continue;
            var vals=Hud.preview(m,mc); if(vals.isEmpty()) continue;
            String value=vals.get(0); if(!config.showLabel(m) && value.contains(":")) value=value.substring(value.indexOf(':')+1).trim();
            int x=config.hudX(m), y=config.hudY(m); int w=mc.font.width(value)+22;
            Draw.rounded(g,x,y,w,19,0xD92A3448); g.fill(x+2,y+3,x+4,y+16,config.accent());
            g.text(font,value,x+9,y+6,Draw.WHITE,true);
            g.fill(x+w-5,y+2,x+w-3,y+17,0x70FFFFFF);
        }
        super.extractRenderState(g);
    }
    @Override public boolean mouseClicked(double mx,double my,int button) {
        if(button==0) {
            for(Module m:Module.values()) { if(!m.onHud() || !config.isEnabled(m)) continue;
                int x=config.hudX(m), y=config.hudY(m);
                if(mx>=x && mx<=x+220 && my>=y && my<=y+22) { dragging=m; dragOffsetX=(int)mx-x; dragOffsetY=(int)my-y; return true; }
            }
        }
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean mouseDragged(double mx,double my,int button,double dx,double dy) {
        if(dragging!=null && button==0) { config.setHudPosition(dragging,(int)mx-dragOffsetX,(int)my-dragOffsetY); return true; }
        return super.mouseDragged(mx,my,button,dx,dy);
    }
    @Override public boolean mouseReleased(double mx,double my,int button) {
        if(button==0 && dragging!=null) { dragging=null; return true; }
        return super.mouseReleased(mx,my,button);
    }
    @Override public void onClose() { minecraft.gui.setScreen(parent); }
}

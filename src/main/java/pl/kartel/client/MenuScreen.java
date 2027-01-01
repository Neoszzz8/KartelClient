package pl.kartel.client;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.network.chat.Component;
import java.util.Arrays;import java.util.List;import java.util.Locale;import java.util.stream.Collectors;
public final class MenuScreen extends Screen {
 private static final int SIDE=116, RH=42; private final Config config; private Module.Category category=Module.Category.ALL; private String search=""; private boolean searchFocused; private double scroll; private boolean scrollDrag;
 public MenuScreen(Config c){super(Component.literal("KartelClient"));config=c;}
 private int ww(){return Math.min(700,width-20);} private int wh(){return Math.min(380,height-20);} private int x(){return (width-ww())/2;} private int y(){return (height-wh())/2;} private int cx(){return x()+SIDE+14;} private int cw(){return ww()-SIDE-28;} private int vy(){return y()+66;} private int vh(){return wh()-112;} private int ry(int i){return vy()+i*RH-(int)scroll;} private int ty(int i){return y()+57+i*27;}
 private static boolean in(double mx,double my,int x,int y,int w,int h){return mx>=x&&mx<=x+w&&my>=y&&my<=y+h;}
 private List<Module> list(){String q=search.toLowerCase(Locale.ROOT).trim();return Arrays.stream(Module.values()).filter(a->category==Module.Category.ALL||(category==Module.Category.ENABLED&&config.isEnabled(a))||a.category==category).filter(a->q.isEmpty()||a.title.toLowerCase(Locale.ROOT).contains(q)||a.name().toLowerCase(Locale.ROOT).contains(q)).collect(Collectors.toList());}
 private int max(){return Math.max(0,list().size()*RH-vh());} private void clamp(){scroll=Math.max(0,Math.min(max(),scroll));}
 @Override protected void init(){clamp();}
 @Override public boolean mouseScrolled(double mx,double my,double hx,double vyAmount){if(in(mx,my,cx(),vy(),cw(),vh())){scroll-=vyAmount*RH*2;clamp();return true;}return super.mouseScrolled(mx,my,hx,vyAmount);}
 @Override public boolean mouseClicked(MouseButtonEvent e,boolean dbl){double mx=e.x(),my=e.y();List<Module> a=list();
  if(e.button()==3){for(int i=0;i<a.size();i++)if(ry(i)>=vy()&&ry(i)+RH<=vy()+vh()&&in(mx,my,cx(),ry(i),cw(),RH)){minecraft.gui.setScreen(new ModuleSettingsScreen(config,a.get(i),this));return true;}return super.mouseClicked(e,dbl);}
  if(!e.button()==1)return super.mouseClicked(e,dbl);
  if(in(mx,my,x()+ww()-32,y()+10,22,22)){onClose();return true;}
  for(int i=0;i<Module.Category.values().length;i++)if(in(mx,my,x()+8,ty(i),SIDE-16,23)){category=Module.Category.values()[i];scroll=0;searchFocused=false;return true;}
  if(in(mx,my,cx()+cw()-220,y()+12,210,22)){searchFocused=true;return true;} searchFocused=false;
  if(list().size()*RH>vh() && in(mx,my,cx()+cw()-7,vy(),8,vh())){scrollDrag=true;scroll=Math.max(0,Math.min(max(),(my-vy())/(double)vh()*max()));return true;}
  int fy=y()+wh()-32;
  if(in(mx,my,cx(),fy,92,22)){minecraft.gui.setScreen(new HudEditorScreen(config,this));return true;}
  if(in(mx,my,cx()+98,fy,100,22)){minecraft.gui.setScreen(new ClientSettingsScreen(config,this));return true;}
  if(in(mx,my,cx()+cw()-150,fy,68,22)){config.reset();scroll=0;return true;}
  if(in(mx,my,cx()+cw()-76,fy,76,22)){onClose();return true;}
  for(int i=0;i<a.size();i++){int yy=ry(i);if(yy>=vy()&&yy+RH<=vy()+vh()&&in(mx,my,cx(),yy,cw(),RH)){if(mx>=cx()+cw()-34)minecraft.gui.setScreen(new ModuleSettingsScreen(config,a.get(i),this));else config.toggle(a.get(i));return true;}}
  return super.mouseClicked(e,dbl);
 }
 @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){if(scrollDrag&&e.isLeftMouse()){scroll+=dy*max()/(double)Math.max(1,vh()-Math.max(22,vh()*vh()/Math.max(1,list().size()*RH)));clamp();return true;}return super.mouseDragged(e,dx,dy);}
 @Override public boolean mouseReleased(MouseButtonEvent e){if(scrollDrag){scrollDrag=false;return true;}return super.mouseReleased(e);}
 @Override public boolean charTyped(CharacterEvent e){int cp=e.codepoint();if(searchFocused&&!Character.isISOControl(cp)&&search.length()<32){search+=new String(Character.toChars(cp));scroll=0;return true;}return super.charTyped(e);}
 @Override public boolean keyPressed(KeyEvent e){int key=e.key();if(searchFocused){if(key==256||key==257){searchFocused=false;return true;}if(key==259&&!search.isEmpty()){search=search.substring(0,search.length()-1);scroll=0;return true;}}return super.keyPressed(e);}
 @Override public void extractRenderState(GuiGraphicsExtractor g,int mouseX,int mouseY,float delta){int x=x(),y=y(),w=ww(),h=wh(),ac=config.accent();g.fill(0,0,width,height,0x88000000);Draw.rounded(g,x-2,y-2,w+4,h+4,0x33333333);Draw.rounded(g,x,y,w,h,0xF51C1C1F);Draw.rounded(g,x+1,y+1,SIDE-1,h-2,0xF6151518);g.fill(x+SIDE,y+10,x+SIDE+1,y+h-10,0x22FFFFFF);
  Draw.rounded(g,x+16,y+15,27,27,0xFF35353A);g.centeredText(font,"K",x+29,y+25,Draw.WHITE);g.text(font,"KARTEL",x+49,y+16,Draw.WHITE,true);g.text(font,"CLIENT",x+49,y+28,0xFFAAAAAF,false);g.text(font,"MODUŁY",x+14,y+47,0xFF77777F,false);
  for(int i=0;i<Module.Category.values().length;i++){Module.Category t=Module.Category.values()[i];int yy=ty(i);boolean sel=category==t;long n=Arrays.stream(Module.values()).filter(a->t==Module.Category.ALL||(t==Module.Category.ENABLED&&config.isEnabled(a))||a.category==t).count();if(sel)Draw.rounded(g,x+8,yy,SIDE-16,23,0xFF34343A);g.text(font,t.title,x+17,yy+7,sel?Draw.WHITE:0xFFB2B2B8,sel);String s=""+n;g.text(font,s,x+SIDE-font.width(s)-16,yy+7,sel?ac:0xFF77777F,false);}
  g.text(font,category.title.toUpperCase(Locale.ROOT),cx(),y+16,Draw.WHITE,true);g.text(font,"Funkcje KartelClient",cx(),y+29,0xFF92929A,false);Draw.rounded(g,cx()+cw()-220,y+12,210,22,searchFocused?0xFF3B3B42:0xFF29292E);g.text(font,"⌕",cx()+cw()-210,y+18,0xFFB7B7BF,false);String q=search.isEmpty()&&!searchFocused?"Szukaj modułów...":search+(searchFocused?"|":"");g.text(font,q,cx()+cw()-193,y+18,search.isEmpty()?0xFF85858D:Draw.WHITE,false);Draw.rounded(g,x+w-29,y+10,19,19,0xFF34343A);g.text(font,"×",x+w-24,y+14,Draw.WHITE,false);
  int en=(int)Arrays.stream(Module.values()).filter(config::isEnabled).count();g.text(font,en+" / "+Module.values().length+" WŁĄCZONE",cx(),y+48,0xFF85858D,false);
  List<Module> a=list();for(int i=0;i<a.size();i++){int yy=ry(i);if(yy<vy()||yy+RH>vy()+vh())continue;Module z=a.get(i);boolean on=config.isEnabled(z);Draw.rounded(g,cx(),yy,cw()-10,RH-2,0xFF252529);Draw.rounded(g,cx()+9,yy+8,25,25,on?0xFF414149:0xFF303036);g.centeredText(font,z.title.substring(0,1),cx()+21,yy+17,on?ac:0xFFB1B1B8);g.text(font,z.title,cx()+43,yy+8,Draw.WHITE,false);g.text(font,on?"WŁĄCZONY":"WYŁĄCZONY",cx()+43,yy+22,on?ac:0xFF85858D,false);Draw.toggle(g,cx()+cw()-60,yy+11,on,ac);g.text(font,"›",cx()+cw()-18,yy+15,0xFF9999A1,false);}
  if(a.size()*RH>vh()){int tx=cx()+cw()-4,th=vh(),hh=Math.max(22,th*th/(a.size()*RH)),hy=vy()+(int)((th-hh)*(scroll/(double)Math.max(1,max())));g.fill(tx,vy(),tx+2,vy()+th,0x445B5B63);Draw.rounded(g,tx-1,hy,4,hh,ac);}
  int fy=y+h-32;Draw.button(g,cx(),fy,92,22,"Edytuj HUD",false,ac,font);Draw.button(g,cx()+98,fy,100,22,"Ustawienia",false,ac,font);Draw.button(g,cx()+cw()-150,fy,68,22,"Reset",false,ac,font);Draw.button(g,cx()+cw()-76,fy,76,22,"Zamknij",false,ac,font);super.extractRenderState(g,mouseX,mouseY,delta);
 }
 @Override public boolean isPauseScreen(){return false;}
}
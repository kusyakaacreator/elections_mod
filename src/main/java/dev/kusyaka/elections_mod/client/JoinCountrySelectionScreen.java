package dev.kusyaka.elections_mod.client;
import dev.kusyaka.elections_mod.data.PoliticalData;import dev.kusyaka.elections_mod.network.ModNetwork;import dev.kusyaka.elections_mod.world.WorldCalendar;
import net.minecraft.client.gui.GuiGraphics;import net.minecraft.client.gui.components.Button;import net.minecraft.client.gui.screens.Screen;import net.minecraft.network.chat.Component;
import java.text.Collator;import java.util.Comparator;import java.util.List;import java.util.Locale;
public final class JoinCountrySelectionScreen extends Screen{
 private List<WorldCalendar.JoinableCountry> countries=List.of();private int left,top,right,bottom,cols,colWidth,rows,scroll,maxScroll;
 public JoinCountrySelectionScreen(){super(Component.translatable("screen.elections_mod.join_country_title"));}
 @Override protected void init(){Locale locale=Locale.forLanguageTag(minecraft.getLanguageManager().getSelected().replace('_','-'));Collator coll=Collator.getInstance(locale);coll.setStrength(Collator.PRIMARY);
 countries=ClientEvents.joinableCountries.stream().filter(e->{try{PoliticalData.Nation.valueOf(e.nation());return true;}catch(IllegalArgumentException x){return false;}})
 .sorted(Comparator.comparing(e->Component.translatable("nation.elections_mod."+e.nation().toLowerCase(Locale.ROOT)).getString(),coll)).toList();
 left=18;right=width-18;top=66;bottom=height-48;int gw=Math.max(120,right-left);cols=Math.max(1,Math.min(3,gw/205));int gap=8;colWidth=Math.max(100,(gw-gap*(cols-1))/cols);
 int rh=27,rg=6;rows=Math.max(1,(bottom-top+rg)/(rh+rg));maxScroll=Math.max(0,(countries.size()+cols-1)/cols-rows);scroll=Math.max(0,Math.min(scroll,maxScroll));
 for(int i=scroll*cols;i<Math.min(countries.size(),(scroll+rows)*cols);i++){var country=countries.get(i);var n=PoliticalData.Nation.valueOf(country.nation());int local=i-scroll*cols;
 addRenderableWidget(Button.builder(Component.translatable("nation.elections_mod."+n.name().toLowerCase(Locale.ROOT)),b->minecraft.setScreen(new CharacterCreatorScreen(true,n,true,country.governmentSystem())))
 .bounds(left+(local%cols)*(colWidth+gap),top+(local/cols)*(rh+rg),colWidth,rh).build());}
 addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.refresh_countries"),b->ModNetwork.requestJoinableCountries()).bounds(width/2-150,height-34,142,24).build());
 addRenderableWidget(Button.builder(Component.translatable("button.elections_mod.back"),b->minecraft.setScreen(new StartMenuScreen())).bounds(width/2+8,height-34,142,24).build());}
 @Override public void render(GuiGraphics g,int mx,int my,float pt){g.fill(0,0,width,height,0xE90E1722);g.fill(0,0,width,45,0xF0142230);g.fill(12,54,width-12,height-42,0xAA182633);
 g.drawCenteredString(font,Component.translatable("screen.elections_mod.join_country_title"),width/2,11,0xFFE8F4F7);g.drawCenteredString(font,Component.translatable("screen.elections_mod.join_country_hint"),width/2,28,0xFF9FB5C0);super.render(g,mx,my,pt);
 if(countries.isEmpty())g.drawCenteredString(font,Component.translatable("screen.elections_mod.no_joinable_countries"),width/2,height/2-4,0xFFFFD477);
 else {g.drawString(font,Component.translatable("nation_region.elections_mod.count",countries.size()),left+2,49,0xFF9FB5C0,false);if(maxScroll>0)g.drawString(font,Component.translatable("nation_region.elections_mod.scroll",scroll+1,maxScroll+1),right-100,height-22,0xFF9FB5C0,false);}}
 @Override public boolean mouseScrolled(double x,double y,double d){if(countries.isEmpty()||maxScroll<=0||y<top||y>bottom)return super.mouseScrolled(x,y,d);int n=Math.max(0,Math.min(maxScroll,scroll-(int)Math.signum(d)));if(n!=scroll){scroll=n;rebuildWidgets();}return true;}
 @Override public boolean isPauseScreen(){return true;}@Override public void onClose(){minecraft.setScreen(new StartMenuScreen());}}

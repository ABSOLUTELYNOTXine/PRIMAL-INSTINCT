package com.primalinstinct.client;
import com.primalinstinct.PrimalInstinct;
import com.primalinstinct.config.InstinctConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
@Mod.EventBusSubscriber(modid=PrimalInstinct.MOD_ID,bus=Mod.EventBusSubscriber.Bus.FORGE,value=Dist.CLIENT)
public final class ThoughtHud{
    private static final int APPEAR_TICKS=12,HOLD_TICKS=88,DISPERSE_TICKS=24;
    private static final ResourceLocation REACTION_TEXTURE=new ResourceLocation(PrimalInstinct.MOD_ID,"textures/gui/reactions/nope_reaction_strip.png");
    private static final int FRAME_SIZE=96,FRAME_COUNT=5,FRAME_TICKS=8,FADE_TICKS=20;
    private static String text="";private static int startedAt;private static boolean critical,rareReaction;
    private ThoughtHud(){}
    public static void show(String thought,boolean isCritical,int tick){text=thought==null?"":thought.trim();startedAt=tick;critical=isCritical;rareReaction=false;}
    public static void showRare(String thought,int tick){show(thought,false,tick);rareReaction=true;}
    public static void clear(){text="";rareReaction=false;}
    @SubscribeEvent public static void onRender(RenderGuiOverlayEvent.Post event){
        if(event.getOverlay()!=VanillaGuiOverlay.HOTBAR.type()||text.isBlank()||!InstinctConfig.THOUGHTS_ENABLED.get())return;
        Minecraft mc=Minecraft.getInstance();if(mc.options.hideGui)return;
        int elapsed=ClientInstinctController.getTickCounter()-startedAt;
        if(elapsed>=APPEAR_TICKS+HOLD_TICKS+DISPERSE_TICKS){text="";rareReaction=false;return;}
        GuiGraphics g=event.getGuiGraphics();int sw=event.getWindow().getGuiScaledWidth(),sh=event.getWindow().getGuiScaledHeight();
        if(rareReaction)renderRare(g,sw,sh,elapsed);
        int y=(int)(sh*.70D),width=mc.font.width(text);double x=(sw-width)/2.0D;
        for(int i=0;i<text.length();i++){
            char c=text.charAt(i);int cw=mc.font.width(String.valueOf(c));double local=elapsed-i*.28D;
            double appear=Mth.clamp(local/APPEAR_TICKS,0,1),eased=easeOutBack(appear);
            double alpha=Math.min(1,appear*1.8D),offset=(1-eased)*8;
            if(elapsed>APPEAR_TICKS+HOLD_TICKS){
                double disperse=Mth.clamp((elapsed-APPEAR_TICKS-HOLD_TICKS)/(double)DISPERSE_TICKS,0,1);
                alpha*=1-disperse;offset-=disperse*(10+i*.35D);x+=Math.sin(elapsed*.13D+i*.7D)*disperse*2;
            }
            if(critical&&InstinctConfig.THOUGHT_VIBRATION.get()&&elapsed>APPEAR_TICKS&&elapsed<APPEAR_TICKS+HOLD_TICKS){
                x+=Math.sin(elapsed*1.9D+i*.6D)*1.15D;offset+=Math.sin(elapsed*2.1D+i)*.75D;
            }
            int color=(Mth.clamp((int)(alpha*235),0,235)<<24)|(critical?0xFFF0DF:0xE8E8E2);
            if(alpha>0&&local>=0)g.drawString(mc.font,String.valueOf(c),(int)Math.round(x),y+(int)Math.round(offset),color,true);
            x+=cw;
        }
    }
    private static void renderRare(GuiGraphics g,int sw,int sh,int elapsed){
        int playTicks=FRAME_COUNT*FRAME_TICKS;if(elapsed>=playTicks+FADE_TICKS)return;
        if(elapsed<2)g.fill(0,0,sw,sh,((elapsed==0?42:18)<<24)|0xFFFFFF);
        int frame=Math.min(FRAME_COUNT-1,elapsed/FRAME_TICKS);
        double alpha=elapsed>=playTicks?1-Mth.clamp((elapsed-playTicks)/(double)FADE_TICKS,0,1):1;
        double scale=elapsed<4?1.18-.18*(elapsed/4.0D):1;
        int size=(int)Math.round(128*scale),x=(sw-size)/2,y=(int)(sh*.34D)-(size-128)/2;
        g.setColor(1,1,1,(float)alpha);
        g.blit(REACTION_TEXTURE,x,y,size,size,frame*FRAME_SIZE,0,FRAME_SIZE,FRAME_SIZE,FRAME_SIZE*FRAME_COUNT,FRAME_SIZE);
        g.setColor(1,1,1,1);
    }
    private static double easeOutBack(double v){double c1=1.70158,c3=c1+1,shift=v-1;return 1+c3*shift*shift*shift+c1*shift*shift;}
}

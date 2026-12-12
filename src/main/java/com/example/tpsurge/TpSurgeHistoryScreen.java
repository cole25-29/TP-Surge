package com.example.tpsurge;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class TpSurgeHistoryScreen extends Screen {
    private Button capacity, level;
    private int ticks, scroll;
    private String status="";
    private TpSurgeNetwork.Sync last;
    public TpSurgeHistoryScreen(){ super(Component.literal("TP Surge 2.0")); }
    @Override protected void init(){
        int w=Math.min(300,width-12), x=(width-w)/2;
        capacity=addRenderableWidget(Button.builder(Component.literal("Upgrade daily rolls"),b->TpSurgeNetwork.upgrade(false)).bounds(x,58,w,20).build());
        level=addRenderableWidget(Button.builder(Component.literal("Level up rewards"),b->TpSurgeNetwork.upgrade(true)).bounds(x,82,w,20).build());
        capacity.active=false; level.active=false;
        TpSurgeNetwork.requestHistory();
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void tick(){ if(++ticks%10==0) TpSurgeNetwork.requestHistory(); }
    @Override public boolean keyPressed(int key,int scan,int mods){
        if(TpSurgeClient.HISTORY_KEY.matches(key,scan)){onClose();return true;}
        return super.keyPressed(key,scan,mods);
    }
    @Override public boolean mouseScrolled(double x,double y,double delta){scroll=Math.max(0,Math.min(19,scroll+(delta<0?1:-1)));return true;}
    private String fmt(long n){return n<0?"Unavailable":String.format("%,d",n);}
    @Override public void render(GuiGraphics g,int mx,int my,float partial){
        renderBackground(g);
        var s=TpSurgeClientHistory.sync;
        g.drawCenteredString(font,"TP SURGE 2.0",width/2,8,0xD4B5FF);
        if(s!=null){
            if(s!=last){if(!s.message().isEmpty())status=s.message();last=s;}
            g.drawCenteredString(font,"Daily rolls: "+s.used()+" / "+s.capacity()+" | Level: "+s.level(),width/2,22,0xFFFFFF);
            g.drawCenteredString(font,"TP: "+(s.balance()<0?"Unavailable":String.format("%,.0f",s.balance())),width/2,34,0xFFFFFF);
            g.drawCenteredString(font,"Resets at Minecraft morning",width/2,46,0xAAAAAA);
            capacity.setMessage(Component.literal("+1 daily roll: "+fmt(s.capacityCost())+" TP"));
            level.setMessage(Component.literal("Level up: "+fmt(s.levelCost())+" TP"));
            capacity.active=s.capacityCost()>0 && s.balance()>=s.capacityCost() && s.capacity()<Integer.MAX_VALUE;
            level.active=s.levelCost()>0 && s.balance()>=s.levelCost() && s.level()<Integer.MAX_VALUE;
            g.drawCenteredString(font,status,width/2,106,0xFFFFAA);
            g.drawCenteredString(font,"Reward history (scroll)",width/2,119,0xAAAAAA);
            int y=132, x=Math.max(6,(width-300)/2);
            for(int i=Math.min(scroll,Math.max(0,s.entries().size()-1));i<s.entries().size() && y<height-18;i++){
                var e=s.entries().get(i);
                int color=switch(e.rarity){case "COMMON"->0xAAAAAA;case "UNCOMMON"->0x55CC66;case "RARE"->0x5599FF;case "EPIC"->0xBB66EE;case "LEGENDARY"->0xFFCC33;case "MYTHIC"->0xFF5555;default->0xFF7777;};
                g.drawString(font,e.attackType,x,y, e.attackType.equals("STRIKE")?0xFF5555:e.attackType.equals("KI")?0x55AAFF:0xCCCCCC);
                g.drawString(font,e.success?e.rarity:"FAILED",x+55,y,color);
                String amount=String.format("%,d TP",e.tp);g.drawString(font,amount,width-x-font.width(amount),y,0xFFFFFF);y+=11;
            }
        }else g.drawCenteredString(font,"Loading server data...",width/2,30,0xAAAAAA);
        super.render(g,mx,my,partial);
        g.drawCenteredString(font,"Period / ESC to close",width/2,height-11,0xAAAAAA);
    }
}

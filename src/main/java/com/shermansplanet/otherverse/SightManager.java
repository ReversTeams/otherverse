package com.shermansplanet.otherverse;


import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import com.shermansplanet.otherverse.net.PacketContext;

import java.util.function.Supplier;

@EventBusSubscriber(modid = Otherverse.MODID, bus = EventBusSubscriber.Bus.GAME)
public class SightManager {

    private static boolean isSightOn;

    @SubscribeEvent
    public static void startup(ServerAboutToStartEvent event){
        isSightOn = false;
    }

    public static boolean shouldRenderSight() {
        return isSightOn;
    }

    public static void onToggleServer(SightToggleMessage sightToggleMessage, Supplier<PacketContext> contextSupplier) {
        isSightOn = sightToggleMessage.isOn();
    }

    public static void toggleSight() {
        isSightOn = !isSightOn;
        System.out.println("SIGHT TOGGLED " + (isSightOn ? "ON" : "OFF"));
        ReskinManager.onSightUpdate();
        if(isSightOn) SightOverlay.instance.recalculateColor();
        OtherversePacketHandler.INSTANCE.sendToServer(new SightToggleMessage(isSightOn));
    }
}

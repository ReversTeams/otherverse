package com.shermansplanet.otherverse.devtest;

import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Otherverse;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.slf4j.Logger;

/**
 * Dev-only (excluded from the jar). With -Dotherverse.smoketest=true (the `clientSmoke` run), the client quits
 * as soon as the title screen appears, i.e. after mods load, client mixins apply and the first resource reload
 * (model baking, atlases) finishes.
 */
@EventBusSubscriber(modid = Otherverse.MODID, value = Dist.CLIENT)
public class ClientSmokeTest {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean done = false;

    @SubscribeEvent
    public static void onScreen(ScreenEvent.Init.Post event) {
        if (done || !Boolean.getBoolean("otherverse.smoketest")) return;
        if (!(event.getScreen() instanceof TitleScreen)) return;
        done = true;
        LOGGER.info("[ClientSmokeTest] Title screen reached; client loaded OK. Quitting.");
        Minecraft.getInstance().stop();
    }
}

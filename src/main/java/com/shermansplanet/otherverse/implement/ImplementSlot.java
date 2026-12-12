//package com.shermansplanet.otherverse.implement;

//
//import net.minecraft.resources.ResourceLocation;
//import net.neoforged.neoforge.client.event.TextureStitchEvent;
//import net.neoforged.bus.api.SubscribeEvent;
//import net.neoforged.fml.InterModComms;
//import net.neoforged.fml.common.Mod;
//import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
//import top.theillusivec4.curios.api.CuriosApi;
//import top.theillusivec4.curios.api.SlotTypeMessage;
//
//@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
//public class ImplementSlot {
//    @SubscribeEvent
//    public static void enqueue(final InterModEnqueueEvent evt) {
//        InterModComms.sendTo(CuriosApi.MODID, SlotTypeMessage.REGISTER_TYPE,
//                () -> new SlotTypeMessage.Builder("implement")
//                        .icon(ResourceLocation.fromNamespaceAndPath("otherverse", "slot/implement"))
//                        .priority(1000).size(1).build());
//
//    }
//
//    @SubscribeEvent()
//    public static void stitch(final TextureStitchEvent.Pre evt) {
//        evt.addSprite(ResourceLocation.fromNamespaceAndPath("otherverse", "slot/implement"));
//    }
//}

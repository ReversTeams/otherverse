package com.shermansplanet.otherverse.implement;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.minecraft.world.entity.LivingEntity;
import com.shermansplanet.otherverse.OtherverseAttachments;
import com.shermansplanet.otherverse.ItemData;
import net.minecraft.tags.ItemTags;
import net.minecraft.core.registries.BuiltInRegistries;


import net.neoforged.fml.common.EventBusSubscriber;
import com.google.common.base.Suppliers;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import com.mojang.logging.LogUtils;
import com.shermansplanet.otherverse.Keybindings;
import com.shermansplanet.otherverse.Otherverse;
import com.shermansplanet.otherverse.OtherverseConfig;
import com.shermansplanet.otherverse.OtherversePacketHandler;
import com.shermansplanet.otherverse.capabilities.IPracticeCapability;
import com.shermansplanet.otherverse.demesnes.DemesnesManager;
import com.shermansplanet.otherverse.diagrams.ChalkCircle;
import com.shermansplanet.otherverse.diagrams.DiagramManager;
import com.shermansplanet.otherverse.diagrams.IFocus;
import com.shermansplanet.otherverse.diagrams.SelfManager;
import com.shermansplanet.otherverse.familiar.FamiliarManager;
import com.shermansplanet.otherverse.registries.OtherverseItems;
import com.shermansplanet.otherverse.ruins.RuinsManager;
import com.shermansplanet.otherverse.spirits.*;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.SpawnUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.player.*;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

@EventBusSubscriber(modid = Otherverse.MODID, bus = EventBusSubscriber.Bus.GAME)
public class ImplementManager {
    public static final int BUCKET_CAPACITY = 333;
    public static final int REFILL_AMOUNT = 33;
    public static final float BUCKET_BONUS = 4f / 3f;

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final HashMap<Item, Integer> durabilities = new HashMap<>();
    public static final String IMPLEMENT_MARKER = "otherverseImplement";

    public static final int IMPLEMENT_UI_COLOR = 0xaa2200;

    private static AttributeModifier implementModifier = new AttributeModifier(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "implement_bonus"), 1f / 3f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static HashSet<String> allowedImplements = new HashSet<>();

    static {
        durabilities.put(Items.COBBLESTONE, 64);
        durabilities.put(Items.COBBLED_DEEPSLATE, 64);
        durabilities.put(Items.STONE, 64);
        durabilities.put(Items.DEEPSLATE, 64);
        durabilities.put(Items.SAND, 64);
        durabilities.put(Items.DIRT, 64);
        durabilities.put(Items.RED_SAND, 64);
        durabilities.put(Items.ANDESITE, 64);
        durabilities.put(Items.GRANITE, 64);
        durabilities.put(Items.DIORITE, 64);
        durabilities.put(Items.TUFF, 64);
        durabilities.put(Items.GRAVEL, 64);
        durabilities.put(Items.NETHERRACK, 64);
        durabilities.put(Items.SCAFFOLDING, 64);
        durabilities.put(Items.ICE, 64);
        durabilities.put(Items.REDSTONE, 64);
        durabilities.put(Items.NETHER_BRICKS, 64);
        durabilities.put(Items.END_STONE, 64);
        durabilities.put(Items.BLACKSTONE, 64);
        durabilities.put(Items.BASALT, 64);
        durabilities.put(Items.TORCH, 64);
        durabilities.put(Items.LADDER, 64);
        durabilities.put(Items.VINE, 64);
        durabilities.put(Items.RAIL, 64);
        durabilities.put(Items.BIG_DRIPLEAF, 64);
        durabilities.put(Items.LILY_PAD, 64);

        durabilities.put(Items.SOUL_SAND, 48);
        durabilities.put(Items.LANTERN, 48);
        durabilities.put(Items.INFESTED_STONE, 48);

        durabilities.put(Items.LAVA_BUCKET, 32);
        durabilities.put(Items.AXOLOTL_BUCKET, 32);
        durabilities.put(Items.COD_BUCKET, 32);
        durabilities.put(Items.POWDER_SNOW_BUCKET, 32);
        durabilities.put(Items.PUFFERFISH_BUCKET, 32);
        durabilities.put(Items.TADPOLE_BUCKET, 32);
        durabilities.put(Items.TROPICAL_FISH_BUCKET, 32);

        durabilities.put(Items.OBSIDIAN, 32);
        durabilities.put(Items.COBWEB, 32);
        durabilities.put(Items.GLOWSTONE, 32);

        durabilities.put(Items.TNT, 16);

        durabilities.put(Items.CHAIN, 8);

        durabilities.put(Items.WITHER_SKELETON_SKULL, 3);

        allowedImplements.add("cataclysm:coral_spear");
        allowedImplements.add("cataclysm:coral_bardiche");
        allowedImplements.add("cataclysm:athame");
        allowedImplements.add("cataclysm:black_steel_sword");
        allowedImplements.add("cataclysm:black_steel_shovel");
        allowedImplements.add("cataclysm:black_steel_pickaxe");
        allowedImplements.add("cataclysm:black_steel_axe");
        allowedImplements.add("cataclysm:black_steel_hoe");
        allowedImplements.add("cataclysm:black_steel_targe");
        allowedImplements.add("cataclysm:azure_sea_shield");
        allowedImplements.add("cataclysm:bulwark_of_the_flame");
        allowedImplements.add("cataclysm:gauntlet_of_guard");
        allowedImplements.add("cataclysm:gauntlet_of_bulwark");
        allowedImplements.add("cataclysm:gauntlet_of_maelstrom");
        allowedImplements.add("cataclysm:the_incinerator");
        allowedImplements.add("cataclysm:cursed_bow");
        allowedImplements.add("cataclysm:wrath_of_the_desert");
        allowedImplements.add("cataclysm:soul_render");
        allowedImplements.add("cataclysm:the_annihilator");
        allowedImplements.add("cataclysm:the_immolator");
        allowedImplements.add("cataclysm:meat_shredder");
        allowedImplements.add("cataclysm:laser_gatling");
        allowedImplements.add("cataclysm:wither_assault_shoulder_weapon");
        allowedImplements.add("cataclysm:void_assault_shoulder_weapon");
        allowedImplements.add("cataclysm:void_forge");
        allowedImplements.add("cataclysm:tidal_claws");
        allowedImplements.add("cataclysm:infernal_forge");
        allowedImplements.add("cataclysm:ancient_spear");
        allowedImplements.add("cataclysm:astrape");
        allowedImplements.add("cataclysm:ceraunus");
        allowedImplements.add("cataclysm:brontes");
        allowedImplements.add("macabre:sacrificial_dirk");
    }

    public static final AttributeModifier singleRangeAttributeModifier =
            new AttributeModifier(ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "implement_range"), 3,
                    AttributeModifier.Operation.ADD_VALUE);

    private static final Supplier<Multimap<Holder<Attribute>, AttributeModifier>> rangeModifier = Suppliers.memoize(() ->
            ImmutableMultimap.of(Attributes.BLOCK_INTERACTION_RANGE, singleRangeAttributeModifier));

    @SubscribeEvent
    public static void milkCow(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget().getType() != EntityType.COW) return;
        var stack = event.getItemStack();
        if (!isImplement(stack)) return;
        event.getTarget().hurt(event.getLevel().damageSources().magic(), 1);
        var hallowSpiritType = HallowHelper.getSpiritType(stack);
        var itemTag = ItemData.getOrCreateTag(stack);
        var spiritsFromCow = 3;
        if (hallowSpiritType == null) {
            var hallowTag = new CompoundTag();
            hallowTag.putInt("capacity", BUCKET_CAPACITY);
            hallowTag.putInt("spirit_count", spiritsFromCow);
            hallowTag.putString("spirit_type", Spirits.FOOD.label());
            itemTag.put("hallow", hallowTag);
        } else if (hallowSpiritType == Spirits.FOOD) {
            var hallowTag = itemTag.getCompound("hallow");
            var spiritCount = hallowTag.getInt("spirit_count");
            hallowTag.putInt("spirit_count", Math.min(spiritCount + spiritsFromCow, BUCKET_CAPACITY));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
    }

    // FillBucketEvent no longer exists in NeoForge 1.21: intercept the right-click instead.
    @SubscribeEvent
    public static void fillBucket(PlayerInteractEvent.RightClickItem event) {
        var stack = event.getItemStack();
        if (!stack.is(Items.BUCKET) || !isImplement(stack)) return;
        SpiritType targetSpiritType = null;
        var newSpirits = 0;

        var p_40703_ = event.getLevel();
        var p_40704_ = event.getEntity();
        var eye = p_40704_.getEyePosition();
        var reach = eye.add(p_40704_.getViewVector(1.0F).scale(p_40704_.blockInteractionRange()));
        HitResult target = p_40703_.clip(new ClipContext(eye, reach, ClipContext.Block.OUTLINE, ClipContext.Fluid.SOURCE_ONLY, p_40704_));
        if (target.getType() == HitResult.Type.MISS) {
            return;
        } else if (target.getType() != HitResult.Type.BLOCK) {
            return;
        } else {
            var blockhitresult = (BlockHitResult) target;
            BlockPos blockpos = blockhitresult.getBlockPos();
            Direction direction = blockhitresult.getDirection();
            BlockPos blockpos1 = blockpos.relative(direction);
            if (p_40703_.mayInteract(p_40704_, blockpos) && p_40704_.mayUseItemAt(blockpos1, direction, stack)) {
                BlockState blockstate1 = p_40703_.getBlockState(blockpos);
                if (blockstate1.getBlock() instanceof BucketPickup) {
                    BucketPickup bucketpickup = (BucketPickup) blockstate1.getBlock();
                    ItemStack itemstack1 = bucketpickup.pickupBlock(p_40704_, p_40703_, blockpos, blockstate1);
                    bucketpickup.getPickupSound(blockstate1).ifPresent((p_150709_) -> {
                        p_40704_.playSound(p_150709_, 1.0F, 1.0F);
                    });
                    if (itemstack1.is(Items.WATER_BUCKET)) {
                        targetSpiritType = Spirits.WATER;
                        newSpirits = 27;
                    } else if (itemstack1.is(Items.LAVA_BUCKET)) {
                        targetSpiritType = Spirits.FIRE;
                        newSpirits = 200;
                    } else if (itemstack1.is(Items.POWDER_SNOW_BUCKET)) {
                        targetSpiritType = Spirits.COLD;
                        newSpirits = 27;
                    }
                }
            }
        }

        var hallowSpiritType = HallowHelper.getSpiritType(stack);
        var itemTag = ItemData.getTag(stack);
        if (hallowSpiritType == null && targetSpiritType != null) {
            hallowSpiritType = targetSpiritType;
            HallowHelper.addFakeEnchantment(itemTag);
            var hallowTag = new CompoundTag();
            hallowTag.putInt("capacity", BUCKET_CAPACITY);
            hallowTag.putInt("spirit_count", 0);
            hallowTag.putString("spirit_type", hallowSpiritType.label());
            itemTag.put("hallow", hallowTag);
        }
        if (hallowSpiritType == targetSpiritType) {
            var hallowTag = itemTag.getCompound("hallow");
            var spiritCount = hallowTag.getInt("spirit_count");
            hallowTag.putInt("spirit_count", Math.min(spiritCount + newSpirits, BUCKET_CAPACITY));
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(p_40703_.isClientSide()));
    }

    @SubscribeEvent
    public static void bonemealableImplement(PlayerInteractEvent.RightClickBlock event) {
        var item = event.getEntity().getItemInHand(event.getHand());
        if (!(item.getItem() instanceof BlockItem bi) || !isImplement(item) || !ItemData.getTag(item).contains("implement_max_uses"))
            return;
        var blockstate = event.getLevel().getBlockState(event.getPos());
        if (blockstate.getBlock() != bi.getBlock()) return;
        if (!(blockstate.getBlock() instanceof BonemealableBlock bb)) return;
        event.setCanceled(true);
        if (!(event.getLevel() instanceof ServerLevel sl)) return;
        bb.performBonemeal(sl, sl.random, event.getPos(), blockstate);
        sl.levelEvent(1505, event.getPos(), 0);
        var tag = ItemData.getTag(item);
        var remainingUses = tag.getInt("implement_remaining_uses") - 1;
        if (remainingUses > 0) {
            tag.putInt("implement_remaining_uses", remainingUses);
        } else {
            item.shrink(1);
        }
    }

    @SubscribeEvent
    public static void breakSpeed(PlayerEvent.BreakSpeed event) {
        var implementData = getImplementData(event.getEntity());
        if (implementData.isEmpty()) return;
        var itemName = implementData.getString("item");
        if (event.getState().getBlock().asItem() == BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemName))) {
            event.setNewSpeed(event.getNewSpeed() * 3);
        }
    }

    @SubscribeEvent
    public static void implementRangeIncrease(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof LivingEntity)) return;
        if (!(((LivingEntity) event.getEntity()) instanceof Player player)) return;
        boolean holding = isImplement(player.getMainHandItem());
        CompoundTag persistentData = player.getPersistentData();
        boolean wasHolding = persistentData.contains(IMPLEMENT_MARKER);

        if (holding != wasHolding) {
            if (holding) {
                player.getAttributes().addTransientAttributeModifiers(rangeModifier.get());
                persistentData.putBoolean(IMPLEMENT_MARKER, true);
            } else {
                player.getAttributes().removeAttributeModifiers(rangeModifier.get());
                persistentData.remove(IMPLEMENT_MARKER);
            }
        }
    }

    @SubscribeEvent
    public static void attributeChange(ItemAttributeModifierEvent event) {
        if (!isImplement(event.getItemStack())) return;
        if (event.getItemStack().getItem() instanceof ArmorItem armor) {
            event.addModifier(event.getItemStack().is(ItemTags.FOOT_ARMOR)
                    ? Attributes.MOVEMENT_SPEED : Attributes.ARMOR, implementModifier, EquipmentSlotGroup.bySlot(armor.getEquipmentSlot()));
        } else if (event.getItemStack().is(Tags.Items.TOOLS)) {
            event.addModifier(Attributes.ATTACK_SPEED, implementModifier, EquipmentSlotGroup.MAINHAND);
        }
    }

    public static CompoundTag getImplementData(IFocus focus) {
        var owner = (focus.getFocusLevel() instanceof ServerLevel sl) ? focus.getDiagram().getOwner(sl) : null;
        return owner == null ? new CompoundTag() : ImplementManager.getImplementData(owner);
    }

    @SubscribeEvent
    public static void clientTick(ClientTickEvent.Post e) {
        if (!Keybindings.KEY_IMPLEMENT.consumeClick()) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        OtherversePacketHandler.INSTANCE.sendToServer(new FetchImplementMessage(true));
    }

    @SubscribeEvent
    public static void playerDeath(PlayerEvent.Clone e) {
        OtherverseAttachments.practice(e.getEntity()).ifPresent(practice ->
        {
            practice.setImplement(getImplementData(e.getOriginal()), null);
            practice.setFamiliar(FamiliarManager.getFamiliarData(e.getOriginal()), null);

            if (e.getOriginal().getPersistentData().getBoolean("hadImplement")) {
                var implement = getImplementInstance(e.getEntity());
                if (implement.isEmpty()) return;
                ItemData.setTag(implement, e.getOriginal().getPersistentData().getCompound("implementTag"));
                e.getEntity().getInventory().add(implement);
            }
        });
    }

    @SubscribeEvent
    public static void playerSpawn(EntityJoinLevelEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        OtherverseAttachments.practice(player).ifPresent(practice -> practice.sync(player));
    }

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent e) {
        if (!isImplement(e.getItemStack())) return;
        var tag = ItemData.getTag(e.getItemStack());
        if (tag == null) return;
        var spiritType = tag.getString("implement_spirit");
        e.getToolTip().add(Component.translatable("otherverse.tooltip.implement", SpiritType.getDisplayName(spiritType)).withStyle(Style.EMPTY.withColor(IMPLEMENT_UI_COLOR)));
        if (tag.contains("implement_max_uses")) {
            e.getToolTip().add(Component.translatable("otherverse.tooltip.implement_uses",
                    tag.getInt("implement_remaining_uses"), tag.getInt("implement_max_uses")).withStyle(Style.EMPTY.withColor(IMPLEMENT_UI_COLOR)));
        }
    }

    @SubscribeEvent
    public static void wakeUp(PlayerWakeUpEvent e) {
        var player = e.getEntity();
        if (!(player instanceof ServerPlayer sp)) return;
        if (!getImplementData(player).isEmpty() && !player.isCreative() && !OtherverseConfig.CAN_REDO_RITUALS.get())
            return;
        var positionsToCheck = new ArrayList<BlockPos>();
        positionsToCheck.add(player.blockPosition());
        positionsToCheck.add(player.blockPosition().north());
        positionsToCheck.add(player.blockPosition().south());
        positionsToCheck.add(player.blockPosition().east());
        positionsToCheck.add(player.blockPosition().west());

        for (var pos : positionsToCheck) {
            var focus = DiagramManager.getOrCreateLevelData(player.level()).allBlockFoci.get(pos);
            if (focus == null) continue;
            for (var influence : focus.getDiagram().influences.entrySet()) {
                if (!influence.getValue().equals(focus.getPos())) continue;
                if (!(player.level().getBlockEntity(influence.getKey()) instanceof ChalkCircle cc)) continue;
                if (!canBeImplement(cc.getItem())) continue;
                if (!getImplementData(player).isEmpty() && !player.isCreative()) {
                    SpiritAffinityTracker.decreaseAllAffinities(sp);
                }
                new ImplementumProcess(cc, 200, sp);
                return;
            }
        }
    }

    private static boolean canBeImplement(ItemStack item) {
        if (item.getTags().anyMatch(t -> t.location().getPath().contains("tool"))) return true;
        if (allowedImplements.contains(BuiltInRegistries.ITEM.getKey(item.getItem()).toString())) return true;
        return item.is(Tags.Items.TOOLS) || item.is(Tags.Items.ARMORS) || item.is(Tags.Items.DYES) || item.getItem() instanceof ArmorItem
                || durabilities.containsKey(item.getItem()) || item.has(DataComponents.FOOD) || item.is(Items.SCULK_SHRIEKER)
                || item.is(Items.CHAIN) || item.is(Items.BUCKET) || item.is(Items.WATER_BUCKET) || item.is(Items.FLINT_AND_STEEL)
                || item.is(Items.CLOCK) || item.is(OtherverseItems.HOMUNCULUS_HEART.get());
    }

    @SubscribeEvent
    public static void eatItem(LivingEntityUseItemEvent.Finish e) {
        var itemStack = e.getItem();
        if (!isImplement(itemStack) || !itemStack.has(DataComponents.FOOD)) return;
        if (ItemData.hasTag(itemStack) && ItemData.getTag(itemStack).contains("implement_max_uses")) {
            var tag = ItemData.getTag(itemStack);
            var newAmount = tag.getInt("implement_remaining_uses") - 1;
            if (newAmount <= 0) {
                return;
            }
            tag.putInt("implement_remaining_uses", newAmount);
            e.setResultStack(itemStack);
        }
    }

    @SubscribeEvent
    public static void onPlaceShrieker(PlayerInteractEvent.RightClickBlock e) {
        if (shriek(e)) {
            e.setCancellationResult(InteractionResult.CONSUME);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClickShrieker(PlayerInteractEvent.RightClickItem e) {
        if (shriek(e)) {
            e.setCancellationResult(InteractionResult.CONSUME);
            e.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onImplementBreak(PlayerDestroyItemEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer sp) || !isImplement(event.getOriginal())) return;
        var tag = getImplementData(sp);
        if (tag == null || !tag.getBoolean("ruins_aligned")) return;
        RuinsManager.sendToRuins(sp);
    }

    /** @return true if the event should be cancelled (it was a shrieker implement). */
    public static boolean shriek(PlayerInteractEvent e) {
        var stack = e.getItemStack();
        if (!isImplement(stack) || !stack.is(Items.SCULK_SHRIEKER)) return false;
        if (!(e.getLevel() instanceof ServerLevel sl)) return true;
        var player = e.getEntity();
        if (!player.isCreative()) {
            if (player.experienceLevel < 1) return true;
            player.giveExperienceLevels(-1);
        }
        var pos = player.blockPosition();
        var didSpawn = SpawnUtil.trySpawnMob(EntityType.WARDEN, MobSpawnType.TRIGGERED, sl, pos, 20, 5, 6, SpawnUtil.Strategy.ON_TOP_OF_COLLIDER).isPresent();
        if (!didSpawn) return true;
        player.getInventory().removeItem(stack);
        Warden.applyDarknessAround(sl, Vec3.atCenterOf(pos), null, 40);
        sl.levelEvent(3007, pos, 0);
        sl.gameEvent(GameEvent.SHRIEK, pos, GameEvent.Context.of(player));
        return true;
    }

    public static CompoundTag getImplementData(Player player) {
        AtomicReference<CompoundTag> tag = new AtomicReference<>(new CompoundTag());
        OtherverseAttachments.practice(player).ifPresent(practice -> {
            tag.set(practice.getImplement());
        });
        return tag.get();
    }

    public static ItemStack getImplementInstance(Player player) {
        var tag = getImplementData(player);
        if (!tag.contains("item")) return ItemStack.EMPTY;
        var itemName = tag.getString("item");
        var stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(itemName)));
        addImplementTag(stack, tag);
        return stack;
    }

    public static boolean isImplement(ItemStack itemStack) {
        return ItemData.hasTag(itemStack) && ItemData.getTag(itemStack).contains("implement");
    }

    private static void addImplementTag(ItemStack item, CompoundTag playerImplementTag) {
        if (!playerImplementTag.contains("item_tag")) {
            addImplementTagOld(item, playerImplementTag);
            return;
        }
        var itemTag = playerImplementTag.getCompound("item_tag");
        if (itemTag.contains("hallow")) {
            var hallowTag = itemTag.getCompound("hallow");
            var amount = Arrays.stream(Spirits.colorSpiritTypes).anyMatch(s -> s == Spirits.spiritsByLabel.get(hallowTag.getString("spirit_type")))
                    ? 999 : REFILL_AMOUNT;
            hallowTag.putInt("spirit_count", amount);
            hallowTag.putInt("capacity", Math.max(amount, hallowTag.getInt("capacity")));
        }
        ItemData.setTag(item, itemTag);
    }

    // left in for backwards compatibility
    private static void addImplementTagOld(ItemStack item, CompoundTag playerImplementTag) {
        var itemTag = ItemData.getOrCreateTag(item);
        itemTag.putBoolean("implement", true);
        itemTag.putInt("implement_mode", 0);
        if (item.getItem() instanceof DyeItem dye) {
            var spiritType = Spirits.colorsByDye.get(dye.getDyeColor());
            HallowHelper.addFakeEnchantment(itemTag);
            var hallowTag = new CompoundTag();
            hallowTag.putInt("capacity", 999);
            hallowTag.putInt("spirit_count", 999);
            hallowTag.putString("spirit_type", spiritType.label());
            itemTag.put("hallow", hallowTag);
        }
        itemTag.putString("implement_spirit", playerImplementTag.getString("spirit"));
        for (var s : new String[]{"Trim", "Enchantments"}) {
            if (playerImplementTag.contains(s)) {
                itemTag.put(s, playerImplementTag.get(s));
            }
        }
        var durability = durabilities.get(item.getItem());
        if (item.has(DataComponents.FOOD)) {
            durability = 9;
        }
        if (durability != null) {
            itemTag.putInt("implement_max_uses", durability);
            itemTag.putInt("implement_remaining_uses", durability);
        }
    }

    public static void makeImplement(ServerPlayer player, ItemStack item) {
        var playerImplementTag = new CompoundTag();
        if (item.is(Items.WATER_BUCKET)) item = new ItemStack(Items.BUCKET);
        playerImplementTag.putString("item", BuiltInRegistries.ITEM.getKey(item.getItem()).toString());

        // modify item tag, this will get saved
        var itemTag = ItemData.getOrCreateTag(item);
        itemTag.putBoolean("implement", true);
        itemTag.putInt("implement_mode", 0);
        if (item.getItem() instanceof DyeItem dye) {
            var spiritType = Spirits.colorsByDye.get(dye.getDyeColor());
            HallowHelper.addFakeEnchantment(itemTag);
            var hallowTag = new CompoundTag();
            hallowTag.putInt("capacity", 999);
            hallowTag.putInt("spirit_count", 999);
            hallowTag.putString("spirit_type", spiritType.label());
            itemTag.put("hallow", hallowTag);
        }
        var durability = durabilities.get(item.getItem());
        if (item.has(DataComponents.FOOD)) {
            durability = 9;
        }
        if (durability != null) {
            itemTag.putInt("implement_max_uses", durability);
            itemTag.putInt("implement_remaining_uses", durability);
        }
        if (item.isDamageableItem() && ((float) item.getDamageValue() / item.getMaxDamage() > 0.9f)) {
            playerImplementTag.putBoolean("ruins_aligned", true);
        }

        var mostSpirit = Spirits.OVERWORLD;
        if (ItemData.hasTag(item) && ItemData.getTag(item).contains("hallow")) {
            mostSpirit = Spirits.spiritsByLabel.get(ItemData.getTag(item).getCompound("hallow").getString("spirit_type"));
        } else if (item.is(Items.BUCKET)) {
            mostSpirit = Spirits.TECH;
        } else if (item.getItem() instanceof MobBucketItem) {
            mostSpirit = Spirits.FLESH;
        } else {
            var mostAmount = 0;
            for (var spiritType : SpiritLabeler.getSpiritsFor(item.getItem()).entrySet()) {
                var amount = spiritType.getValue();
                if (Arrays.stream(Spirits.colorSpiritTypes).noneMatch((s -> s == spiritType.getKey()))) {
                    amount *= 32;
                }
                if (amount > mostAmount) {
                    mostAmount = amount;
                    mostSpirit = spiritType.getKey();
                }
            }
        }
        SpiritAffinityTracker.setImplementAffinity(mostSpirit, player);
        playerImplementTag.putString("spirit", mostSpirit.label());
        itemTag.putString("implement_spirit", mostSpirit.label());
        playerImplementTag.put("item_tag", itemTag);
        OtherverseAttachments.practice(player).ifPresent(practice -> practice.setImplement(playerImplementTag, player));
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            var id = ResourceLocation.fromNamespaceAndPath(Otherverse.MODID, "implement_slot");
            inventory.removeSlotModifier("implement", id);
            inventory.addPermanentSlotModifier("implement", id, 1, AttributeModifier.Operation.ADD_VALUE);
        });
        Otherverse.ADVANCEMENTS.trigger(player, "implementum");
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemToss(ItemTossEvent event) {
        if (!isImplement(event.getEntity().getItem())) return;
        event.setCanceled(true);
        event.getPlayer().addItem(event.getEntity().getItem());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent event) {
        if (event.isCanceled()) return;
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        var hadImplement = false;
        var inventory = p.getInventory();
        CompoundTag implementTag = null;
        for (var i = 0; i < inventory.getContainerSize(); i++) {
            var item = inventory.getItem(i);
            if (isImplement(item)) {
                implementTag = ItemData.getTag(item);
                inventory.removeItem(i, item.getCount());
                hadImplement = true;
            }
        }
        var curioInv = CuriosApi.getCuriosInventory(p);
        if (curioInv.isPresent()) {
            for (Map.Entry<String, ICurioStacksHandler> entry : curioInv.get().getCurios().entrySet()) {
                ICurioStacksHandler curioInventory = entry.getValue();
                var stacks = curioInventory.getStacks();
                for (var i = 0; i < stacks.getSlots(); i++) {
                    if (isImplement(stacks.getStackInSlot(i))) {
                        implementTag = ItemData.getTag(stacks.getStackInSlot(i));
                        stacks.setStackInSlot(i, ItemStack.EMPTY);
                        hadImplement = true;
                    }
                }
            }
        }
        for (var slot : EquipmentSlot.values()) {
            if (isImplement(p.getItemBySlot(slot))) {
                implementTag = ItemData.getTag(p.getItemBySlot(slot));
                p.setItemSlot(slot, ItemStack.EMPTY);
                hadImplement = true;
            }
        }
        p.getPersistentData().putBoolean("hadImplement", hadImplement);
        if (implementTag == null) implementTag = new CompoundTag();
        p.getPersistentData().put("implementTag", implementTag);
    }

    public static void fetchImplement(ServerPlayer player) {
        var demesne = DemesnesManager.getData(player);
        if (demesne != null && demesne == DemesnesManager.getData(player.serverLevel(), player.blockPosition())
                && demesne.getPerkLevel(DemesnesManager.DemesnePerk.VEIN_MINE) > 0
                && player.getMainHandItem().getItem() instanceof DiggerItem) {
            changeImplementMode(player.getMainHandItem(), player);
            return;
        }
        var implement = getImplementInstance(player);
        if (implement.isEmpty()) return;
        var items = player.getInventory().items;
        var curioInv = CuriosApi.getCuriosInventory(player);
        ItemStack implementItem = null;
        if (curioInv.isPresent()) {
            var itemHolder = curioInv.get().findFirstCurio(ImplementManager::isImplement);
            if (itemHolder.isPresent()) {
                implementItem = itemHolder.get().stack();
            }
        }
        if (implementItem == null) {
            for (var item : items) {
                if (isImplement(item)) {
                    implementItem = item;
                }
            }
        }
        if (implementItem == null) {
            for (var item : player.getAllSlots()) {
                if (isImplement(item)) {
                    implementItem = item;
                }
            }
        }
        if (implementItem != null) {
            LOGGER.debug("already has implement: " + implementItem);
            if (implementItem.getItem() instanceof DiggerItem) {
                changeImplementMode(implementItem, player);
            } else if (ItemData.getTag(implementItem).contains("hallow")) {
                var hallow = ItemData.getTag(implementItem).getCompound("hallow");
                if (!player.isCreative() && !SelfManager.changeSelf(player, -1)) return;
                hallow.putInt("spirit_count", Math.min(hallow.getInt("capacity"), hallow.getInt("spirit_count") + REFILL_AMOUNT));
            }
            return;
        }
        EquipmentSlot slot = null;
        if (implement.getItem() instanceof ArmorItem armorItem) {
            var s = armorItem.getEquipmentSlot();
            if (player.getItemBySlot(s).isEmpty()) slot = s;
        }
        if (slot == null && player.getInventory().getFreeSlot() == -1) {
            player.displayClientMessage(Component.translatable("otherverse.implement.no_free_slot"), true);
            return;
        }
        var shouldSpendSelf = !player.isCreative();
        if (implement.is(Items.TRIDENT)) {
            for (var trident : player.level().getEntitiesOfClass(ThrownTrident.class, player.getBoundingBox().inflate(64))) {
                if (trident.getOwner() == player) {
                    trident.discard();
                    shouldSpendSelf = false;
                    break;
                }
            }
        }
        if (shouldSpendSelf && !SelfManager.changeSelf(player, -1)) return;
        if (slot == null) {
            player.getInventory().add(implement);
        } else {
            player.setItemSlot(slot, implement);
        }
    }

    private static void changeImplementMode(ItemStack item, ServerPlayer player) {
        var oldMode = ItemData.getTag(item).getInt("implement_mode");
        var vals = ImplementVeinMining.MiningMode.values();
        var newModeIndex = (oldMode + 1) % vals.length;
        var newMode = ImplementVeinMining.MiningMode.values()[newModeIndex];
        player.displayClientMessage(Component.translatable("otherverse.implement.mode." + newMode.name().toLowerCase(Locale.ROOT)), true);
        ItemData.getTag(item).putInt("implement_mode", newModeIndex);
    }

    public static void preloadImplements() {
        for (var item : BuiltInRegistries.ITEM) {
            if (item instanceof BlockItem bi && bi.getBlock() instanceof BonemealableBlock) {
                durabilities.put(item, 32);
            }
        }
    }
}

package com.shermansplanet.otherverse;

import com.shermansplanet.otherverse.capabilities.IPracticeCapability;
import com.shermansplanet.otherverse.capabilities.PracticeCapabilityImplementation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.Optional;
import java.util.function.Supplier;

/** Data attachments (NeoForge's replacement for entity capabilities). */
public final class OtherverseAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, Otherverse.MODID);

    /** Per-player practice data (implement, familiar, Macabre quest stage). Formerly the practice capability. */
    public static final Supplier<AttachmentType<PracticeCapabilityImplementation>> PRACTICE =
            ATTACHMENTS.register("practice", () -> AttachmentType.<net.minecraft.nbt.CompoundTag, PracticeCapabilityImplementation>serializable(
                    () -> new PracticeCapabilityImplementation()).build());

    /** Same shape as the old {@code getCapability(PRACTICE_HANDLER)}: present for players only. */
    public static Optional<IPracticeCapability> practice(Entity entity) {
        return entity instanceof Player player ? Optional.of(player.getData(PRACTICE)) : Optional.empty();
    }

    private OtherverseAttachments() {}
}

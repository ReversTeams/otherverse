package com.shermansplanet.otherverse;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/** Advancement trigger "otherverse:perform_practice" (registered in Otherverse#TRIGGERS). */
public class PracticeTrigger extends SimpleCriterionTrigger<PracticeTrigger.TriggerInstance> {

    public void trigger(ServerPlayer player, String practiceName) {
        if (player == null) return;
        this.trigger(player, instance -> instance.matches(practiceName));
    }

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, String practice)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                Codec.STRING.fieldOf("practice").forGetter(TriggerInstance::practice)
        ).apply(inst, TriggerInstance::new));

        public boolean matches(String practiceName) {
            return this.practice.equals(practiceName);
        }
    }
}

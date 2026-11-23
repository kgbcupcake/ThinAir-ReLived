package dev.maire.thinair.handler;

import dev.maire.thinair.config.ThinAirConfig;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Drowned;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

public class DrownedAttackHandler {

    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        LivingEntity entity = event.getEntity();
        if (event.getSource().getEntity() instanceof Drowned
                && event.getSource().is(DamageTypes.MOB_ATTACK)
                // Air lost underwater never comes back while water breathing is active, so choking
                // would quietly empty the meter and end in drowning damage despite the effect.
                && !MobEffectUtil.hasWaterBreathing(entity)) {
            entity.setAirSupply(entity.getAirSupply() - ThinAirConfig.get().drownedChoking());
        }
    }
}

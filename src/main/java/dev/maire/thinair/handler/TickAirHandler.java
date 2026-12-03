package dev.maire.thinair.handler;

import dev.maire.thinair.api.AirQualityHelper;
import dev.maire.thinair.api.AirQualityLevel;
import dev.maire.thinair.client.ClientPlayerAirQualityCache;
import dev.maire.thinair.init.ModRegistry;
import dev.maire.thinair.player.PlayerAirQuality;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingBreatheEvent;

public class TickAirHandler {

    public static void onLivingBreathe(LivingBreatheEvent event) {
        LivingEntity entity = event.getEntity();
        boolean clientSide = entity.level().isClientSide();
        // The client runs the vanilla breathing tick for its own player too. If we leave it alone
        // there, it predicts vanilla behaviour (free refill in any air) and the bubble meter jumps
        // back and forth as every server air update corrects it. So mirror the server's result
        // using the air quality the server last synced; all other client entities are left alone.
        if (clientSide && !(entity instanceof Player player && player.isLocalPlayer())) {
            return;
        }
        if (!AirQualityHelper.INSTANCE.isSensitiveToAirQuality(entity)) {
            return;
        }

        AirQualityLevel airQualityLevel;
        if (clientSide) {
            airQualityLevel = ClientPlayerAirQualityCache.get(entity.getId());
            if (airQualityLevel == null) {
                return;
            }
        } else {
            airQualityLevel = AirQualityHelper.INSTANCE.getAirQualityAtLocation(entity);
        }

        if (entity instanceof ServerPlayer player) {
            ModRegistry.BREATHE_AIR_TRIGGER.get().trigger(player, airQualityLevel);
            PlayerAirQuality.setIfChanged(player, airQualityLevel);
        }

        int airDelta = airQualityLevel.getAirAmountAfterProtection(entity);
        if (airDelta < 0) {
            event.setCanBreathe(false);
            event.setConsumeAirAmount(Math.abs(airDelta));
        } else if (airDelta > 0) {
            event.setCanBreathe(true);
            event.setRefillAirAmount(airDelta);
        } else {
            event.setCanBreathe(true);
            int refillAirAmount = airQualityLevel.getRefillAirAmountFromBreathingEquipment(
                    entity, event.getRefillAirAmount()
            );
            event.setRefillAirAmount(refillAirAmount);
        }
    }
}

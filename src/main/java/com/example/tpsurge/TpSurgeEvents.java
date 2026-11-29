package com.example.tpsurge;

import com.dragonminez.common.events.DMZEvent;
import com.dragonminez.common.init.entities.ki.AbstractKiProjectile;
import com.dragonminez.common.stats.StatsData;
import com.dragonminez.common.stats.StatsCapability;
import com.dragonminez.common.stats.StatsProvider;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = TpSurgeMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TpSurgeEvents {
    private static final double[] REWARD_MULTIPLIERS = {0.10, 0.20, 0.40, 0.80, 2.00, 5.00, 10.00};
    private static final double[] CUMULATIVE_CHANCES = {0.40, 0.70, 0.88, 0.95, 0.98, 0.995, 1.00};
    private static final double KI_AND_STRIKE_CHANCE_FACTOR = 0.25;

    private TpSurgeEvents() {}

    /** One full-rate roll per ordinary melee attack event against a living target. */
    @SubscribeEvent
    public static void onMeleeAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) return;
        if (!(event.getTarget() instanceof LivingEntity)) return;
        rollAndAward(serverPlayer, getStats(serverPlayer), 1.0);
    }

    /**
     * A LivingHurtEvent occurs for each actual projectile impact/damage application.
     * Using the direct entity identifies DragonMineZ ki projectiles, so each hit from
     * a barrage or each repeated beam hit receives an independent 25%-rate roll.
     */
    @SubscribeEvent
    public static void onKiProjectileHit(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof AbstractKiProjectile projectile)) return;
        if (event.getAmount() <= 0.0F) return;
        Entity owner = projectile.getOwner();
        if (!(owner instanceof ServerPlayer player) || player.level().isClientSide) return;
        rollAndAward(player, getStats(player), KI_AND_STRIKE_CHANCE_FACTOR);
    }

    /** One 25%-rate roll when a DragonMineZ strike technique is activated. */
    @SubscribeEvent
    public static void onStrikeAttack(DMZEvent.StrikeAttackFireEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null || player.level().isClientSide) return;
        rollAndAward(player, event.getStatsData(), KI_AND_STRIKE_CHANCE_FACTOR);
    }

    private static StatsData getStats(ServerPlayer player) {
        return StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
    }

    private static void rollAndAward(ServerPlayer player, StatsData stats, double chanceFactor) {
        if (stats == null || player.level().isClientSide) return;
        if (player.getRandom().nextDouble() >= chanceFactor) return;

        double roll = player.getRandom().nextDouble();
        double rewardMultiplier = 0.0;
        for (int i = 0; i < CUMULATIVE_CHANCES.length; i++) {
            if (roll < CUMULATIVE_CHANCES[i]) {
                rewardMultiplier = REWARD_MULTIPLIERS[i];
                break;
            }
        }
        if (rewardMultiplier <= 0.0) return;

        int totalStats = stats.getStats().getTotalStats();
        int nextPointCost = stats.getSingleStatCost(totalStats);
        if (nextPointCost <= 0 || nextPointCost == Integer.MAX_VALUE) return;

        double reward = Math.max(1.0, Math.floor(nextPointCost * rewardMultiplier));
        stats.getResources().addTrainingPoints(reward, false, false);
    }
}

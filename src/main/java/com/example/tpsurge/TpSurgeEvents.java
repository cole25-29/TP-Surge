package com.example.tpsurge;

import com.dragonminez.common.config.TpSource;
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
    private static final double[] REWARD_MULTIPLIERS = {0.10, 0.20, 0.40, 0.80, 2.00, 5.00};
    private static final double[] CUMULATIVE_CHANCES = {0.40, 0.70, 0.88, 0.95, 0.98, 1.00};
    private static final String[] RARITIES = {"COMMON", "UNCOMMON", "RARE", "EPIC", "LEGENDARY", "MYTHIC"};
    private static final double KI_AND_STRIKE_CHANCE_FACTOR = 0.25;

    private TpSurgeEvents() {}

    @SubscribeEvent
    public static void onMeleeAttack(AttackEntityEvent event) {
        Player player = event.getEntity();
        if (!(player instanceof ServerPlayer serverPlayer) || player.level().isClientSide) return;
        if (!(event.getTarget() instanceof LivingEntity)) return;
        rollAndAward(serverPlayer, getStats(serverPlayer), 1.0, "MELEE");
    }

    @SubscribeEvent
    public static void onKiProjectileHit(LivingHurtEvent event) {
        DamageSource source = event.getSource();
        if (!(source.getDirectEntity() instanceof AbstractKiProjectile projectile)) return;
        if (event.getAmount() <= 0.0F) return;
        Entity owner = projectile.getOwner();
        if (!(owner instanceof ServerPlayer player) || player.level().isClientSide) return;
        rollAndAward(player, getStats(player), KI_AND_STRIKE_CHANCE_FACTOR, "KI");
    }

    @SubscribeEvent
    public static void onStrikeAttack(DMZEvent.StrikeAttackFireEvent event) {
        ServerPlayer player = event.getPlayer();
        if (player == null || player.level().isClientSide) return;
        rollAndAward(player, event.getStatsData(), KI_AND_STRIKE_CHANCE_FACTOR, "STRIKE");
    }

    static StatsData getStats(ServerPlayer player) {
        return StatsProvider.get(StatsCapability.INSTANCE, player).orElse(null);
    }

    private static void rollAndAward(ServerPlayer player, StatsData stats, double chanceFactor, String attackType) {
        if (stats == null || player.level().isClientSide) {
            TpSurgeHistory.add(player, attackType, 0, "FAILED", false);
            return;
        }

        net.minecraft.nbt.CompoundTag progress = TpSurgeProgress.data(player);
        if (progress.getInt("used") >= progress.getInt("capacity")) return;

        // Record every eligible event, including attempts that fail the TP Surge chance roll.
        if (player.getRandom().nextDouble() >= chanceFactor) {
            TpSurgeHistory.add(player, attackType, 0, "FAILED", false);
            return;
        }

        double roll = player.getRandom().nextDouble();
        int tier = 0;
        while (tier < CUMULATIVE_CHANCES.length - 1 && roll >= CUMULATIVE_CHANCES[tier]) tier++;
        int totalStats = stats.getStats().getTotalStats();
        int nextPointCost = stats.getSingleStatCost(totalStats);
        if (nextPointCost <= 0 || nextPointCost == Integer.MAX_VALUE) {
            TpSurgeHistory.add(player, attackType, 0, RARITIES[tier], false);
            return;
        }

        double baseReward = Math.max(1.0, Math.floor(nextPointCost * REWARD_MULTIPLIERS[tier] * progress.getInt("level")));
        int baseRewardInt = (int)Math.min(Integer.MAX_VALUE, baseReward);
        // Use DMZ's own TRAINING source calculation so its configured TP multipliers apply.
        int finalReward = stats.calculateTPGain(baseRewardInt, TpSource.TRAINING);
        if (finalReward <= 0) {
            TpSurgeHistory.add(player, attackType, 0, RARITIES[tier], false);
            return;
        }

        stats.getResources().addTrainingPoints((double)finalReward, false, false);
        progress.putInt("used", progress.getInt("used") + 1);
        TpSurgeHistory.add(player, attackType, finalReward, RARITIES[tier], true);
    }
}

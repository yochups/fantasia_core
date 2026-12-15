package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.CombatConfig;
import arcane_andre.fantasia_core.network.CombatNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.ShieldBlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class ShieldCombatEvents {

    private static final TagKey<Item> SMALL = TagKey.create(Registries.ITEM,
            new ResourceLocation(FantasiaCore.MOD_ID, "small_shields"));
    private static final TagKey<Item> LARGE = TagKey.create(Registries.ITEM,
            new ResourceLocation(FantasiaCore.MOD_ID, "large_shields"));
    private static final TagKey<Item> AXE_BREAK_GUARANTEED = TagKey.create(Registries.ITEM,
            new ResourceLocation(FantasiaCore.MOD_ID, "axe_break_guaranteed_shields"));
    private static final TagKey<Item> AXE_BREAK_MEDIUM = TagKey.create(Registries.ITEM,
            new ResourceLocation(FantasiaCore.MOD_ID, "axe_break_medium_shields"));
    private static final String PARRY_CAPACITY = "fantasia_core.shield_parry_capacity";
    private static final String LAST_PARRY = "fantasia_core.shield_last_parry";
    private static final String BLOCK_CAPACITY = "fantasia_core.shield_block_capacity";
    private static final String LAST_BLOCK = "fantasia_core.shield_last_block";
    private static final String BROKEN = "fantasia_core.shield_broken";
    private static final String AXE_BREAK = "fantasia_core.shield_axe_break";

    public static boolean isShield(ItemStack stack) {
        return stack.is(SMALL) || stack.is(LARGE);
    }

    public static boolean parry(ServerPlayer player, float damage, LivingEntity attacker) {
        ItemStack shield = player.getUseItem();
        double maximum = parryMaximum(shield);
        if (maximum <= 0.0) {
            return true;
        }
        CompoundTag data = shield.getOrCreateTag();
        double remaining = remaining(data, PARRY_CAPACITY, LAST_PARRY, maximum,
                CombatConfig.PARRY_RECHARGE_DELAY_TICKS.get(), player.level().getGameTime());
        data.putLong(LAST_PARRY, player.level().getGameTime());
        if (damage > remaining) {
            data.putDouble(PARRY_CAPACITY, 0.0);
            CombatNetwork.sendShake(player, Math.min(2.0F, 0.35F + damage * 0.04F), 8);
            return false;
        }
        data.putDouble(PARRY_CAPACITY, Math.max(0.0, remaining - damage));
        ParryEvents.onShieldParry(player, attacker, damage);
        return true;
    }

    @SubscribeEvent
    public static void onShieldBlock(ShieldBlockEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !isShield(player.getUseItem())) {
            return;
        }
        ItemStack shield = player.getUseItem();
        boolean large = shield.is(LARGE) && !shield.is(SMALL);
        double maximum = large ? CombatConfig.LARGE_SHIELD_BLOCK_CAPACITY.get()
                : CombatConfig.SMALL_SHIELD_BLOCK_CAPACITY.get();
        CompoundTag data = shield.getOrCreateTag();
        if (data.getBoolean(BROKEN) && !player.getCooldowns().isOnCooldown(shield.getItem())) {
            data.remove(BLOCK_CAPACITY);
            data.remove(BROKEN);
        }
        long time = player.level().getGameTime();
        double remaining = remaining(data, BLOCK_CAPACITY, LAST_BLOCK, maximum,
                CombatConfig.SHIELD_BLOCK_RECHARGE_DELAY_TICKS.get(), time);
        double blockedFraction = remaining / maximum;
        LivingEntity attacker = event.getDamageSource().getDirectEntity() instanceof LivingEntity living
                ? living : null;
        boolean axe = attacker != null && attacker.getMainHandItem().canDisableShield(shield, player, attacker);
        if (axe && shield.is(AXE_BREAK_MEDIUM)) {
            remaining -= event.getOriginalBlockedDamage() * CombatConfig.MEDIUM_SHIELD_AXE_MULTIPLIER.get();
        } else {
            remaining -= event.getOriginalBlockedDamage();
        }
        remaining = Math.max(0.0, remaining);
        data.putDouble(BLOCK_CAPACITY, remaining);
        data.putLong(LAST_BLOCK, time);
        if (axe && (shield.is(AXE_BREAK_GUARANTEED)
                || shield.is(AXE_BREAK_MEDIUM) && remaining <= 0.0)) {
            player.getPersistentData().putBoolean(AXE_BREAK, true);
            data.putBoolean(BROKEN, true);
        }
        event.setBlockedDamage((float) (event.getOriginalBlockedDamage() * blockedFraction));
        if (large && CombatConfig.LARGE_SHIELD_SLOW_TICKS.get() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,
                    CombatConfig.LARGE_SHIELD_SLOW_TICKS.get(), 0, false, false));
        }
        ParryEvents.onBlock(player, event.getOriginalBlockedDamage() - event.getBlockedDamage());
    }

    public static boolean shouldBreakWithAxe(ServerPlayer player, ItemStack shield) {
        boolean broken = player.getPersistentData().getBoolean(AXE_BREAK);
        player.getPersistentData().remove(AXE_BREAK);
        return isShield(shield) && broken;
    }

    private static double parryMaximum(ItemStack stack) {
        if (stack.is(SMALL)) {
            return CombatConfig.SMALL_SHIELD_CAPACITY.get();
        }
        return stack.is(LARGE) ? CombatConfig.LARGE_SHIELD_CAPACITY.get() : 0.0;
    }

    private static double remaining(CompoundTag data, String key, String lastKey, double maximum,
                                    int delay, long time) {
        if (!data.contains(key) || time < data.getLong(lastKey)
                || time - data.getLong(lastKey) >= delay) {
            return maximum;
        }
        return Math.max(0.0, Math.min(maximum, data.getDouble(key)));
    }
}

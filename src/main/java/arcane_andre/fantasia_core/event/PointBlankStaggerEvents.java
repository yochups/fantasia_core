package arcane_andre.fantasia_core.event;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.config.CombatConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID)
public class PointBlankStaggerEvents {

    private static final TagKey<Item> GUNS = TagKey.create(Registries.ITEM,
            new ResourceLocation(FantasiaCore.MOD_ID, "point_blank_stagger_guns"));
    private static final ResourceLocation BULLET = new ResourceLocation("musketmod", "bullet");
    public static final String STAGGER_BULLET = "fantasia_core.point_blank_stagger";

    public static boolean isGun(ItemStack stack) {
        return stack.is(GUNS);
    }

    @SubscribeEvent
    public static void onBulletDamage(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide || !(event.getSource().getDirectEntity() instanceof Projectile bullet)
                || !BULLET.equals(ForgeRegistries.ENTITY_TYPES.getKey(bullet.getType()))
                || !(bullet.getOwner() instanceof Player player) || event.getAmount() <= 0.0F
                || player.distanceToSqr(event.getEntity()) > Math.pow(CombatConfig.POINT_BLANK_STAGGER_DISTANCE.get(), 2)
                || !bullet.getPersistentData().getBoolean(STAGGER_BULLET)) {
            return;
        }
        StaggerEvents.forceStagger(event.getEntity());
    }
}

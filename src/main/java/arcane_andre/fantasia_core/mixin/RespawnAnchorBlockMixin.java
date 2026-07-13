package arcane_andre.fantasia_core.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RespawnAnchorBlock.class)
public class RespawnAnchorBlockMixin {

    private static final TagKey<Item> RESPAWN_ANCHOR_FUELS = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("fantasia_core", "respawn_anchor_fuels")
    );

    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void onUse(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (itemStack.is(RESPAWN_ANCHOR_FUELS)) {
            if (state.getValue(RespawnAnchorBlock.CHARGE) < 4) {
                RespawnAnchorBlock.charge(player, level, pos, state);

                if (!player.getAbilities().instabuild) {
                    itemStack.shrink(1);
                }
                cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide));
                return;
            }
        }

        if (itemStack.is(Items.GLOWSTONE)) {
            if (state.getValue(RespawnAnchorBlock.CHARGE) < 4) {
                cir.setReturnValue(InteractionResult.PASS);
            }
        }
    }
}
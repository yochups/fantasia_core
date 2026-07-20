package arcane_andre.fantasia_core.mixin;

import net.firefoxsalesman.dungeonslibs.capabilities.builtinenchantments.AttacherBuiltInEnchantments;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import noppes.npcs.items.ItemScripted; // IMPORTANTE: Importa a classe do CustomNPCs
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = AttacherBuiltInEnchantments.class, remap = false)
public class AttacherBuiltInEnchantmentsMixin {

    @Inject(method = "attach", at = @At("HEAD"), cancellable = true)
    private static void avoidCustomNPCsLoop(AttachCapabilitiesEvent<ItemStack> event, CallbackInfo ci) {
        ItemStack stack = event.getObject();

        if (stack != null && !stack.isEmpty()) {

            if (stack.getItem() instanceof ItemScripted) {
                ci.cancel();
            }
        }
    }
}
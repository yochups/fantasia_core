package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.client.compat.EmiSearchTrees;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.client.searchtree.SearchRegistry;
import net.minecraft.client.searchtree.SearchTree;
import net.minecraft.world.item.ItemStack;
import org.embeddedt.modernfix.platform.ModernFixPlatformHooks;
import org.embeddedt.modernfix.searchtree.RecipeBookSearchTree;
import org.embeddedt.modernfix.searchtree.SearchTreeProviderRegistry;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraftforge.fml.ModList;

import java.util.List;

@Mixin(value = Minecraft.class, priority = 900)
public class MinecraftEmiSearchMixin {

    @Inject(method = "createSearchTrees", at = @At("HEAD"), cancellable = true)
    private void fantasia$emiSearchTrees(CallbackInfo ci) {
        if (!ModList.get().isLoaded("modernfix") || !ModList.get().isLoaded("emi")
                || SearchTreeProviderRegistry.getSearchTreeProvider() != EmiSearchTrees.PROVIDER) {
            return;
        }
        Minecraft client = (Minecraft) (Object) this;
        SearchRegistry registry = client.getSearchTreeManager();
        registry.register(SearchRegistry.RECIPE_COLLECTIONS,
                list -> new RecipeBookSearchTree((SearchTree<ItemStack>) EmiSearchTrees.PROVIDER.getSearchTree(false, null),
                        (List<RecipeCollection>) list));
        ModernFixPlatformHooks.INSTANCE.registerCreativeSearchTrees(registry,
                EmiSearchTrees.PROVIDER, client::populateSearchTree);
        GLFWErrorCallback callback = GLFW.glfwSetErrorCallback(null);
        try {
            for (KeyMapping mapping : client.options.keyMappings) {
                mapping.getTranslatedKeyMessage();
            }
        } finally {
            GLFW.glfwSetErrorCallback(callback);
        }
        ci.cancel();
    }
}

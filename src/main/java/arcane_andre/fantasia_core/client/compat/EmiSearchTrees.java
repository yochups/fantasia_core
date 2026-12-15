package arcane_andre.fantasia_core.client.compat;

import arcane_andre.fantasia_core.FantasiaCore;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import net.minecraft.client.searchtree.PlainTextSearchTree;
import net.minecraft.client.searchtree.RefreshableSearchTree;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.embeddedt.modernfix.searchtree.SearchTreeProviderRegistry;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class EmiSearchTrees {

    public static final SearchTreeProviderRegistry.Provider PROVIDER = new SearchTreeProviderRegistry.Provider() {
        @Override
        public RefreshableSearchTree<ItemStack> getSearchTree(boolean tag, CreativeModeTab tab) {
            return new Tree(tag, tab);
        }

        @Override
        public boolean canUse() {
            return ModList.get().isLoaded("emi");
        }

        @Override
        public String getName() {
            return "EMI";
        }
    };

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        if (ModList.get().isLoaded("modernfix") && ModList.get().isLoaded("emi")) {
            SearchTreeProviderRegistry.register(PROVIDER);
        }
    }

    private static class Tree implements RefreshableSearchTree<ItemStack> {

        private final boolean tag;
        private final CreativeModeTab tab;
        private PlainTextSearchTree<ItemStack> fallback;

        private Tree(boolean tag, CreativeModeTab tab) {
            this.tag = tag;
            this.tab = tab;
        }

        @Override
        public void refresh() {
            fallback = null;
        }

        @Override
        public List<ItemStack> search(String text) {
            if (EmiSearch.bakedStacks == null) {
                if (fallback == null) {
                    fallback = PlainTextSearchTree.create(new ArrayList<>(
                                    (tab == null ? CreativeModeTabs.searchTab() : tab).getDisplayItems()),
                            stack -> stack.getHoverName().getString().lines());
                }
                return fallback.search(text);
            }
            EmiSearch.CompiledQuery query = new EmiSearch.CompiledQuery(tag && !text.isBlank() ? "$" + text : text);
            List<ItemStack> results = new ArrayList<>();
            if (tab != null) {
                for (ItemStack item : tab.getDisplayItems()) {
                    if (query.test(EmiStack.of(item))) {
                        results.add(item);
                    }
                }
                return results;
            }
            for (EmiStack stack : EmiApi.getIndexStacks()) {
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty() && query.test(stack)) {
                    results.add(item);
                }
            }
            return results;
        }
    }
}

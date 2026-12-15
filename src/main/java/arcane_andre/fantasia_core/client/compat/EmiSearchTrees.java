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
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.embeddedt.modernfix.searchtree.SearchTreeProviderRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;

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
        private Map<Item, List<ItemStack>> tabContents;

        private Tree(boolean tag, CreativeModeTab tab) {
            this.tag = tag;
            this.tab = tab;
        }

        @Override
        public void refresh() {
            fallback = null;
            tabContents = null;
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
            for (EmiStack stack : EmiApi.getIndexStacks()) {
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty() && inTab(item) && query.test(stack)) {
                    results.add(item);
                }
            }
            return results;
        }

        private boolean inTab(ItemStack stack) {
            if (tab == null) {
                return true;
            }
            if (tabContents == null) {
                tabContents = new IdentityHashMap<>();
                for (ItemStack item : tab.getDisplayItems()) {
                    tabContents.computeIfAbsent(item.getItem(), key -> new ArrayList<>()).add(item);
                }
            }
            List<ItemStack> items = tabContents.get(stack.getItem());
            return items != null && items.stream().anyMatch(item -> ItemStack.isSameItemSameTags(item, stack));
        }
    }
}

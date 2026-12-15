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
import java.util.Set;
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
        private List<ItemStack> displayItems;
        private List<EmiStack> indexedItems;
        private Set<EmiStack> bakedStacks;

        private Tree(boolean tag, CreativeModeTab tab) {
            this.tag = tag;
            this.tab = tab;
        }

        @Override
        public void refresh() {
            fallback = null;
            displayItems = null;
            indexedItems = null;
            bakedStacks = null;
        }

        @Override
        public List<ItemStack> search(String text) {
            if (tab != null && text.isBlank()) {
                return new ArrayList<>(tab.getSearchTabDisplayItems());
            }
            if (EmiSearch.bakedStacks == null) {
                if (fallback == null) {
                    fallback = PlainTextSearchTree.create(new ArrayList<>(
                                    (tab == null ? CreativeModeTabs.searchTab() : tab).getSearchTabDisplayItems()),
                            stack -> stack.getHoverName().getString().lines());
                }
                return fallback.search(text);
            }
            EmiSearch.CompiledQuery query = new EmiSearch.CompiledQuery(tag && !text.isBlank() ? "$" + text : text);
            List<ItemStack> results = new ArrayList<>();
            if (tab != null) {
                if (displayItems == null || bakedStacks != EmiSearch.bakedStacks) {
                    indexTab();
                }
                for (int i = 0; i < displayItems.size(); i++) {
                    if (query.test(indexedItems.get(i))) {
                        results.add(displayItems.get(i));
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

        private void indexTab() {
            Map<Item, List<EmiStack>> byItem = new IdentityHashMap<>();
            for (EmiStack stack : EmiApi.getIndexStacks()) {
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty()) {
                    byItem.computeIfAbsent(item.getItem(), key -> new ArrayList<>()).add(stack);
                }
            }
            displayItems = new ArrayList<>(tab.getSearchTabDisplayItems());
            indexedItems = new ArrayList<>(displayItems.size());
            for (ItemStack item : displayItems) {
                EmiStack indexed = null;
                for (EmiStack stack : byItem.getOrDefault(item.getItem(), List.of())) {
                    if (ItemStack.isSameItemSameTags(item, stack.getItemStack())) {
                        indexed = stack;
                        break;
                    }
                }
                indexedItems.add(indexed == null ? EmiStack.of(item) : indexed);
            }
            bakedStacks = EmiSearch.bakedStacks;
        }
    }
}

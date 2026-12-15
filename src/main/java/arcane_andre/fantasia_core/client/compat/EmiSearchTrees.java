package arcane_andre.fantasia_core.client.compat;

import arcane_andre.fantasia_core.FantasiaCore;
import arcane_andre.fantasia_core.mixin.client.CreativeModeInventoryScreenAccessor;
import dev.emi.emi.api.EmiApi;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.search.EmiSearch;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Mod.EventBusSubscriber(modid = FantasiaCore.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class EmiSearchTrees {

    private static final ExecutorService SEARCH_EXECUTOR = Executors.newSingleThreadExecutor(task -> {
        Thread thread = new Thread(task, "Fantasia Creative Search");
        thread.setDaemon(true);
        return thread;
    });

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
        private volatile IndexedTab indexedTab;
        private volatile int revision;
        private volatile int cacheGeneration;
        private String pendingText;
        private Set<EmiStack> pendingBakedStacks;
        private String completedText;
        private List<ItemStack> results = List.of();

        private Tree(boolean tag, CreativeModeTab tab) {
            this.tag = tag;
            this.tab = tab;
        }

        @Override
        public void refresh() {
            fallback = null;
            displayItems = null;
            indexedTab = null;
            pendingText = null;
            pendingBakedStacks = null;
            completedText = null;
            results = List.of();
            revision++;
            cacheGeneration++;
        }

        @Override
        public List<ItemStack> search(String text) {
            if (tab != null && text.isBlank()) {
                revision++;
                pendingText = null;
                completedText = null;
                results = List.of();
                return new ArrayList<>(tab.getSearchTabDisplayItems());
            }
            if (EmiSearch.bakedStacks == null) {
                revision++;
                pendingText = null;
                if (fallback == null) {
                    fallback = PlainTextSearchTree.create(new ArrayList<>(
                                    (tab == null ? CreativeModeTabs.searchTab() : tab).getSearchTabDisplayItems()),
                            stack -> stack.getHoverName().getString().lines());
                }
                return fallback.search(text);
            }
            if (tab != null) {
                Set<EmiStack> bakedStacks = EmiSearch.bakedStacks;
                IndexedTab current = indexedTab;
                if (text.equals(completedText) && current != null && current.bakedStacks == bakedStacks) {
                    return results;
                }
                if (text.equals(pendingText) && pendingBakedStacks == bakedStacks) {
                    return results;
                }
                if (displayItems == null) {
                    displayItems = new ArrayList<>(tab.getSearchTabDisplayItems());
                }
                int request = ++revision;
                int generation = cacheGeneration;
                List<ItemStack> contents = displayItems;
                List<EmiStack> indexStacks = EmiApi.getIndexStacks();
                CreativeModeInventoryScreen screen = Minecraft.getInstance().screen instanceof CreativeModeInventoryScreen creative
                        ? creative : null;
                pendingText = text;
                pendingBakedStacks = bakedStacks;
                SEARCH_EXECUTOR.execute(() -> {
                    try {
                        searchTab(text, request, generation, contents, indexStacks, bakedStacks, screen);
                    } catch (Exception e) {
                        FantasiaCore.LOGGER.error("Error searching creative inventory", e);
                    }
                });
                return results;
            }
            EmiSearch.CompiledQuery query = new EmiSearch.CompiledQuery(tag && !text.isBlank() ? "$" + text : text);
            List<ItemStack> results = new ArrayList<>();
            for (EmiStack stack : EmiApi.getIndexStacks()) {
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty() && query.test(stack)) {
                    results.add(item);
                }
            }
            return results;
        }

        private void searchTab(String text, int request, int generation, List<ItemStack> contents,
                               List<EmiStack> indexStacks, Set<EmiStack> bakedStacks,
                               CreativeModeInventoryScreen screen) {
            if (request != revision) {
                return;
            }
            IndexedTab current = indexedTab;
            if (current == null || current.bakedStacks != bakedStacks || current.generation != generation) {
                current = indexTab(contents, indexStacks, bakedStacks, generation);
                if (generation != cacheGeneration || bakedStacks != EmiSearch.bakedStacks) {
                    return;
                }
                indexedTab = current;
            }
            EmiSearch.CompiledQuery query = new EmiSearch.CompiledQuery(tag ? "$" + text : text);
            List<ItemStack> found = new ArrayList<>();
            for (int i = 0; i < current.displayItems.size(); i++) {
                if ((i & 1023) == 0 && request != revision) {
                    return;
                }
                if (query.test(current.indexedItems.get(i))) {
                    found.add(current.displayItems.get(i));
                }
            }
            Minecraft.getInstance().execute(() -> {
                if (request != revision || generation != cacheGeneration || bakedStacks != EmiSearch.bakedStacks) {
                    return;
                }
                results = List.copyOf(found);
                completedText = text;
                pendingText = null;
                if (screen != null && Minecraft.getInstance().screen == screen) {
                    ((CreativeModeInventoryScreenAccessor) screen).fantasia$refreshSearchResults();
                }
            });
        }

        private IndexedTab indexTab(List<ItemStack> contents, List<EmiStack> indexStacks,
                                    Set<EmiStack> bakedStacks, int generation) {
            Map<Item, List<EmiStack>> byItem = new IdentityHashMap<>();
            for (EmiStack stack : indexStacks) {
                ItemStack item = stack.getItemStack();
                if (!item.isEmpty()) {
                    byItem.computeIfAbsent(item.getItem(), key -> new ArrayList<>()).add(stack);
                }
            }
            List<EmiStack> indexedItems = new ArrayList<>(contents.size());
            for (ItemStack item : contents) {
                EmiStack indexed = null;
                for (EmiStack stack : byItem.getOrDefault(item.getItem(), List.of())) {
                    if (ItemStack.isSameItemSameTags(item, stack.getItemStack())) {
                        indexed = stack;
                        break;
                    }
                }
                indexedItems.add(indexed == null ? EmiStack.of(item) : indexed);
            }
            return new IndexedTab(contents, indexedItems, bakedStacks, generation);
        }

        private static class IndexedTab {
            private final List<ItemStack> displayItems;
            private final List<EmiStack> indexedItems;
            private final Set<EmiStack> bakedStacks;
            private final int generation;

            private IndexedTab(List<ItemStack> displayItems, List<EmiStack> indexedItems,
                               Set<EmiStack> bakedStacks, int generation) {
                this.displayItems = displayItems;
                this.indexedItems = indexedItems;
                this.bakedStacks = bakedStacks;
                this.generation = generation;
            }
        }
    }
}

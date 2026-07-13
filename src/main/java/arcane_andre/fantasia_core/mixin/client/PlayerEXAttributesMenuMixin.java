package arcane_andre.fantasia_core.mixin.client;

import arcane_andre.fantasia_core.FantasiaCore;
import com.bibireden.data_attributes.api.attribute.EntityAttributeSupplier;
import com.bibireden.playerex.ui.components.AttributeListComponent;
import com.bibireden.playerex.ui.components.ProgressBarComponent;
import io.wispforest.owo.ui.component.Components;
import io.wispforest.owo.ui.component.LabelComponent;
import io.wispforest.owo.ui.container.Containers;
import io.wispforest.owo.ui.container.FlowLayout;
import io.wispforest.owo.ui.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Unique;

@Mixin(targets = "com.bibireden.playerex.ui.menus.PlayerEXAttributesMenu", remap = false)
public class PlayerEXAttributesMenuMixin {

    @Unique
    private io.wispforest.owo.ui.core.Component fantasia$dynamicManaBar = null;

    @Unique
    private LabelComponent fantasia$dynamicManaLabel = null;

    @Unique
    private io.wispforest.owo.ui.core.Component fantasia$dynamicHealthBar = null;

    @Unique
    private LabelComponent fantasia$dynamicHealthLabel = null;

    @Inject(method = "build", at = @At("TAIL"))
    private void fantasia$modifyExistingBuild(FlowLayout screenRoot, CallbackInfo ci) {

        // FantasiaCore.LOGGER.info("[FANTASIA] Initializing PlayerEX attribute menu restructuring.");
        try {
            Player player = Minecraft.getInstance().player;
            if (player == null) {
                // FantasiaCore.LOGGER.warn("[FANTASIA] Aborted: Local player instance is null during UI assembly.");
                return;
            }

            removeOriginalLayouts();

            try {
                var customDivider = Components.box(Sizing.fill(64), Sizing.fixed(2))
                        .color(Color.ofArgb(0x32FFFFFF));
                customDivider.positioning(Positioning.relative(104, 38));
                Method childMethod = this.getClass().getMethod("child", io.wispforest.owo.ui.core.Component.class);
                childMethod.invoke(this, customDivider);
            } catch (Exception e) {
                // FantasiaCore.LOGGER.error("[FANTASIA] Failed to create custom central divider line:", e);
            }

            FlowLayout spellStatsColumn = Containers.verticalFlow(Sizing.fill(65), Sizing.fill(56));
            spellStatsColumn.horizontalAlignment(HorizontalAlignment.CENTER);

            String spellSectionTitle = I18n.get("fantasia_core.ui.sections.spells_section");
            LabelComponent sectionLabel = createLabelComponent(Component.literal(spellSectionTitle));
            if (sectionLabel != null) {
                sectionLabel.color(Color.ofArgb(0x32FFFFFF)).horizontalSizing(Sizing.content());
                sectionLabel.margins(Insets.bottom(16));
                spellStatsColumn.child(sectionLabel);
            }

            setupSpellAttributes(player, spellStatsColumn);

            fantasia$dynamicHealthLabel = createLabelComponent(Component.literal(I18n.get("playerex.ui.main.labels.health") + " - <n/a>"));
            if (fantasia$dynamicHealthLabel != null) {
                fantasia$dynamicHealthLabel.color(Color.ofArgb(0x32FFFFFF))
                        .horizontalSizing(Sizing.content())
                        .positioning(Positioning.relative(50, 72));
                spellStatsColumn.child(fantasia$dynamicHealthLabel);
            }

            setupHealthProgressBar(spellStatsColumn);

            fantasia$dynamicManaLabel = createLabelComponent(Component.literal(I18n.get("fantasia_core.ui.labels.mana") + " - <n/a>"));
            if (fantasia$dynamicManaLabel != null) {
                fantasia$dynamicManaLabel.color(Color.ofArgb(0x32FFFFFF))
                        .horizontalSizing(Sizing.content())
                        .positioning(Positioning.relative(50, 86));
                spellStatsColumn.child(fantasia$dynamicManaLabel);
            }

            setupManaProgressBar(spellStatsColumn);
            spellStatsColumn.positioning(Positioning.relative(104, 98));
            spellStatsColumn.margins(Insets.top(-4));

            mountColumnToMenu(spellStatsColumn);


            FlowLayout generalCombatStatsColumn = Containers.verticalFlow(Sizing.fill(65), Sizing.fill(36));
            generalCombatStatsColumn.horizontalAlignment(HorizontalAlignment.CENTER);
            generalCombatStatsColumn.gap(4);

            String combatSectionTitle = I18n.get("fantasia_core.ui.sections.general_combat");
            LabelComponent mainTitleLabel = createLabelComponent(Component.literal(combatSectionTitle));
            if (mainTitleLabel != null) {
                mainTitleLabel.color(Color.ofArgb(0x42FFFFFF))
                        .horizontalSizing(Sizing.content());
                mainTitleLabel.margins(Insets.bottom(4));
                generalCombatStatsColumn.child(mainTitleLabel);
            }

            List<EntityAttributeSupplier> offensiveStats = new ArrayList<>();
            List<EntityAttributeSupplier> defenseStats = new ArrayList<>();

            try {
                Constructor<EntityAttributeSupplier> supplierConstructor = EntityAttributeSupplier.class.getConstructor(ResourceLocation.class);
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.attack_damage")));
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.attack_speed")));
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "life_steal")));
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "arrow_damage")));
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "draw_speed")));
                offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "armor_pierce")));

                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.max_health")));
                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.armor")));
                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "spell_resist")));
                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("combatroll", "recharge")));
                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("combatroll", "distance")));
                defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "healing_received")));
            } catch (Exception e) {
                // FantasiaCore.LOGGER.error("[FANTASIA] Failed to instantiate ResourceLocations for upper layout attributes:", e);
            }

            try {
                Constructor<AttributeListComponent> listConstructor = AttributeListComponent.class.getConstructor(String.class, Player.class, List.class);

                AttributeListComponent offensiveListComponent = listConstructor.newInstance("fantasia_core.ui.categories.offensive", player, offensiveStats);
                offensiveListComponent.horizontalSizing(Sizing.fill(46));

                AttributeListComponent defenseListComponent = listConstructor.newInstance("fantasia_core.ui.categories.defense_and_mobility", player, defenseStats);
                defenseListComponent.horizontalSizing(Sizing.fill(46));

                for (AttributeListComponent list : new AttributeListComponent[]{offensiveListComponent, defenseListComponent}) {
                    list.gap(6);
                    for (var child : list.children()) {
                        if (child instanceof FlowLayout internalLayout) {
                            internalLayout.gap(6);
                            for (var row : internalLayout.children()) {
                                row.margins(Insets.vertical(0));
                            }
                        }
                    }
                }

                FlowLayout generalCombatListsContainer = Containers.horizontalFlow(Sizing.fill(100), Sizing.content());
                generalCombatListsContainer.alignment(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
                generalCombatListsContainer.gap(6);
                generalCombatListsContainer.padding(Insets.vertical(4));

                generalCombatListsContainer.child(offensiveListComponent);
                generalCombatListsContainer.child(defenseListComponent);

                var generalCombatStatsScrollPane = Containers.verticalScroll(Sizing.fill(100), Sizing.fill(85), generalCombatListsContainer);
                generalCombatStatsScrollPane.scrollbarThiccness(7);
                generalCombatStatsScrollPane.padding(Insets.right(6));

                generalCombatStatsColumn.child(generalCombatStatsScrollPane);
            } catch (Exception e) {
                // FantasiaCore.LOGGER.error("[FANTASIA] Failed to structure upper list components:", e);
            }

            generalCombatStatsColumn.positioning(Positioning.relative(104, 0));
            mountColumnToMenu(generalCombatStatsColumn);

            updateManaStats(player);

        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Critical failure during execution of build():", e);
        }
    }

    @Inject(method = "onAttributeUpdate", at = @At("TAIL"), remap = false)
    private void triggerManaRefresh(CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            updateManaStats(player);
        }
    }

    private void removeOriginalLayouts() {
        try {
            Method childrenMethod = this.getClass().getMethod("children");
            @SuppressWarnings("unchecked")
            List<io.wispforest.owo.ui.core.Component> menuChildren = (List<io.wispforest.owo.ui.core.Component>) childrenMethod.invoke(this);

            List<io.wispforest.owo.ui.core.Component> toRemove = new ArrayList<>();
            for (io.wispforest.owo.ui.core.Component child : menuChildren) {
                if (child instanceof FlowLayout layout) {
                    try {
                        Method childByIdMethod = layout.getClass().getMethod("childById", Class.class, String.class);
                        if (childByIdMethod.invoke(layout, io.wispforest.owo.ui.core.Component.class, "combat_stats") != null ||
                                childByIdMethod.invoke(layout, io.wispforest.owo.ui.core.Component.class, "progress:health") != null) {
                            toRemove.add(layout);
                        }
                    } catch (Exception ignored) {}
                }

                String className = child.getClass().getSimpleName();
                if (className.contains("BoxComponent") || className.equals("Box")) {
                    toRemove.add(child);
                }
            }

            Method removeChildMethod = this.getClass().getMethod("removeChild", io.wispforest.owo.ui.core.Component.class);
            for (io.wispforest.owo.ui.core.Component target : toRemove) {
                removeChildMethod.invoke(this, target);
            }
        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to safely remove original layouts from the parent container:", e);
        }
    }

    private LabelComponent createLabelComponent(Component text) {
        try {
            Constructor<LabelComponent> labelConstructor =
                    LabelComponent.class.getDeclaredConstructor(LabelComponent.class.getDeclaredConstructors()[0].getParameterTypes()[0]);
            labelConstructor.setAccessible(true);
            return labelConstructor.newInstance(text);
        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to instantiate deep-reflected LabelComponent for section titles:", e);
            return null;
        }
    }

    private void setupManaProgressBar(FlowLayout spellStatsColumn) {
        try {
            ProgressBarComponent officialBar = new ProgressBarComponent(Sizing.fill(65), Sizing.fixed(4), Easing.SINE, true);
            officialBar.color(Color.ofRgb(0x235aea), Color.ofRgb(0x397bf3));
            officialBar.backgroundColor(Color.ofArgb(0x20FFFFFF));
            officialBar.positioning(Positioning.relative(50, 92));

            this.fantasia$dynamicManaBar = officialBar;
            spellStatsColumn.child(officialBar);
        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to create standard native bar, shifting to Fallback Sized-Box:", e);
            createFallbackProgressBar(spellStatsColumn);
        }
    }

    private void createFallbackProgressBar(FlowLayout spellStatsColumn) {
        FlowLayout fallbackContainer = Containers.horizontalFlow(Sizing.fill(65), Sizing.fixed(4));
        fallbackContainer.alignment(HorizontalAlignment.LEFT, VerticalAlignment.CENTER);
        fallbackContainer.positioning(Positioning.relative(50, 92));

        fantasia$dynamicManaBar = Components.box(Sizing.fill(0), Sizing.fixed(4))
                .color(Color.ofRgb(0x235aea))
                .fill(true);

        var bgBox = Components.box(Sizing.fill(100), Sizing.fixed(4))
                .color(Color.ofArgb(0x20FFFFFF))
                .fill(true);
        bgBox.zIndex(-1);

        fallbackContainer.child(fantasia$dynamicManaBar);
        fallbackContainer.child(bgBox);
        spellStatsColumn.child(fallbackContainer);
    }

    private void setupHealthProgressBar(FlowLayout spellStatsColumn) {
        try {
            ProgressBarComponent officialHealthBar = new ProgressBarComponent(Sizing.fill(65), Sizing.fixed(4), Easing.SINE, true);
            officialHealthBar.color(Color.ofRgb(0xea233a), Color.ofRgb(0xf3394f));
            officialHealthBar.backgroundColor(Color.ofArgb(0x20FFFFFF));
            officialHealthBar.positioning(Positioning.relative(50, 78));

            this.fantasia$dynamicHealthBar = officialHealthBar;
            spellStatsColumn.child(officialHealthBar);
        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to generate custom health status progress bar:", e);
        }
    }

    private void setupSpellAttributes(Player player, FlowLayout spellStatsColumn) {
        List<EntityAttributeSupplier> basicStats = new ArrayList<>();
        List<EntityAttributeSupplier> schoolStats = new ArrayList<>();

        try {
            Constructor<EntityAttributeSupplier> supplierConstructor = EntityAttributeSupplier.class.getConstructor(ResourceLocation.class);
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "max_mana")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "mana_regen")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "spell_power")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "cooldown_reduction")));

            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "fire_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "ice_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "lightning_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "holy_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blood_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "ender_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "evocation_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "nature_spell_power")));
        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to construct EntityAttributeSupplier suppliers:", e);
        }

        try {
            Constructor<AttributeListComponent> listConstructor = AttributeListComponent.class.getConstructor(String.class, Player.class, List.class);

            AttributeListComponent basicListComponent = listConstructor.newInstance("fantasia_core.ui.categories.spells_basic_stats", player, basicStats);
            basicListComponent.horizontalSizing(Sizing.fill(46));

            AttributeListComponent schoolListComponent = listConstructor.newInstance("fantasia_core.ui.categories.spells_school", player, schoolStats);
            schoolListComponent.horizontalSizing(Sizing.fill(46));

            for (AttributeListComponent list : new AttributeListComponent[]{basicListComponent, schoolListComponent}) {
                list.gap(6);
                for (var child : list.children()) {
                    if (child instanceof FlowLayout internalLayout) {
                        internalLayout.gap(6);
                        for (var row : internalLayout.children()) {
                            row.margins(Insets.vertical(0));
                        }
                    }
                }
            }

            FlowLayout spellListsContainer = Containers.horizontalFlow(Sizing.fill(100), Sizing.content());
            spellListsContainer.alignment(HorizontalAlignment.CENTER, VerticalAlignment.TOP);
            spellListsContainer.gap(6);
            spellListsContainer.padding(Insets.vertical(4));

            spellListsContainer.child(basicListComponent);
            spellListsContainer.child(schoolListComponent);

            var spellStatsScrollPane = Containers.verticalScroll(Sizing.fill(100), Sizing.fill(52), spellListsContainer);
            spellStatsScrollPane.positioning(Positioning.relative(50, 20));
            spellStatsScrollPane.scrollbarThiccness(7);
            spellStatsScrollPane.padding(Insets.right(6));

            spellStatsColumn.child(spellStatsScrollPane);

        } catch (Exception e) {
            // FantasiaCore.LOGGER.error("[FANTASIA] Failed to rearrange inner spacing rules for spell lists:", e);
        }
    }

    private void mountColumnToMenu(FlowLayout spellStatsColumn) {
        try {
            Method childMethod = this.getClass().getMethod("child", io.wispforest.owo.ui.core.Component.class);
            childMethod.invoke(this, spellStatsColumn);
        } catch (Exception e) {
            for (Method m : this.getClass().getMethods()) {
                if (m.getName().equals("child") && m.getParameterCount() == 1) {
                    try {
                        m.invoke(this, spellStatsColumn);
                    } catch (Exception ignored) {}
                    break;
                }
            }
        }
    }

    private void updateManaStats(Player player) {
        if (fantasia$dynamicManaBar != null && fantasia$dynamicManaLabel != null) {
            try {
                double manaMax = 100.0;
                var manaAttr = net.minecraft.core.registries.BuiltInRegistries.ATTRIBUTE.get(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "max_mana"));
                if (manaAttr != null) {
                    AttributeInstance instance = player.getAttribute(manaAttr);
                    if (instance != null) manaMax = instance.getValue();
                }

                double manaCurrent = io.redspace.ironsspellbooks.player.ClientMagicData.getPlayerMana();
                double manaPercent = Mth.clamp((manaCurrent / manaMax), 0.0, 1.0);

                if (fantasia$dynamicManaBar instanceof ProgressBarComponent) {
                    ((ProgressBarComponent) fantasia$dynamicManaBar).setPercentage(manaPercent);
                } else {
                    updateFallbackBarWidth(manaPercent);
                }

                String localizedManaText = I18n.get("fantasia_core.ui.labels.mana");
                String finalString = localizedManaText + " - " + String.format("%.0f", manaCurrent);
                updateLabelTextValue(fantasia$dynamicManaLabel, finalString);

            } catch (Exception ignored) {}
        }

        if (fantasia$dynamicHealthBar != null && fantasia$dynamicHealthLabel != null) {
            try {
                double currentHealth = player.getHealth();
                double maxHealth = player.getMaxHealth();
                double healthPercent = Mth.clamp(currentHealth / maxHealth, 0.0, 1.0);

                if (fantasia$dynamicHealthBar instanceof ProgressBarComponent) {
                    ((ProgressBarComponent) fantasia$dynamicHealthBar).setPercentage(healthPercent);
                }

                String localizedHealthText = I18n.get("playerex.ui.main.labels.health");
                String finalHealthString = localizedHealthText + " - " + String.format("%.1f", currentHealth);
                updateLabelTextValue(fantasia$dynamicHealthLabel, finalHealthString);

            } catch (Exception ignored) {}
        }
    }

    private void updateFallbackBarWidth(double manaPercent) {
        int finalPercentage = (int) (manaPercent * 100);
        fantasia$dynamicManaBar.horizontalSizing(Sizing.fill(Math.max(0, finalPercentage)));

        if (fantasia$dynamicManaBar.parent() != null) {
            try {
                Class<?> sizeClass = Class.forName("io.wispforest.owo.ui.core.Size");
                Constructor<?> sizeConstructor = sizeClass.getConstructor(int.class, int.class);
                Object zeroSizeInstance = sizeConstructor.newInstance(0, 0);

                Method layoutMethod = fantasia$dynamicManaBar.parent().getClass().getMethod("layout", sizeClass);
                layoutMethod.invoke(fantasia$dynamicManaBar.parent(), zeroSizeInstance);
            } catch (Exception ignored) {}
        }
    }

    private void updateLabelTextValue(LabelComponent targetLabel, String text) {
        try {
            Method textMethod = targetLabel.getClass().getMethod("text", Component.class);
            Component textComponent = Component.literal(text);
            textMethod.invoke(targetLabel, textComponent);
        } catch (Exception e) {
            try {
                Method textMethod = targetLabel.getClass().getMethod("text", String.class);
                textMethod.invoke(targetLabel, text);
            } catch (Exception ignored) {}
        }
    }
}
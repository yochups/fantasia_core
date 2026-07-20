package arcane_andre.fantasia_core.mixin.client;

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
    private ProgressBarComponent fantasia$dynamicManaBar = null;

    @Unique
    private LabelComponent fantasia$dynamicManaLabel = null;

    @Unique
    private ProgressBarComponent fantasia$dynamicHealthBar = null;

    @Unique
    private LabelComponent fantasia$dynamicHealthLabel = null;

    @Inject(method = "build", at = @At("TAIL"))
    private void fantasia$modifyExistingBuild(FlowLayout screenRoot, CallbackInfo ci) {
        try {
            Player player = Minecraft.getInstance().player;
            if (player == null) return;

            removeOriginalLayouts();
            setupCentralDivider();

            FlowLayout spellStatsColumn = Containers.verticalFlow(Sizing.fill(65), Sizing.fill(56));
            spellStatsColumn.horizontalAlignment(HorizontalAlignment.CENTER);

            LabelComponent sectionLabel = createLabelComponent(Component.literal(I18n.get("fantasia_core.ui.sections.spells_section")));
            if (sectionLabel != null) {
                sectionLabel.color(Color.ofArgb(0x32FFFFFF)).horizontalSizing(Sizing.content()).margins(Insets.bottom(16));
                spellStatsColumn.child(sectionLabel);
            }

            setupSpellAttributes(player, spellStatsColumn);
            setupHealthStatusElements(spellStatsColumn);
            setupManaStatusElements(spellStatsColumn);

            spellStatsColumn.positioning(Positioning.relative(104, 98));
            spellStatsColumn.margins(Insets.top(-4));
            mountColumnToMenu(spellStatsColumn);

            // 3. Monta a Coluna de Combate Geral (Direita) - AGORA LIMPO E ISOLADO!
            FlowLayout generalCombatStatsColumn = Containers.verticalFlow(Sizing.fill(65), Sizing.fill(36));
            generalCombatStatsColumn.horizontalAlignment(HorizontalAlignment.CENTER);
            generalCombatStatsColumn.gap(4);

            LabelComponent mainTitleLabel = createLabelComponent(Component.literal(I18n.get("fantasia_core.ui.sections.general_combat")));
            if (mainTitleLabel != null) {
                mainTitleLabel.color(Color.ofArgb(0x42FFFFFF)).horizontalSizing(Sizing.content()).margins(Insets.bottom(4));
                generalCombatStatsColumn.child(mainTitleLabel);
            }

            setupGeneralCombatAttributes(player, generalCombatStatsColumn);

            generalCombatStatsColumn.positioning(Positioning.relative(104, 0));
            mountColumnToMenu(generalCombatStatsColumn);

            // 4. Atualiza os dados na tela
            updateManaStats(player);

        } catch (Exception ignored) {}
    }

    @Inject(method = "onAttributeUpdate", at = @At("TAIL"), remap = false)
    private void triggerManaRefresh(CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null) {
            updateManaStats(player);
        }
    }

    @Unique
    private void setupCentralDivider() {
        try {
            var customDivider = Components.box(Sizing.fill(64), Sizing.fixed(2)).color(Color.ofArgb(0x32FFFFFF));
            customDivider.positioning(Positioning.relative(104, 38));
            Method childMethod = this.getClass().getMethod("child", io.wispforest.owo.ui.core.Component.class);
            childMethod.invoke(this, customDivider);
        } catch (Exception ignored) {}
    }

    @Unique
    private void setupManaStatusElements(FlowLayout spellStatsColumn) {
        fantasia$dynamicManaLabel = createLabelComponent(Component.literal(I18n.get("fantasia_core.ui.labels.mana") + " - <n/a>"));
        if (fantasia$dynamicManaLabel != null) {
            fantasia$dynamicManaLabel.color(Color.ofArgb(0x32FFFFFF)).horizontalSizing(Sizing.content()).positioning(Positioning.relative(50, 86));
            spellStatsColumn.child(fantasia$dynamicManaLabel);
        }

        try {
            ProgressBarComponent officialBar = new ProgressBarComponent(Sizing.fill(65), Sizing.fixed(4), Easing.SINE, true);
            officialBar.color(Color.ofRgb(0x235aea), Color.ofRgb(0x397bf3));
            officialBar.backgroundColor(Color.ofArgb(0x20FFFFFF));
            officialBar.positioning(Positioning.relative(50, 92));
            this.fantasia$dynamicManaBar = officialBar;
            spellStatsColumn.child(officialBar);
        } catch (Exception ignored) {}
    }

    @Unique
    private void setupHealthStatusElements(FlowLayout spellStatsColumn) {
        fantasia$dynamicHealthLabel = createLabelComponent(Component.literal(I18n.get("playerex.ui.main.labels.health") + " - <n/a>"));
        if (fantasia$dynamicHealthLabel != null) {
            fantasia$dynamicHealthLabel.color(Color.ofArgb(0x32FFFFFF)).horizontalSizing(Sizing.content()).positioning(Positioning.relative(50, 72));
            spellStatsColumn.child(fantasia$dynamicHealthLabel);
        }

        try {
            ProgressBarComponent officialHealthBar = new ProgressBarComponent(Sizing.fill(65), Sizing.fixed(4), Easing.SINE, true);
            officialHealthBar.color(Color.ofRgb(0xea233a), Color.ofRgb(0xf3394f));
            officialHealthBar.backgroundColor(Color.ofArgb(0x20FFFFFF));
            officialHealthBar.positioning(Positioning.relative(50, 78));
            this.fantasia$dynamicHealthBar = officialHealthBar;
            spellStatsColumn.child(officialHealthBar);
        } catch (Exception ignored) {}
    }

    @Unique
    private void setupSpellAttributes(Player player, FlowLayout spellStatsColumn) {
        List<EntityAttributeSupplier> basicStats = new ArrayList<>();
        List<EntityAttributeSupplier> schoolStats = new ArrayList<>();

        try {
            Constructor<EntityAttributeSupplier> supplierConstructor = EntityAttributeSupplier.class.getConstructor(ResourceLocation.class);
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "max_mana")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "mana_regen")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "spell_power")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "cooldown_reduction")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "summon_damage")));
            basicStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "casting_movespeed")));

            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "fire_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "ice_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "evocation_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "blood_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "ender_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "nature_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "lightning_spell_power")));
            schoolStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "holy_spell_power")));
        } catch (Exception ignored) {}

        buildDoubleAttributeList("fantasia_core.ui.categories.spells_basic_stats", "fantasia_core.ui.categories.spells_school", player, basicStats, schoolStats, spellStatsColumn, 52);
    }

    @Unique
    private void setupGeneralCombatAttributes(Player player, FlowLayout generalCombatStatsColumn) {
        List<EntityAttributeSupplier> offensiveStats = new ArrayList<>();
        List<EntityAttributeSupplier> defenseStats = new ArrayList<>();

        try {
            Constructor<EntityAttributeSupplier> supplierConstructor = EntityAttributeSupplier.class.getConstructor(ResourceLocation.class);
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.attack_damage")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.attack_speed")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "life_steal")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "arrow_damage")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "draw_speed")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "armor_shred")));
            offensiveStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "armor_pierce")));

            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.max_health")));
            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.withDefaultNamespace("generic.armor")));
            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "spell_resist")));
            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("combatroll", "recharge")));
            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("combatroll", "distance")));
            defenseStats.add(supplierConstructor.newInstance(ResourceLocation.fromNamespaceAndPath("attributeslib", "healing_received")));
        } catch (Exception ignored) {}

        buildDoubleAttributeList("fantasia_core.ui.categories.offensive", "fantasia_core.ui.categories.defense_and_mobility", player, offensiveStats, defenseStats, generalCombatStatsColumn, 85);
    }

    @Unique
    private void buildDoubleAttributeList(String leftKey, String rightKey, Player player, List<EntityAttributeSupplier> leftList, List<EntityAttributeSupplier> rightList, FlowLayout columnTarget, int scrollHeight) {
        try {
            Constructor<AttributeListComponent> listConstructor = AttributeListComponent.class.getConstructor(String.class, Player.class, List.class);

            AttributeListComponent leftComponent = listConstructor.newInstance(leftKey, player, leftList);
            leftComponent.horizontalSizing(Sizing.fill(46));

            AttributeListComponent rightComponent = listConstructor.newInstance(rightKey, player, rightList);
            rightComponent.horizontalSizing(Sizing.fill(46));

            for (AttributeListComponent list : new AttributeListComponent[]{leftComponent, rightComponent}) {
                list.gap(6);
                for (var child : list.children()) {
                    if (child instanceof FlowLayout internalLayout) {
                        internalLayout.gap(6);
                        for (var row : internalLayout.children()) row.margins(Insets.vertical(0));
                    }
                }
            }

            FlowLayout container = Containers.horizontalFlow(Sizing.fill(100), Sizing.content());
            container.alignment(HorizontalAlignment.CENTER, VerticalAlignment.TOP).padding(Insets.vertical(4));
            container.gap(6);
            container.child(leftComponent);
            container.child(rightComponent);

            var scrollPane = Containers.verticalScroll(Sizing.fill(100), Sizing.fill(scrollHeight), container);
            scrollPane.scrollbarThiccness(7).padding(Insets.right(6));
            if (scrollHeight == 52) scrollPane.positioning(Positioning.relative(50, 20));

            columnTarget.child(scrollPane);
        } catch (Exception ignored) {}
    }

    @Unique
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
                if (className.contains("BoxComponent") || className.equals("Box")) toRemove.add(child);
            }

            Method removeChildMethod = this.getClass().getMethod("removeChild", io.wispforest.owo.ui.core.Component.class);
            for (io.wispforest.owo.ui.core.Component target : toRemove) removeChildMethod.invoke(this, target);
        } catch (Exception ignored) {}
    }

    @Unique
    private LabelComponent createLabelComponent(Component text) {
        try {
            Constructor<LabelComponent> labelConstructor = LabelComponent.class.getDeclaredConstructor(LabelComponent.class.getDeclaredConstructors()[0].getParameterTypes()[0]);
            labelConstructor.setAccessible(true);
            return labelConstructor.newInstance(text);
        } catch (Exception e) {
            return null;
        }
    }

    @Unique
    private void mountColumnToMenu(FlowLayout column) {
        try {
            Method childMethod = this.getClass().getMethod("child", io.wispforest.owo.ui.core.Component.class);
            childMethod.invoke(this, column);
        } catch (Exception e) {
            for (Method m : this.getClass().getMethods()) {
                if (m.getName().equals("child") && m.getParameterCount() == 1) {
                    try { m.invoke(this, column); } catch (Exception ignored) {}
                    break;
                }
            }
        }
    }

    @Unique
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

                fantasia$dynamicManaBar.setPercentage(manaPercent);
                updateLabelTextValue(fantasia$dynamicManaLabel, I18n.get("fantasia_core.ui.labels.mana") + " - " + String.format("%.0f", manaCurrent));
            } catch (Exception ignored) {}
        }

        if (fantasia$dynamicHealthBar != null && fantasia$dynamicHealthLabel != null) {
            try {
                double currentHealth = player.getHealth();
                double maxHealth = player.getMaxHealth();
                fantasia$dynamicHealthBar.setPercentage(Mth.clamp(currentHealth / maxHealth, 0.0, 1.0));
                updateLabelTextValue(fantasia$dynamicHealthLabel, I18n.get("playerex.ui.main.labels.health") + " - " + String.format("%.1f", currentHealth));
            } catch (Exception ignored) {}
        }
    }

    @Unique
    private void updateLabelTextValue(LabelComponent targetLabel, String text) {
        try {
            Method textMethod = targetLabel.getClass().getMethod("text", Component.class);
            textMethod.invoke(targetLabel, Component.literal(text));
        } catch (Exception e) {
            try {
                Method textMethod = targetLabel.getClass().getMethod("text", String.class);
                textMethod.invoke(targetLabel, text);
            } catch (Exception ignored) {}
        }
    }
}
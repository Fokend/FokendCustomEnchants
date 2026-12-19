package me.fokend.customenchants;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry.EnchantmentCost;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.Tag;
import io.papermc.paper.registry.tag.TagKey;
import io.papermc.paper.tag.PostFlattenTagRegistrar;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.NotNull;

/** Registers all 13 custom enchantments and their tags natively in Paper's enchantment registry. */
@SuppressWarnings("UnstableApiUsage")
public final class CustomEnchantsBootstrap implements PluginBootstrap {
    /** Preserved registry namespace so existing enchanted items and books remain valid across updates. */
    public static final String NAMESPACE = "fuckenchantsfokend";

    public static final TypedKey<Enchantment> DRILL_KEY = enchantKey("drill");
    public static final TypedKey<Enchantment> PULL_KEY = enchantKey("pull");
    public static final TypedKey<Enchantment> JACKAL_KEY = enchantKey("jackal");
    public static final TypedKey<Enchantment> ASH_KEY = enchantKey("ash");
    public static final TypedKey<Enchantment> GRAVEDIGGER_KEY = enchantKey("gravedigger");
    public static final TypedKey<Enchantment> SHADOW_DEAL_KEY = enchantKey("shadow_deal");
    public static final TypedKey<Enchantment> ADAPTATION_KEY = enchantKey("adaptation");
    public static final TypedKey<Enchantment> RESILIENCE_KEY = enchantKey("resilience");
    public static final TypedKey<Enchantment> HEADHUNTER_KEY = enchantKey("headhunter");
    public static final TypedKey<Enchantment> DUELIST_KEY = enchantKey("duelist");
    public static final TypedKey<Enchantment> BRACING_KEY = enchantKey("bracing");
    public static final TypedKey<Enchantment> GRAVITY_LEAP_KEY = enchantKey("gravity_leap");
    public static final TypedKey<Enchantment> EFFECT_SCANNER_KEY = enchantKey("effect_scanner");

    public static final TagKey<Enchantment> EXCLUSIVE_DRILL_GRAVEDIGGER =
            EnchantmentTagKeys.create(Key.key(NAMESPACE, "exclusive_set/drill_gravedigger"));

    private static TypedKey<Enchantment> enchantKey(String id) {
        return TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, id));
    }

    @Override
    public void bootstrap(@NotNull BootstrapContext context) {
        context.getLifecycleManager().registerEventHandler(RegistryEvents.ENCHANTMENT.compose(), event -> {
            RegistryKeySet<ItemType> drillItems = RegistrySet.keySet(
                    RegistryKey.ITEM,
                    ItemTypeKeys.WOODEN_PICKAXE,
                    ItemTypeKeys.STONE_PICKAXE,
                    ItemTypeKeys.COPPER_PICKAXE,
                    ItemTypeKeys.IRON_PICKAXE,
                    ItemTypeKeys.GOLDEN_PICKAXE,
                    ItemTypeKeys.DIAMOND_PICKAXE,
                    ItemTypeKeys.NETHERITE_PICKAXE,
                    ItemTypeKeys.WOODEN_SHOVEL,
                    ItemTypeKeys.STONE_SHOVEL,
                    ItemTypeKeys.COPPER_SHOVEL,
                    ItemTypeKeys.IRON_SHOVEL,
                    ItemTypeKeys.GOLDEN_SHOVEL,
                    ItemTypeKeys.DIAMOND_SHOVEL,
                    ItemTypeKeys.NETHERITE_SHOVEL);

            RegistryKeySet<ItemType> pullItems = RegistrySet.keySet(
                    RegistryKey.ITEM,
                    ItemTypeKeys.WOODEN_SWORD,
                    ItemTypeKeys.STONE_SWORD,
                    ItemTypeKeys.COPPER_SWORD,
                    ItemTypeKeys.IRON_SWORD,
                    ItemTypeKeys.GOLDEN_SWORD,
                    ItemTypeKeys.DIAMOND_SWORD,
                    ItemTypeKeys.NETHERITE_SWORD,
                    ItemTypeKeys.WOODEN_AXE,
                    ItemTypeKeys.STONE_AXE,
                    ItemTypeKeys.COPPER_AXE,
                    ItemTypeKeys.IRON_AXE,
                    ItemTypeKeys.GOLDEN_AXE,
                    ItemTypeKeys.DIAMOND_AXE,
                    ItemTypeKeys.NETHERITE_AXE,
                    ItemTypeKeys.TRIDENT);

            Tag<Enchantment> drillGravediggerExclusive = event.getOrCreateTag(EXCLUSIVE_DRILL_GRAVEDIGGER);
            var armorTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_ARMOR);
            var chestTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR);
            var legsTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR);
            var feetTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR);
            var headTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR);
            var shovelTag = event.getOrCreateTag(ItemTypeTagKeys.SHOVELS);
            var bowTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW);
            var weaponTag = event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_WEAPON);

            event.registry().register(DRILL_KEY, b -> b
                    .description(Component.text("Бур"))
                    .supportedItems(drillItems).primaryItems(drillItems)
                    .weight(2).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.MAINHAND)
                    .exclusiveWith(drillGravediggerExclusive));

            event.registry().register(PULL_KEY, b -> b
                    .description(Component.text("Притяжение"))
                    .supportedItems(pullItems).primaryItems(pullItems)
                    .weight(5).maxLevel(2)
                    .minimumCost(EnchantmentCost.of(10, 12)).maximumCost(EnchantmentCost.of(35, 12))
                    .anvilCost(2).activeSlots(EquipmentSlotGroup.MAINHAND));

            event.registry().register(JACKAL_KEY, b -> b
                    .description(Component.text("Шакал"))
                    .supportedItems(armorTag).primaryItems(armorTag)
                    .weight(5).maxLevel(5)
                    .minimumCost(EnchantmentCost.of(5, 8)).maximumCost(EnchantmentCost.of(25, 8))
                    .anvilCost(2).activeSlots(EquipmentSlotGroup.ARMOR));

            event.registry().register(ASH_KEY, b -> b
                    .description(Component.text("Пепел"))
                    .supportedItems(chestTag).primaryItems(chestTag)
                    .weight(1).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(25, 0)).maximumCost(EnchantmentCost.of(75, 0))
                    .anvilCost(8).activeSlots(EquipmentSlotGroup.CHEST));

            event.registry().register(GRAVEDIGGER_KEY, b -> b
                    .description(Component.text("Могильщик"))
                    .supportedItems(shovelTag).primaryItems(shovelTag)
                    .weight(4).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.MAINHAND)
                    .exclusiveWith(drillGravediggerExclusive));

            event.registry().register(SHADOW_DEAL_KEY, b -> b
                    .description(Component.text("Теневая Сделка"))
                    .supportedItems(bowTag).primaryItems(bowTag)
                    .weight(2).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(20, 0)).maximumCost(EnchantmentCost.of(70, 0))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.MAINHAND, EquipmentSlotGroup.OFFHAND));

            event.registry().register(ADAPTATION_KEY, b -> b
                    .description(Component.text("Адаптация"))
                    .supportedItems(chestTag).primaryItems(chestTag)
                    .weight(3).maxLevel(2)
                    .minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.CHEST));

            event.registry().register(RESILIENCE_KEY, b -> b
                    .description(Component.text("Стойкость"))
                    .supportedItems(chestTag).primaryItems(chestTag)
                    .weight(3).maxLevel(2)
                    .minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.CHEST));

            event.registry().register(HEADHUNTER_KEY, b -> b
                    .description(Component.text("Охотник за головами"))
                    .supportedItems(bowTag).primaryItems(bowTag)
                    .weight(2).maxLevel(3)
                    .minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.MAINHAND, EquipmentSlotGroup.OFFHAND));

            event.registry().register(DUELIST_KEY, b -> b
                    .description(Component.text("Дуэлянт"))
                    .supportedItems(weaponTag).primaryItems(weaponTag)
                    .weight(3).maxLevel(2)
                    .minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.MAINHAND));

            event.registry().register(BRACING_KEY, b -> b
                    .description(Component.text("Устойчивость"))
                    .supportedItems(legsTag).primaryItems(legsTag)
                    .weight(3).maxLevel(2)
                    .minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.LEGS));

            event.registry().register(GRAVITY_LEAP_KEY, b -> b
                    .description(Component.text("Гравитационный прыжок"))
                    .supportedItems(feetTag).primaryItems(feetTag)
                    .weight(2).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(20, 0)).maximumCost(EnchantmentCost.of(70, 0))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.FEET));

            event.registry().register(EFFECT_SCANNER_KEY, b -> b
                    .description(Component.text("Сканер Эффектов"))
                    .supportedItems(headTag).primaryItems(headTag)
                    .weight(2).maxLevel(1)
                    .minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0))
                    .anvilCost(4).activeSlots(EquipmentSlotGroup.HEAD));
        });

        context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), event -> {
            PostFlattenTagRegistrar<Enchantment> registrar = event.registrar();
            List<TypedKey<Enchantment>> allCustom = List.of(
                    DRILL_KEY, PULL_KEY, JACKAL_KEY, ASH_KEY, GRAVEDIGGER_KEY,
                    SHADOW_DEAL_KEY, ADAPTATION_KEY, RESILIENCE_KEY, HEADHUNTER_KEY,
                    DUELIST_KEY, BRACING_KEY, GRAVITY_LEAP_KEY, EFFECT_SCANNER_KEY);

            // High-tier enchants are excluded from enchanting tables, villager trades, and standard random loot.
            List<TypedKey<Enchantment>> highTier = List.of(ADAPTATION_KEY, GRAVEDIGGER_KEY, GRAVITY_LEAP_KEY);
            List<TypedKey<Enchantment>> standardCustom = allCustom.stream()
                    .filter(k -> !highTier.contains(k))
                    .toList();

            registrar.addToTag(EXCLUSIVE_DRILL_GRAVEDIGGER, List.of(DRILL_KEY, GRAVEDIGGER_KEY));
            registrar.addToTag(EnchantmentTagKeys.NON_TREASURE, standardCustom);
            registrar.addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE, standardCustom);
            registrar.addToTag(EnchantmentTagKeys.TRADEABLE, standardCustom);
            registrar.addToTag(EnchantmentTagKeys.ON_RANDOM_LOOT, standardCustom);
            registrar.addToTag(EnchantmentTagKeys.TREASURE, highTier);
            registrar.addToTag(EnchantmentTagKeys.TOOLTIP_ORDER, allCustom);
        });
    }
}

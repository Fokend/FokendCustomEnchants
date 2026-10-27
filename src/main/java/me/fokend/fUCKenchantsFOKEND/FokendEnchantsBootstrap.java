package me.fokend.fUCKenchantsFOKEND;

import io.papermc.paper.plugin.bootstrap.BootstrapContext;
import io.papermc.paper.plugin.bootstrap.PluginBootstrap;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import io.papermc.paper.registry.RegistryKey;
import io.papermc.paper.registry.TypedKey;
import io.papermc.paper.registry.data.EnchantmentRegistryEntry;
import io.papermc.paper.registry.event.RegistryEvents;
import io.papermc.paper.registry.keys.ItemTypeKeys;
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys;
import io.papermc.paper.registry.keys.tags.ItemTypeTagKeys;
import io.papermc.paper.registry.set.RegistryKeySet;
import io.papermc.paper.registry.set.RegistrySet;
import io.papermc.paper.registry.tag.TagKey;
import java.util.List;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemType;
import org.jetbrains.annotations.NotNull;

public final class FokendEnchantsBootstrap implements PluginBootstrap {

    public static final String NAMESPACE = "fuckenchantsfokend";

    public static final TypedKey<Enchantment> DRILL_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "drill"));
    public static final TypedKey<Enchantment> PULL_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "pull"));
    public static final TypedKey<Enchantment> JACKAL_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "jackal"));
    public static final TypedKey<Enchantment> ASH_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "ash"));
    public static final TypedKey<Enchantment> GRAVEDIGGER_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "gravedigger"));
    public static final TypedKey<Enchantment> SHADOW_DEAL_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "shadow_deal"));
    public static final TypedKey<Enchantment> ADAPTATION_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "adaptation"));
    public static final TypedKey<Enchantment> RESILIENCE_KEY =
            TypedKey.create(RegistryKey.ENCHANTMENT, Key.key(NAMESPACE, "resilience"));

    public static final TagKey<Enchantment> EXCLUSIVE_DRILL_GRAVEDIGGER =
            EnchantmentTagKeys.create(Key.key(NAMESPACE, "exclusive_set/drill_gravedigger"));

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
                    ItemTypeKeys.NETHERITE_SHOVEL
            );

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
                    ItemTypeKeys.TRIDENT
            );

            RegistryKeySet<Enchantment> drillGravediggerExclusive =
                    event.getOrCreateTag(EXCLUSIVE_DRILL_GRAVEDIGGER);

            event.registry().register(DRILL_KEY, b -> b
                    .description(Component.text("Бур"))
                    .supportedItems(drillItems)
                    .primaryItems(drillItems)
                    .weight(2)
                    .maxLevel(1)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                    .anvilCost(4)
                    .activeSlots(EquipmentSlotGroup.MAINHAND)
                    .exclusiveWith(drillGravediggerExclusive)
            );

            event.registry().register(PULL_KEY, b -> b
                    .description(Component.text("Притяжение"))
                    .supportedItems(pullItems)
                    .primaryItems(pullItems)
                    .weight(5)
                    .maxLevel(2)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(10, 12))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(35, 12))
                    .anvilCost(2)
                    .activeSlots(EquipmentSlotGroup.MAINHAND)
            );

            event.registry().register(JACKAL_KEY, b -> b
                    .description(Component.text("Шакал"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_ARMOR))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_ARMOR))
                    .weight(5)
                    .maxLevel(5)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(5, 8))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(25, 8))
                    .anvilCost(2)
                    .activeSlots(EquipmentSlotGroup.ARMOR)
            );

            event.registry().register(ASH_KEY, b -> b
                    .description(Component.text("Пепел"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .weight(1)
                    .maxLevel(1)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(25, 0))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(75, 0))
                    .anvilCost(8)
                    .activeSlots(EquipmentSlotGroup.CHEST)
            );

            event.registry().register(GRAVEDIGGER_KEY, b -> b
                    .description(Component.text("Могильщик"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.SHOVELS))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.SHOVELS))
                    .weight(4)
                    .maxLevel(1)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 0))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(65, 0))
                    .anvilCost(4)
                    .activeSlots(EquipmentSlotGroup.MAINHAND)
                    .exclusiveWith(drillGravediggerExclusive)
            );

            event.registry().register(SHADOW_DEAL_KEY, b -> b
                    .description(Component.text("Теневая Сделка"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW))
                    .weight(2)
                    .maxLevel(1)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(20, 0))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(70, 0))
                    .anvilCost(4)
                    .activeSlots(EquipmentSlotGroup.MAINHAND, EquipmentSlotGroup.OFFHAND)
            );

            event.registry().register(ADAPTATION_KEY, b -> b
                    .description(Component.text("Адаптация"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .weight(3)
                    .maxLevel(2)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 10))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(50, 10))
                    .anvilCost(4)
                    .activeSlots(EquipmentSlotGroup.CHEST)
            );

            event.registry().register(RESILIENCE_KEY, b -> b
                    .description(Component.text("Стойкость"))
                    .supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR))
                    .weight(3)
                    .maxLevel(2)
                    .minimumCost(EnchantmentRegistryEntry.EnchantmentCost.of(15, 10))
                    .maximumCost(EnchantmentRegistryEntry.EnchantmentCost.of(50, 10))
                    .anvilCost(4)
                    .activeSlots(EquipmentSlotGroup.CHEST)
            );
        });

        context.getLifecycleManager().registerEventHandler(
                LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT),
                event -> {
                    var registrar = event.registrar();
                    List<TypedKey<Enchantment>> allCustom = List.of(
                            DRILL_KEY,
                            PULL_KEY,
                            JACKAL_KEY,
                            ASH_KEY,
                            GRAVEDIGGER_KEY,
                            SHADOW_DEAL_KEY,
                            ADAPTATION_KEY,
                            RESILIENCE_KEY
                    );
                    registrar.addToTag(EXCLUSIVE_DRILL_GRAVEDIGGER, List.of(DRILL_KEY, GRAVEDIGGER_KEY));
                    registrar.addToTag(EnchantmentTagKeys.NON_TREASURE, allCustom);
                    registrar.addToTag(EnchantmentTagKeys.IN_ENCHANTING_TABLE, allCustom);
                    registrar.addToTag(EnchantmentTagKeys.TOOLTIP_ORDER, allCustom);
                    registrar.addToTag(EnchantmentTagKeys.TRADEABLE, allCustom);
                    registrar.addToTag(EnchantmentTagKeys.ON_RANDOM_LOOT, allCustom);
                }
        );
    }
}

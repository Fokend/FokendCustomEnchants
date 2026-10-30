package me.fokend.fUCKenchantsFOKEND;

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
import org.jetbrains.annotations.NotNull;

public final class FokendEnchantsBootstrap implements PluginBootstrap {
   public static final String NAMESPACE = "fuckenchantsfokend";
   public static final TypedKey<Enchantment> DRILL_KEY;
   public static final TypedKey<Enchantment> PULL_KEY;
   public static final TypedKey<Enchantment> JACKAL_KEY;
   public static final TypedKey<Enchantment> ASH_KEY;
   public static final TypedKey<Enchantment> GRAVEDIGGER_KEY;
   public static final TypedKey<Enchantment> SHADOW_DEAL_KEY;
   public static final TypedKey<Enchantment> ADAPTATION_KEY;
   public static final TypedKey<Enchantment> RESILIENCE_KEY;
   public static final TypedKey<Enchantment> HEADHUNTER_KEY;
   public static final TypedKey<Enchantment> DUELIST_KEY;
   public static final TypedKey<Enchantment> BRACING_KEY;
   public static final TypedKey<Enchantment> GRAVITY_LEAP_KEY;
   public static final TypedKey<Enchantment> EFFECT_SCANNER_KEY;
   public static final TagKey<Enchantment> EXCLUSIVE_DRILL_GRAVEDIGGER;

   public void bootstrap(@NotNull BootstrapContext context) {
      context.getLifecycleManager().registerEventHandler(RegistryEvents.ENCHANTMENT.compose(), (event) -> {
         RegistryKeySet drillItems = RegistrySet.keySet(RegistryKey.ITEM, new TypedKey[]{ItemTypeKeys.WOODEN_PICKAXE, ItemTypeKeys.STONE_PICKAXE, ItemTypeKeys.COPPER_PICKAXE, ItemTypeKeys.IRON_PICKAXE, ItemTypeKeys.GOLDEN_PICKAXE, ItemTypeKeys.DIAMOND_PICKAXE, ItemTypeKeys.NETHERITE_PICKAXE, ItemTypeKeys.WOODEN_SHOVEL, ItemTypeKeys.STONE_SHOVEL, ItemTypeKeys.COPPER_SHOVEL, ItemTypeKeys.IRON_SHOVEL, ItemTypeKeys.GOLDEN_SHOVEL, ItemTypeKeys.DIAMOND_SHOVEL, ItemTypeKeys.NETHERITE_SHOVEL});
         RegistryKeySet pullItems = RegistrySet.keySet(RegistryKey.ITEM, new TypedKey[]{ItemTypeKeys.WOODEN_SWORD, ItemTypeKeys.STONE_SWORD, ItemTypeKeys.COPPER_SWORD, ItemTypeKeys.IRON_SWORD, ItemTypeKeys.GOLDEN_SWORD, ItemTypeKeys.DIAMOND_SWORD, ItemTypeKeys.NETHERITE_SWORD, ItemTypeKeys.WOODEN_AXE, ItemTypeKeys.STONE_AXE, ItemTypeKeys.COPPER_AXE, ItemTypeKeys.IRON_AXE, ItemTypeKeys.GOLDEN_AXE, ItemTypeKeys.DIAMOND_AXE, ItemTypeKeys.NETHERITE_AXE, ItemTypeKeys.TRIDENT});
         Tag<Enchantment> drillGravediggerExclusive = event.getOrCreateTag(EXCLUSIVE_DRILL_GRAVEDIGGER);
         event.registry().register(DRILL_KEY, (b) -> b.description(Component.text("Бур")).supportedItems(drillItems).primaryItems(drillItems).weight(2).maxLevel(1).minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND}).exclusiveWith(drillGravediggerExclusive));
         event.registry().register(PULL_KEY, (b) -> b.description(Component.text("Притяжение")).supportedItems(pullItems).primaryItems(pullItems).weight(5).maxLevel(2).minimumCost(EnchantmentCost.of(10, 12)).maximumCost(EnchantmentCost.of(35, 12)).anvilCost(2).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND}));
         event.registry().register(JACKAL_KEY, (b) -> b.description(Component.text("Шакал")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_ARMOR)).weight(5).maxLevel(5).minimumCost(EnchantmentCost.of(5, 8)).maximumCost(EnchantmentCost.of(25, 8)).anvilCost(2).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.ARMOR}));
         event.registry().register(ASH_KEY, (b) -> b.description(Component.text("Пепел")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).weight(1).maxLevel(1).minimumCost(EnchantmentCost.of(25, 0)).maximumCost(EnchantmentCost.of(75, 0)).anvilCost(8).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.CHEST}));
         event.registry().register(GRAVEDIGGER_KEY, (b) -> b.description(Component.text("Могильщик")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.SHOVELS)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.SHOVELS)).weight(4).maxLevel(1).minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND}).exclusiveWith(drillGravediggerExclusive));
         event.registry().register(SHADOW_DEAL_KEY, (b) -> b.description(Component.text("Теневая Сделка")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW)).weight(2).maxLevel(1).minimumCost(EnchantmentCost.of(20, 0)).maximumCost(EnchantmentCost.of(70, 0)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND, EquipmentSlotGroup.OFFHAND}));
         event.registry().register(ADAPTATION_KEY, (b) -> b.description(Component.text("Адаптация")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).weight(3).maxLevel(2).minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.CHEST}));
         event.registry().register(RESILIENCE_KEY, (b) -> b.description(Component.text("Стойкость")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_CHEST_ARMOR)).weight(3).maxLevel(2).minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.CHEST}));
         event.registry().register(HEADHUNTER_KEY, (b) -> b.description(Component.text("Охотник за головами")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_BOW)).weight(2).maxLevel(3).minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND, EquipmentSlotGroup.OFFHAND}));
         event.registry().register(DUELIST_KEY, (b) -> b.description(Component.text("Дуэлянт")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_WEAPON)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_WEAPON)).weight(3).maxLevel(2).minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.MAINHAND}));
         event.registry().register(BRACING_KEY, (b) -> b.description(Component.text("Устойчивость")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_LEG_ARMOR)).weight(3).maxLevel(2).minimumCost(EnchantmentCost.of(15, 10)).maximumCost(EnchantmentCost.of(50, 10)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.LEGS}));
         event.registry().register(GRAVITY_LEAP_KEY, (b) -> b.description(Component.text("Гравитационный прыжок")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_FOOT_ARMOR)).weight(2).maxLevel(1).minimumCost(EnchantmentCost.of(20, 0)).maximumCost(EnchantmentCost.of(70, 0)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.FEET}));
         event.registry().register(EFFECT_SCANNER_KEY, (b) -> b.description(Component.text("Сканер Эффектов")).supportedItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR)).primaryItems(event.getOrCreateTag(ItemTypeTagKeys.ENCHANTABLE_HEAD_ARMOR)).weight(2).maxLevel(1).minimumCost(EnchantmentCost.of(15, 0)).maximumCost(EnchantmentCost.of(65, 0)).anvilCost(4).activeSlots(new EquipmentSlotGroup[]{EquipmentSlotGroup.HEAD}));
      });
      context.getLifecycleManager().registerEventHandler(LifecycleEvents.TAGS.postFlatten(RegistryKey.ENCHANTMENT), (event) -> {
         PostFlattenTagRegistrar<Enchantment> registrar = (PostFlattenTagRegistrar)event.registrar();
         List<TypedKey<Enchantment>> allCustom = List.of(DRILL_KEY, PULL_KEY, JACKAL_KEY, ASH_KEY, GRAVEDIGGER_KEY, SHADOW_DEAL_KEY, ADAPTATION_KEY, RESILIENCE_KEY, HEADHUNTER_KEY, DUELIST_KEY, BRACING_KEY, GRAVITY_LEAP_KEY, EFFECT_SCANNER_KEY);
         
         // High-tier enchants: cannot be rolled in enchanting table, traded by villagers, or found in basic random loot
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

   static {
      DRILL_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "drill"));
      PULL_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "pull"));
      JACKAL_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "jackal"));
      ASH_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "ash"));
      GRAVEDIGGER_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "gravedigger"));
      SHADOW_DEAL_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "shadow_deal"));
      ADAPTATION_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "adaptation"));
      RESILIENCE_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "resilience"));
      HEADHUNTER_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "headhunter"));
      DUELIST_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "duelist"));
      BRACING_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "bracing"));
      GRAVITY_LEAP_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "gravity_leap"));
      EFFECT_SCANNER_KEY = TypedKey.create(RegistryKey.ENCHANTMENT, Key.key("fuckenchantsfokend", "effect_scanner"));
      EXCLUSIVE_DRILL_GRAVEDIGGER = EnchantmentTagKeys.create(Key.key("fuckenchantsfokend", "exclusive_set/drill_gravedigger"));
   }
}

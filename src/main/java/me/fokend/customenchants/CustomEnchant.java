package me.fokend.customenchants;

import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

// список всех чар. 13 штук, число само так вышло
public enum CustomEnchant {
    DRILL("Бур", 1),
    PULL("Притяжение", 2),
    JACKAL("Шакал", 5),
    ASH("Пепел", 1),
    GRAVEDIGGER("Могильщик", 1),
    SHADOW_DEAL("Теневая Сделка", 1),
    ADAPTATION("Адаптация", 2),
    RESILIENCE("Стойкость", 2),
    HEADHUNTER("Охотник за головами", 3),
    DUELIST("Дуэлянт", 2),
    BRACING("Устойчивость", 2),
    GRAVITY_LEAP("Гравитационный прыжок", 1),
    EFFECT_SCANNER("Сканер Эффектов", 1);

    private final String displayName;
    private final int maxLevel;

    CustomEnchant(String displayName, int maxLevel) {
        this.displayName = displayName;
        this.maxLevel = maxLevel;
    }

    public NamespacedKey key() {
        return new NamespacedKey(CustomEnchantsBootstrap.NAMESPACE, this.name().toLowerCase(Locale.ROOT));
    }

    public Enchantment getEnchantment() {
        return RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(this.key());
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public int getMaxLevel() {
        return this.maxLevel;
    }

    public boolean conflictsWith(CustomEnchant other) {
        if (other == null) {
            return false;
        }
        if (this == other) {
            return true;
        }
        return (this == DRILL && other == GRAVEDIGGER) || (this == GRAVEDIGGER && other == DRILL);
    }

    public boolean isApplicable(Material material) {
        if (material == null) {
            return false;
        }
        String name = material.name();
        return switch (this) {
            case DRILL -> name.endsWith("_PICKAXE") || name.endsWith("_SHOVEL");
            case PULL -> !name.equals("MACE") && (name.endsWith("_SWORD") || name.endsWith("_AXE") || material == Material.TRIDENT);
            case JACKAL -> name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
            case ASH, ADAPTATION, RESILIENCE -> name.endsWith("_CHESTPLATE");
            case GRAVEDIGGER -> name.endsWith("_SHOVEL");
            case SHADOW_DEAL, HEADHUNTER -> material == Material.BOW || name.endsWith("_BOW");
            case DUELIST -> name.endsWith("_SWORD");
            case BRACING -> name.endsWith("_LEGGINGS");
            case GRAVITY_LEAP -> name.endsWith("_BOOTS");
            case EFFECT_SCANNER -> name.endsWith("_HELMET");
        };
    }

    public int getLevel(ItemStack item) {
        if (item == null || item.getType().isAir()) {
            return 0;
        }
        Enchantment ench = this.getEnchantment();
        if (ench != null) {
            int direct = item.getEnchantmentLevel(ench);
            if (direct > 0) {
                return Math.min(this.maxLevel, direct);
            }
            if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()
                    && item.getItemMeta() instanceof EnchantmentStorageMeta esm) {
                int stored = esm.getStoredEnchantLevel(ench);
                if (stored > 0) {
                    return Math.min(this.maxLevel, stored);
                }
            }
        }
        if (!item.hasItemMeta()) {
            return 0;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return 0;
        }
        Integer legacyLevel = meta.getPersistentDataContainer().get(this.key(), PersistentDataType.INTEGER);
        return legacyLevel != null && legacyLevel > 0 ? Math.min(this.maxLevel, legacyLevel) : 0;
    }

    public void apply(ItemStack item, int level) {
        if (item == null || item.getType().isAir() || level <= 0) {
            return;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return;
        }
        int clamped = Math.min(level, this.maxLevel);
        Enchantment ench = this.getEnchantment();
        meta.getPersistentDataContainer().remove(this.key());
        this.removeLegacyLore(meta);

        if (ench != null) {
            if (meta instanceof EnchantmentStorageMeta esm) {
                esm.addStoredEnchant(ench, clamped, true);
            } else {
                meta.addEnchant(ench, clamped, true);
            }
            if (meta.hasEnchantmentGlintOverride() && !hasAnyLegacyPdc(meta)) {
                meta.setEnchantmentGlintOverride(null);
            }
        } else {
            meta.getPersistentDataContainer().set(this.key(), PersistentDataType.INTEGER, clamped);
            meta.setEnchantmentGlintOverride(true);
            List<Component> lore = meta.hasLore() && meta.lore() != null
                    ? new ArrayList<>(meta.lore())
                    : new ArrayList<>();
            String label = this.maxLevel == 1 ? this.displayName : this.displayName + " " + romanOf(clamped);
            Component enchantLine = Component.text(label, NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false);
            lore.add(0, enchantLine);
            meta.lore(lore);
        }
        item.setItemMeta(meta);
    }

    public boolean remove(ItemMeta meta) {
        if (meta == null) {
            return false;
        }
        boolean changed = false;
        Enchantment ench = this.getEnchantment();
        if (ench != null) {
            if (meta instanceof EnchantmentStorageMeta esm && esm.hasStoredEnchant(ench) && esm.removeStoredEnchant(ench)) {
                changed = true;
            }
            if (meta.hasEnchant(ench) && meta.removeEnchant(ench)) {
                changed = true;
            }
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        if (pdc.has(this.key(), PersistentDataType.INTEGER)) {
            pdc.remove(this.key());
            changed = true;
        }
        if (this.removeLegacyLore(meta)) {
            changed = true;
        }
        return changed;
    }

    // вычищаем старые надписи, которые я сам же и налепил
    private boolean removeLegacyLore(ItemMeta meta) {
        if (!meta.hasLore() || meta.lore() == null) {
            return false;
        }
        List<Component> lore = new ArrayList<>(meta.lore());
        Pattern pattern = Pattern.compile("^" + Pattern.quote(this.displayName) + "(?:\\s+[IVX]+)?$");
        boolean removed = lore.removeIf(line ->
                pattern.matcher(PlainTextComponentSerializer.plainText().serialize(line).trim()).matches());
        if (removed) {
            meta.lore(lore.isEmpty() ? null : lore);
        }
        return removed;
    }

    public static boolean hasAnyLegacyPdc(ItemMeta meta) {
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        for (CustomEnchant ce : values()) {
            if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
                return true;
            }
        }
        return false;
    }

    public static boolean hasConflicting(ItemStack item, CustomEnchant candidate) {
        if (item == null || item.getType().isAir()) {
            return false;
        }
        for (CustomEnchant other : values()) {
            if (other != candidate && candidate.conflictsWith(other) && other.getLevel(item) > 0) {
                return true;
            }
        }
        return false;
    }

    public static CustomEnchant parse(String name) {
        if (name == null) {
            return null;
        }
        try {
            return valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    public static ItemStack createEnchantedBook(CustomEnchant enchant, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        enchant.apply(book, level);
        return book;
    }

    // римские цифры. в школе говорили не пригодится
    public static String romanOf(int level) {
        return switch (level) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            case 4 -> "IV";
            case 5 -> "V";
            default -> String.valueOf(level);
        };
    }
}

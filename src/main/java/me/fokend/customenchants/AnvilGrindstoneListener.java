package me.fokend.customenchants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

// снова наковальня. за что
final class AnvilGrindstoneListener implements Listener {
    private final FokendCustomEnchants plugin;

    AnvilGrindstoneListener(FokendCustomEnchants plugin) {
        this.plugin = plugin;
    }

    void migratePlayerInventory(Player player) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item != null && !item.getType().isAir() && migrateLegacyItem(item)) {
                inv.setItem(i, item);
            }
        }
    }

    boolean migrateLegacyItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null || !CustomEnchant.hasAnyLegacyPdc(meta)) {
            return false;
        }
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        Map<CustomEnchant, Integer> legacyLevels = new HashMap<>();
        for (CustomEnchant ce : CustomEnchant.values()) {
            Integer lvl = pdc.get(ce.key(), PersistentDataType.INTEGER);
            if (lvl != null && lvl > 0) {
                legacyLevels.put(ce, Math.min(lvl, ce.getMaxLevel()));
            }
        }
        if (legacyLevels.containsKey(CustomEnchant.DRILL) && legacyLevels.containsKey(CustomEnchant.GRAVEDIGGER)) {
            legacyLevels.remove(CustomEnchant.GRAVEDIGGER);
        }
        for (Map.Entry<CustomEnchant, Integer> entry : legacyLevels.entrySet()) {
            entry.getKey().apply(item, entry.getValue());
        }
        if (legacyLevels.containsKey(CustomEnchant.DRILL)) {
            ItemMeta updated = item.getItemMeta();
            if (updated != null && CustomEnchant.GRAVEDIGGER.remove(updated)) {
                item.setItemMeta(updated);
            }
        }
        return true;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        if (this.plugin.isAshActive(event.getEnchanter())) {
            event.setCancelled(true);
            return;
        }
        ItemStack item = event.getItem();
        if (item.getType().isAir()) {
            return;
        }

        Map<Enchantment, Integer> toAdd = event.getEnchantsToAdd();
        Enchantment drillEnch = CustomEnchant.DRILL.getEnchantment();
        Enchantment gravediggerEnch = CustomEnchant.GRAVEDIGGER.getEnchantment();
        if (drillEnch != null && gravediggerEnch != null
                && toAdd.containsKey(drillEnch) && toAdd.containsKey(gravediggerEnch)) {
            toAdd.remove(gravediggerEnch);
        }

        for (CustomEnchant ce : CustomEnchant.values()) {
            Enchantment ench = ce.getEnchantment();
            if (ench != null && toAdd.containsKey(ench)) {
                return;
            }
        }

        int cost = event.getExpLevelCost();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        Material type = item.getType();
        boolean isBook = type == Material.BOOK;

        record Candidate(CustomEnchant enchant, int level) {
        }

        List<Candidate> rolled = new ArrayList<>();
        if ((CustomEnchant.DRILL.isApplicable(type) || isBook) && rnd.nextDouble() < cost / 100.0) {
            rolled.add(new Candidate(CustomEnchant.DRILL, 1));
        }
        if ((CustomEnchant.PULL.isApplicable(type) || isBook) && rnd.nextDouble() < cost / 90.0) {
            int lvl = cost >= 25 && rnd.nextDouble() < 0.35 ? 2 : 1;
            rolled.add(new Candidate(CustomEnchant.PULL, lvl));
        }
        if ((CustomEnchant.JACKAL.isApplicable(type) || isBook) && rnd.nextDouble() < cost / 80.0) {
            int lvl;
            if (cost >= 30 && rnd.nextDouble() < 0.25) {
                lvl = 3;
            } else if (cost >= 20 && rnd.nextDouble() < 0.45) {
                lvl = 2;
            } else {
                lvl = 1;
            }
            rolled.add(new Candidate(CustomEnchant.JACKAL, lvl));
        }
        if ((CustomEnchant.ASH.isApplicable(type) || isBook) && rnd.nextDouble() < cost / 150.0) {
            rolled.add(new Candidate(CustomEnchant.ASH, 1));
        }
        if ((CustomEnchant.SHADOW_DEAL.isApplicable(type) || isBook) && rnd.nextDouble() < cost / 140.0) {
            rolled.add(new Candidate(CustomEnchant.SHADOW_DEAL, 1));
        }

        if (rolled.isEmpty()) {
            return;
        }
        Candidate chosen = rolled.get(rnd.nextInt(rolled.size()));
        Enchantment chosenBukkit = chosen.enchant().getEnchantment();
        if (chosenBukkit != null) {
            for (Enchantment existing : toAdd.keySet()) {
                if (chosenBukkit.conflictsWith(existing)) {
                    return;
                }
            }
            toAdd.put(chosenBukkit, chosen.level());
        } else {
            chosen.enchant().apply(item, chosen.level());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);
        if (first == null || first.getType().isAir() || first.getAmount() > 1
                || second == null || second.getType().isAir()) {
            return;
        }

        migrateLegacyItem(first);
        migrateLegacyItem(second);

        boolean leftBook = first.getType() == Material.ENCHANTED_BOOK;
        boolean rightBook = second.getType() == Material.ENCHANTED_BOOK;
        boolean sameItems = !leftBook && !rightBook && first.getType() == second.getType();
        if ((leftBook && !rightBook) || (!rightBook && !sameItems)) {
            return;
        }

        ItemMeta firstMeta = first.getItemMeta();
        ItemMeta secondMeta = second.getItemMeta();
        if (firstMeta == null || secondMeta == null) {
            return;
        }

        ItemStack vanillaResult = event.getResult();
        boolean hasVanillaResult = vanillaResult != null && !vanillaResult.getType().isAir();
        ItemStack result = hasVanillaResult ? vanillaResult.clone() : first.clone();
        int fallbackCost = 0;

        if (!hasVanillaResult) {
            ItemMeta resultMeta = result.getItemMeta();
            if (resultMeta == null) {
                return;
            }
            String renameText = event.getView().getRenameText();
            if (renameText != null && !renameText.isBlank()) {
                String currentPlain = resultMeta.hasDisplayName() && resultMeta.displayName() != null
                        ? PlainTextComponentSerializer.plainText().serialize(resultMeta.displayName())
                        : "";
                if (!renameText.equals(currentPlain)) {
                    resultMeta.displayName(Component.text(renameText));
                    fallbackCost++;
                }
            }

            Map<Enchantment, Integer> sourceVanilla = secondMeta instanceof EnchantmentStorageMeta esm
                    ? new HashMap<>(esm.getStoredEnchants())
                    : new HashMap<>(secondMeta.getEnchants());

            for (Map.Entry<Enchantment, Integer> entry : sourceVanilla.entrySet()) {
                Enchantment ench = entry.getKey();
                if (!leftBook && !ench.canEnchantItem(result)) {
                    continue;
                }
                if (hasConflictingVanillaEnchant(resultMeta, ench)) {
                    continue;
                }
                int baseLvl = resultMeta instanceof EnchantmentStorageMeta resEsm
                        ? resEsm.getStoredEnchantLevel(ench)
                        : resultMeta.getEnchantLevel(ench);
                int srcLvl = entry.getValue();
                int newLvl = baseLvl > 0 && baseLvl == srcLvl
                        ? Math.min(baseLvl + 1, ench.getMaxLevel())
                        : Math.max(baseLvl, srcLvl);
                if (resultMeta instanceof EnchantmentStorageMeta resEsm) {
                    resEsm.addStoredEnchant(ench, newLvl, true);
                } else {
                    resultMeta.addEnchant(ench, newLvl, true);
                }
                if (newLvl > baseLvl) {
                    fallbackCost += Math.max(1, newLvl);
                }
            }
            result.setItemMeta(resultMeta);
        }

        boolean customAppliedToResult = false;
        boolean secondContributedCustom = false;
        int customCostAdded = 0;

        for (CustomEnchant enchant : CustomEnchant.values()) {
            int lvl1 = enchant.getLevel(first);
            int lvl2 = enchant.getLevel(second);
            if ((lvl1 == 0 && lvl2 == 0) || (!leftBook && !enchant.isApplicable(first.getType()))) {
                continue;
            }
            if (lvl1 == 0 && CustomEnchant.hasConflicting(first, enchant)) {
                ItemMeta cleanMeta = result.getItemMeta();
                if (cleanMeta != null && enchant.remove(cleanMeta)) {
                    result.setItemMeta(cleanMeta);
                }
                continue;
            }
            if (lvl1 == 0 && CustomEnchant.hasConflicting(result, enchant)) {
                continue;
            }

            int beforeOnResult = enchant.getLevel(result);
            int finalLevel;
            if (lvl1 == 0) {
                finalLevel = lvl2;
            } else if (lvl2 == 0) {
                finalLevel = lvl1;
            } else if (lvl1 == lvl2) {
                finalLevel = Math.min(enchant.getMaxLevel(), lvl1 + 1);
            } else {
                finalLevel = Math.max(lvl1, lvl2);
            }

            enchant.apply(result, finalLevel);
            customAppliedToResult = true;
            if (lvl2 > 0 && finalLevel > lvl1) {
                secondContributedCustom = true;
                if (beforeOnResult < finalLevel) {
                    customCostAdded += Math.max(1, finalLevel * 2);
                }
            }
        }

        if (CustomEnchant.DRILL.getLevel(result) > 0 && CustomEnchant.GRAVEDIGGER.getLevel(result) > 0) {
            ItemMeta meta = result.getItemMeta();
            if (meta != null) {
                if (CustomEnchant.GRAVEDIGGER.getLevel(first) > 0 && CustomEnchant.DRILL.getLevel(first) == 0) {
                    CustomEnchant.DRILL.remove(meta);
                } else {
                    CustomEnchant.GRAVEDIGGER.remove(meta);
                }
                result.setItemMeta(meta);
            }
        }

        if (sameMaterialsAndEnchantments(first, result)
                && sameDisplayName(first, result)
                && !isDamagedRepair(first, second, result)) {
            event.setResult(null);
        } else if ((hasVanillaResult || secondContributedCustom) && customAppliedToResult) {
            event.setResult(result);
            int baseCost = hasVanillaResult ? Math.max(0, event.getView().getRepairCost()) : fallbackCost;
            event.getView().setRepairCost(Math.max(1, baseCost + customCostAdded));
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        GrindstoneInventory inv = event.getInventory();
        ItemStack result = event.getResult();
        if (result != null && !result.getType().isAir()) {
            if (!hasAnyLegacyCustomEnchant(inv.getUpperItem()) && !hasAnyLegacyCustomEnchant(inv.getLowerItem())) {
                return;
            }
            result = result.clone();
        } else {
            ItemStack single = findSingleInput(inv.getUpperItem(), inv.getLowerItem());
            if (single == null || !hasAnyLegacyCustomEnchant(single)) {
                return;
            }
            result = single.clone();
        }

        ItemMeta meta = result.getItemMeta();
        if (meta == null) {
            return;
        }
        boolean changed = false;
        for (CustomEnchant enchant : CustomEnchant.values()) {
            if (enchant.remove(meta)) {
                changed = true;
            }
        }
        if (!changed) {
            return;
        }

        if (meta instanceof Repairable repairable) {
            repairable.setRepairCost(0);
        }
        boolean hasRemainingEnchants = !meta.getEnchants().isEmpty()
                || (meta instanceof EnchantmentStorageMeta esm && !esm.getStoredEnchants().isEmpty());
        if (!hasRemainingEnchants) {
            meta.setEnchantmentGlintOverride(null);
        }
        result.setItemMeta(meta);

        if (result.getType() == Material.ENCHANTED_BOOK && !hasRemainingEnchants) {
            ItemStack plainBook = new ItemStack(Material.BOOK, result.getAmount());
            ItemMeta plainMeta = plainBook.getItemMeta();
            if (plainMeta != null && meta.hasDisplayName()) {
                plainMeta.displayName(meta.displayName());
                plainBook.setItemMeta(plainMeta);
            }
            result = plainBook;
        }
        event.setResult(result);
    }

    private static ItemStack findSingleInput(ItemStack top, ItemStack bottom) {
        boolean hasTop = top != null && !top.getType().isAir();
        boolean hasBottom = bottom != null && !bottom.getType().isAir();
        if (hasTop && !hasBottom) {
            return top;
        }
        if (hasBottom && !hasTop) {
            return bottom;
        }
        return null;
    }

    private static boolean hasConflictingVanillaEnchant(ItemMeta targetMeta, Enchantment candidate) {
        Map<Enchantment, Integer> existing = targetMeta instanceof EnchantmentStorageMeta esm
                ? esm.getStoredEnchants()
                : targetMeta.getEnchants();
        for (Enchantment ench : existing.keySet()) {
            if (!ench.equals(candidate) && candidate.conflictsWith(ench)) {
                return true;
            }
        }
        return false;
    }

    // сравниваем две вещи. да, пришлось писать самому, да, больно
    private static boolean sameMaterialsAndEnchantments(ItemStack a, ItemStack b) {
        if (a.getType() != b.getType()) {
            return false;
        }
        ItemMeta ma = a.getItemMeta();
        ItemMeta mb = b.getItemMeta();
        if (ma == null || mb == null) {
            return ma == mb;
        }
        if (ma instanceof EnchantmentStorageMeta ea && mb instanceof EnchantmentStorageMeta eb) {
            if (!ea.getStoredEnchants().equals(eb.getStoredEnchants())) {
                return false;
            }
        } else if (!ma.getEnchants().equals(mb.getEnchants())) {
            return false;
        }
        for (CustomEnchant ce : CustomEnchant.values()) {
            if (ce.getLevel(a) != ce.getLevel(b)) {
                return false;
            }
        }
        return true;
    }

    private static boolean sameDisplayName(ItemStack a, ItemStack b) {
        ItemMeta ma = a.getItemMeta();
        ItemMeta mb = b.getItemMeta();
        if (ma == null || mb == null) {
            return ma == mb;
        }
        Component da = ma.hasDisplayName() ? ma.displayName() : null;
        Component db = mb.hasDisplayName() ? mb.displayName() : null;
        return Objects.equals(da, db);
    }

    private static boolean isDamagedRepair(ItemStack first, ItemStack second, ItemStack result) {
        if (first.getType() != second.getType()) {
            return false;
        }
        if (first.getItemMeta() instanceof Damageable d1 && result.getItemMeta() instanceof Damageable dr) {
            return dr.getDamage() < d1.getDamage();
        }
        return false;
    }

    // а нет ли тут чар из каменного века. есть конечно
    private static boolean hasAnyLegacyCustomEnchant(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) {
            return false;
        }
        ItemMeta meta = item.getItemMeta();
        return meta != null && CustomEnchant.hasAnyLegacyPdc(meta);
    }
}

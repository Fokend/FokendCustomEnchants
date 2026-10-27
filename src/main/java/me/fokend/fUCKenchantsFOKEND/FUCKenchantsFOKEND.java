package me.fokend.fUCKenchantsFOKEND;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.LootTables;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;

public final class FUCKenchantsFOKEND extends JavaPlugin implements Listener, CommandExecutor, TabCompleter {

    private static FUCKenchantsFOKEND instance;
    private NamespacedKey tridentPullKey;
    private NamespacedKey shadowDealArrowKey;
    private NamespacedKey shadowDealCooldownKey;
    private NamespacedKey ashActiveKey;
    private NamespacedKey ashExpiresKey;
    private NamespacedKey ashCooldownKey;
    private NamespacedKey ashPendingKey;
    private NamespacedKey gravediggerChestKey;
    private final Map<UUID, BlockFace> lastHitFace = new HashMap<>();
    private final Map<UUID, BukkitTask> ashTasks = new HashMap<>();
    private final Map<UUID, Long> recentReviveClickTick = new HashMap<>();
    private final Set<UUID> executingAshDeath = new HashSet<>();
    private final Set<Block> breakingSet = new HashSet<>();
    private final Set<String> placedGravediggerBlocks = new HashSet<>();
    private final Set<String> pendingGravediggerChests = new HashSet<>();

    // Adaptation custom enchant fields
    private static final class AdaptationCauseTracker {
        int hits;
        long lastHitMillis;
    }
    private final Map<UUID, Map<EntityDamageEvent.DamageCause, AdaptationCauseTracker>> adaptationHitTrackers = new HashMap<>();
    private final Map<UUID, Map<EntityDamageEvent.DamageCause, Long>> adaptationImmunities = new HashMap<>();
    private final Map<UUID, Long> adaptationCooldowns = new HashMap<>();

    // Resilience custom enchant fields
    private static final class DelayedDamageInstance {
        final double totalAmount;
        final double damagePerInterval;
        int intervalsLeft;

        DelayedDamageInstance(double totalAmount, int intervals) {
            this.totalAmount = totalAmount;
            this.intervalsLeft = intervals;
            this.damagePerInterval = totalAmount / intervals;
        }
    }
    private final Map<UUID, List<DelayedDamageInstance>> playerDelayedDamages = new HashMap<>();
    private final Map<UUID, BukkitTask> resilienceTasks = new HashMap<>();
    private final Set<UUID> applyingDelayedDamage = new HashSet<>();

    private static final long ASH_DURATION_MILLIS = 10_000L;
    private static final long ASH_COOLDOWN_MILLIS = 10 * 60_000L;

    private static final Set<Material> UNBREAKABLE = Set.of(
            Material.BEDROCK,
            Material.BARRIER,
            Material.REINFORCED_DEEPSLATE,
            Material.COMMAND_BLOCK,
            Material.CHAIN_COMMAND_BLOCK,
            Material.REPEATING_COMMAND_BLOCK,
            Material.END_PORTAL_FRAME,
            Material.END_PORTAL,
            Material.NETHER_PORTAL,
            Material.END_GATEWAY,
            Material.STRUCTURE_BLOCK,
            Material.JIGSAW,
            Material.LIGHT
    );

    private static final double HEAVY_DAMAGE_RATIO = 0.3D;
    private static final double JACKAL_DURABILITY_LOSS = 0.17D;

    @Override
    public void onEnable() {
        instance = this;
        tridentPullKey = new NamespacedKey(this, "trident_pull_lvl");
        shadowDealArrowKey = new NamespacedKey(this, "shadow_deal_arrow");
        shadowDealCooldownKey = new NamespacedKey(this, "shadow_deal_cooldown");
        ashActiveKey = new NamespacedKey(this, "ash_active");
        ashExpiresKey = new NamespacedKey(this, "ash_expires");
        ashCooldownKey = new NamespacedKey(this, "ash_cooldown");
        ashPendingKey = new NamespacedKey(this, "ash_pending");
        gravediggerChestKey = new NamespacedKey(this, "gravedigger_chest");

        getServer().getPluginManager().registerEvents(this, this);

        registerCommand("ce", "Custom Enchants Command", List.of("customenchants", "customenchant"), new BasicCommand() {
            @Override
            public void execute(@NotNull CommandSourceStack stack, @NotNull String[] args) {
                handleCommand(stack.getSender(), args);
            }

            @Override
            public @NotNull Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
                return handleTabComplete(stack.getSender(), args);
            }
        });

        for (Player player : Bukkit.getOnlinePlayers()) {
            migratePlayerInventory(player);
            if (!isAshActive(player)) continue;
            long expires = player.getPersistentDataContainer()
                    .getOrDefault(ashExpiresKey, PersistentDataType.LONG, 0L);
            if (expires <= System.currentTimeMillis()) endAshByDeath(player);
            else scheduleAshTask(player);
        }

        getLogger().info("fUCKenchantsFOKEND успешно запущен!");
    }

    @Override
    public void onDisable() {
        for (BukkitTask task : ashTasks.values()) {
            if (task != null) {
                task.cancel();
            }
        }
        ashTasks.clear();
        for (BukkitTask task : resilienceTasks.values()) {
            if (task != null) {
                task.cancel();
            }
        }
        resilienceTasks.clear();
        playerDelayedDamages.clear();
        applyingDelayedDamage.clear();
        adaptationHitTrackers.clear();
        adaptationImmunities.clear();
        adaptationCooldowns.clear();
        lastHitFace.clear();
        recentReviveClickTick.clear();
        executingAshDeath.clear();
        breakingSet.clear();
        placedGravediggerBlocks.clear();
        pendingGravediggerChests.clear();
        instance = null;
    }

    public static FUCKenchantsFOKEND getInstance() {
        return instance;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        lastHitFace.remove(id);
        recentReviveClickTick.remove(id);
        cancelAshTask(id);
        adaptationHitTrackers.remove(id);
        adaptationImmunities.remove(id);
        adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        migratePlayerInventory(player);
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (data.has(ashPendingKey, PersistentDataType.BYTE)) {
            data.remove(ashPendingKey);
            Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
        } else if (isAshActive(player)) {
            long expires = data.getOrDefault(ashExpiresKey, PersistentDataType.LONG, 0L);
            if (expires <= System.currentTimeMillis()) {
                endAshByDeath(player);
            } else {
                scheduleAshTask(player);
            }
        }
    }

    private void migratePlayerInventory(Player player) {
        PlayerInventory inv = player.getInventory();
        for (int i = 0; i < inv.getSize(); i++) {
            ItemStack item = inv.getItem(i);
            if (item != null && !item.getType().isAir() && migrateLegacyItem(item)) {
                inv.setItem(i, item);
            }
        }
    }

    /**
     * Migrates legacy PDC/lore custom enchantments on an ItemStack to real registry Enchantments.
     */
    private boolean migrateLegacyItem(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;

        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        boolean hasLegacy = false;
        for (CustomEnchant ce : CustomEnchant.values()) {
            if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
                hasLegacy = true;
                break;
            }
        }
        if (!hasLegacy) return false;

        Map<CustomEnchant, Integer> legacyLevels = new HashMap<>();
        for (CustomEnchant ce : CustomEnchant.values()) {
            Integer lvl = pdc.get(ce.key(), PersistentDataType.INTEGER);
            if (lvl != null && lvl > 0) {
                legacyLevels.put(ce, Math.min(lvl, ce.getMaxLevel()));
            }
        }

        // Enforce conflict between DRILL and GRAVEDIGGER during migration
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

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        String rewritten = rewriteVanillaEnchantCommand(event.getMessage(), true);
        if (rewritten != null) {
            event.setMessage(rewritten);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onServerCommand(ServerCommandEvent event) {
        String rewritten = rewriteVanillaEnchantCommand(event.getCommand(), false);
        if (rewritten != null) {
            event.setCommand(rewritten);
        }
    }

    private String rewriteVanillaEnchantCommand(String raw, boolean hasLeadingSlash) {
        String trimmed = raw.trim();
        String body = hasLeadingSlash && trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
        String[] parts = body.split("\\s+");
        if (parts.length < 3) return null;

        String cmd = parts[0].toLowerCase(Locale.ROOT);
        if (!cmd.equals("enchant") && !cmd.equals("minecraft:enchant")) return null;

        String enchToken = parts[2].toLowerCase(Locale.ROOT);
        String bareName = enchToken;
        if (bareName.startsWith("minecraft:")) {
            bareName = bareName.substring("minecraft:".length());
        } else if (bareName.contains(":")) {
            return null;
        }

        CustomEnchant matched = parseEnchant(bareName);
        if (matched == null) return null;

        parts[2] = FokendEnchantsBootstrap.NAMESPACE + ":" + matched.name().toLowerCase(Locale.ROOT);
        return (hasLeadingSlash ? "/" : "") + String.join(" ", parts);
    }

    private boolean isAshActive(Player player) {
        return player != null && player.getPersistentDataContainer().has(ashActiveKey, PersistentDataType.BYTE);
    }

    private void beginAsh(Player player, long expiresAt) {
        if (player == null || !player.isOnline() || player.isDead()) return;
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(ashActiveKey, PersistentDataType.BYTE, (byte) 1);
        data.set(ashExpiresKey, PersistentDataType.LONG, expiresAt);
        player.setFireTicks(0);
        if (player.getHealth() > 1.0D) player.setHealth(1.0D);
        player.setVelocity(new Vector());
        player.closeInventory();
        player.sendMessage(Component.text("Вы стали пеплом. У вас есть 10 секунд: пусть союзник кликнет по вам золотым яблоком.", NamedTextColor.GRAY));
        player.playSound(player.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 1.0F, .7F);
        scheduleAshTask(player);
    }

    private void scheduleAshTask(Player player) {
        UUID id = player.getUniqueId();
        cancelAshTask(id);
        ashTasks.put(id, Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!player.isOnline()) {
                cancelAshTask(id);
                return;
            }
            if (!isAshActive(player) || player.isDead()) {
                cancelAshTask(id);
                return;
            }
            long expiresAt = player.getPersistentDataContainer()
                    .getOrDefault(ashExpiresKey, PersistentDataType.LONG, 0L);
            if (System.currentTimeMillis() >= expiresAt) {
                endAshByDeath(player);
                return;
            }
            player.setFireTicks(0);
            player.setVelocity(new Vector());
            player.getWorld().spawnParticle(Particle.ASH,
                    player.getLocation().add(0, 1.0D, 0), 5, .22D, .35D, .22D, .01D);
        }, 0L, 2L));
    }

    private void cancelAshTask(UUID id) {
        BukkitTask task = ashTasks.remove(id);
        if (task != null) task.cancel();
    }

    private void clearAsh(Player player) {
        cancelAshTask(player.getUniqueId());
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.remove(ashActiveKey);
        data.remove(ashExpiresKey);
        data.remove(ashPendingKey);
    }

    private void endAshByDeath(Player player) {
        UUID id = player.getUniqueId();
        clearAsh(player);
        if (player.isDead()) return;
        executingAshDeath.add(id);
        try {
            player.setHealth(0.0D);
        } finally {
            executingAshDeath.remove(id);
        }
    }

    private boolean isUnpreventableDeathCause(EntityDamageEvent.DamageCause cause) {
        return cause == EntityDamageEvent.DamageCause.VOID
                || cause == EntityDamageEvent.DamageCause.KILL
                || cause == EntityDamageEvent.DamageCause.SUICIDE;
    }

    private boolean hasUsableTotem(Player player, EntityDamageEvent.DamageCause cause) {
        if (isUnpreventableDeathCause(cause)) return false;
        PlayerInventory inv = player.getInventory();
        return inv.getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING
                || inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshLethalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        if (isUnpreventableDeathCause(event.getCause())) return;
        if (player.getLocation().getY() < player.getWorld().getMinHeight()) return;
        if (hasUsableTotem(player, event.getCause())) return;

        ItemStack chestplate = player.getInventory().getChestplate();
        if (CustomEnchant.ASH.getLevel(chestplate) <= 0) return;
        long now = System.currentTimeMillis();
        long cooldownUntil = player.getPersistentDataContainer()
                .getOrDefault(ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil > now) return;
        if (event.getFinalDamage() < player.getHealth() + player.getAbsorptionAmount()) return;

        event.setCancelled(true);
        player.getPersistentDataContainer().set(ashCooldownKey, PersistentDataType.LONG,
                now + ASH_COOLDOWN_MILLIS);
        beginAsh(player, now + ASH_DURATION_MILLIS);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAshDeathFallback(PlayerDeathEvent event) {
        Player player = event.getEntity();
        UUID id = player.getUniqueId();
        adaptationHitTrackers.remove(id);
        adaptationImmunities.remove(id);
        adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
        if (executingAshDeath.contains(id)) {
            clearAsh(player);
            return;
        }
        if (isAshActive(player)) {
            clearAsh(player);
            return;
        }
        EntityDamageEvent lastDamage = player.getLastDamageCause();
        if (lastDamage != null && isUnpreventableDeathCause(lastDamage.getCause())) return;
        if (player.getLocation().getY() < player.getWorld().getMinHeight()) return;
        if (CustomEnchant.ASH.getLevel(player.getInventory().getChestplate()) <= 0) return;

        long now = System.currentTimeMillis();
        long cooldownUntil = player.getPersistentDataContainer()
                .getOrDefault(ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil > now) return;

        player.getPersistentDataContainer().set(ashCooldownKey, PersistentDataType.LONG, now + ASH_COOLDOWN_MILLIS);
        event.setCancelled(true);
        Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
    }

    @EventHandler
    public void onAshRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        adaptationHitTrackers.remove(id);
        adaptationImmunities.remove(id);
        adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
        if (!player.getPersistentDataContainer().has(ashPendingKey, PersistentDataType.BYTE)) return;
        player.getPersistentDataContainer().remove(ashPendingKey);
        Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = false)
    public void onAshDamageWhileFrozen(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isAshActive(player)) {
            if (!executingAshDeath.contains(player.getUniqueId())) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isAshActive(player)) return;
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) return;
        if (!from.getWorld().equals(to.getWorld())) {
            event.setCancelled(true);
            player.setVelocity(new Vector());
            return;
        }
        if (from.distanceSquared(to) > 0.0001D) {
            event.setTo(new Location(from.getWorld(), from.getX(), from.getY(), from.getZ(), to.getYaw(), to.getPitch()));
            player.setVelocity(new Vector());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshTeleport(PlayerTeleportEvent event) {
        if (!isAshActive(event.getPlayer())) return;
        PlayerTeleportEvent.TeleportCause cause = event.getCause();
        if (cause == PlayerTeleportEvent.TeleportCause.ENDER_PEARL
                || cause == PlayerTeleportEvent.TeleportCause.CONSUMABLE_EFFECT
                || cause == PlayerTeleportEvent.TeleportCause.NETHER_PORTAL
                || cause == PlayerTeleportEvent.TeleportCause.END_PORTAL
                || cause == PlayerTeleportEvent.TeleportCause.END_GATEWAY) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshDrop(PlayerDropItemEvent event) {
        if (isAshActive(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshSwapHands(PlayerSwapHandItemsEvent event) {
        if (isAshActive(event.getPlayer())) event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshInventoryClick(InventoryClickEvent event) {
        if (event.getWhoClicked() instanceof Player player && isAshActive(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshPickup(EntityPickupItemEvent event) {
        if (event.getEntity() instanceof Player player && isAshActive(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshConsume(PlayerItemConsumeEvent event) {
        Player player = event.getPlayer();
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        Long reviveTick = recentReviveClickTick.get(player.getUniqueId());
        if (reviveTick != null && Bukkit.getCurrentTick() - reviveTick <= 2) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshRevive(PlayerInteractEntityEvent event) {
        Player reviver = event.getPlayer();
        if (isAshActive(reviver)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getRightClicked() instanceof Player target) || !isAshActive(target) || target.isDead()) return;
        ItemStack held = event.getHand() == EquipmentSlot.HAND
                ? reviver.getInventory().getItemInMainHand()
                : reviver.getInventory().getItemInOffHand();
        if (held.getType() != Material.GOLDEN_APPLE && held.getType() != Material.ENCHANTED_GOLDEN_APPLE) return;

        event.setCancelled(true);
        recentReviveClickTick.put(reviver.getUniqueId(), (long) Bukkit.getCurrentTick());
        if (reviver.getGameMode() != GameMode.CREATIVE) {
            if (held.getAmount() <= 1) {
                if (event.getHand() == EquipmentSlot.HAND) {
                    reviver.getInventory().setItemInMainHand(null);
                } else {
                    reviver.getInventory().setItemInOffHand(null);
                }
            } else {
                held.setAmount(held.getAmount() - 1);
            }
        }
        clearAsh(target);
        target.setFireTicks(0);
        AttributeInstance maxHealth = target.getAttribute(Attribute.MAX_HEALTH);
        double maxHp = maxHealth == null ? 20.0D : maxHealth.getValue();
        double health = Math.max(1.0D, maxHp / 2.0D);
        target.setHealth(Math.min(health, maxHp));
        target.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target.getLocation().add(0, 1, 0), 30, .4, .6, .4);
        target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
        target.sendMessage(Component.text("Вас возродили золотым яблоком!", NamedTextColor.GOLD));
        reviver.sendMessage(Component.text("Вы вернули игрока к жизни.", NamedTextColor.GREEN));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return handleCommand(sender, args);
    }

    private boolean handleCommand(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(Component.text("--- Кастомные зачарования /ce ---", NamedTextColor.GOLD));
            sender.sendMessage(Component.text("/ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень] - зачаровать в руке", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("/ce book <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень] - выдать книгу", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("/ce list - список чар", NamedTextColor.YELLOW));
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(Component.text("Доступные чары:", NamedTextColor.GOLD));
            for (CustomEnchant ce : CustomEnchant.values()) {
                sender.sendMessage(Component.text(
                        "• " + ce.name().toLowerCase(Locale.ROOT) + " (" + ce.getDisplayName() + ") [макс. ур. " + ce.getMaxLevel() + "]",
                        NamedTextColor.AQUA));
            }
            return true;
        }

        if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
            sender.sendMessage(Component.text("У вас нет прав для выполнения этой команды!", NamedTextColor.RED));
            return true;
        }

        if (args[0].equalsIgnoreCase("enchant")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(Component.text("Использование: /ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень]", NamedTextColor.RED));
                return true;
            }

            CustomEnchant enchant = parseEnchant(args[1]);
            if (enchant == null) {
                player.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                return true;
            }

            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                player.sendMessage(Component.text("Возьмите предмет в руку!", NamedTextColor.RED));
                return true;
            }
            if (!isEnchantApplicable(enchant, hand.getType()) && hand.getType() != Material.ENCHANTED_BOOK) {
                player.sendMessage(Component.text("Этот чар нельзя применить на данный предмет!", NamedTextColor.RED));
                return true;
            }
            if (hasConflictingCustomEnchant(hand, enchant)) {
                player.sendMessage(Component.text("Этот чар конфликтует с другим зачарованием на предмете!", NamedTextColor.RED));
                return true;
            }

            int level = 1;
            if (args.length >= 3) {
                try {
                    level = Integer.parseInt(args[2]);
                } catch (NumberFormatException ignored) {
                }
            }
            level = Math.max(1, Math.min(level, enchant.getMaxLevel()));

            enchant.apply(hand, level);
            String formatted = enchant.getMaxLevel() == 1
                    ? enchant.getDisplayName()
                    : enchant.getDisplayName() + " " + CustomEnchant.romanOf(level);
            player.sendMessage(Component.text("Предмет зачарован: " + formatted, NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("book")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(Component.text("Использование: /ce book <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень]", NamedTextColor.RED));
                return true;
            }

            CustomEnchant enchant = parseEnchant(args[1]);
            if (enchant == null) {
                player.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                return true;
            }

            int level = 1;
            if (args.length >= 3) {
                try {
                    level = Integer.parseInt(args[2]);
                } catch (NumberFormatException ignored) {
                }
            }
            level = Math.max(1, Math.min(level, enchant.getMaxLevel()));

            ItemStack book = createEnchantedBook(enchant, level);
            Map<Integer, ItemStack> left = player.getInventory().addItem(book);
            for (ItemStack drop : left.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            String formatted = enchant.getMaxLevel() == 1
                    ? enchant.getDisplayName()
                    : enchant.getDisplayName() + " " + CustomEnchant.romanOf(level);
            player.sendMessage(Component.text("Выдана книга: " + formatted, NamedTextColor.GREEN));
            return true;
        }

        sender.sendMessage(Component.text("Неизвестная подкоманда. Используйте /ce help", NamedTextColor.RED));
        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return handleTabComplete(sender, args);
    }

    private List<String> handleTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
        if (args.length == 0) {
            if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
                return List.of("list", "help");
            }
            return List.of("enchant", "book", "list", "help");
        }
        if (args.length == 1) {
            if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
                return filter(List.of("list", "help"), args[0]);
            }
            return filter(List.of("enchant", "book", "list", "help"), args[0]);
        }
        if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
            return Collections.emptyList();
        }
        if (args.length == 2 && (args[0].equalsIgnoreCase("enchant") || args[0].equalsIgnoreCase("book"))) {
            return filter(
                    Arrays.stream(CustomEnchant.values())
                            .map(e -> e.name().toLowerCase(Locale.ROOT))
                            .toList(),
                    args[1]
            );
        }
        if (args.length == 3 && (args[0].equalsIgnoreCase("enchant") || args[0].equalsIgnoreCase("book"))) {
            CustomEnchant ce = parseEnchant(args[1]);
            if (ce != null) {
                List<String> lvls = new ArrayList<>();
                for (int i = 1; i <= ce.getMaxLevel(); i++) {
                    lvls.add(String.valueOf(i));
                }
                return filter(lvls, args[2]);
            }
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> list, String prefix) {
        return list.stream()
                .filter(s -> s.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT)))
                .toList();
    }

    private CustomEnchant parseEnchant(String name) {
        try {
            return CustomEnchant.valueOf(name.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    public static ItemStack createEnchantedBook(CustomEnchant enchant, int level) {
        ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
        enchant.apply(book, level);
        return book;
    }

    private boolean hasConflictingCustomEnchant(ItemStack item, CustomEnchant candidate) {
        if (item == null || item.getType().isAir()) return false;
        for (CustomEnchant other : CustomEnchant.values()) {
            if (other != candidate && candidate.conflictsWith(other) && other.getLevel(item) > 0) {
                return true;
            }
        }
        return false;
    }

    public enum CustomEnchant {
        DRILL("Бур", 1),
        PULL("Притяжение", 2),
        JACKAL("Шакал", 5),
        ASH("Пепел", 1),
        GRAVEDIGGER("Могильщик", 1),
        SHADOW_DEAL("Теневая Сделка", 1),
        ADAPTATION("Адаптация", 2),
        RESILIENCE("Стойкость", 2);

        private final String displayName;
        private final int maxLevel;

        CustomEnchant(String displayName, int maxLevel) {
            this.displayName = displayName;
            this.maxLevel = maxLevel;
        }

        public NamespacedKey key() {
            return new NamespacedKey(FokendEnchantsBootstrap.NAMESPACE, name().toLowerCase(Locale.ROOT));
        }

        public Enchantment getEnchantment() {
            return RegistryAccess.registryAccess()
                    .getRegistry(RegistryKey.ENCHANTMENT)
                    .get(key());
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getMaxLevel() {
            return maxLevel;
        }

        public boolean conflictsWith(CustomEnchant other) {
            if (other == null) return false;
            if (this == other) return true;
            return (this == DRILL && other == GRAVEDIGGER)
                    || (this == GRAVEDIGGER && other == DRILL);
        }

        public int getLevel(ItemStack item) {
            if (item == null || item.getType().isAir()) return 0;

            Enchantment ench = getEnchantment();
            if (ench != null) {
                int direct = item.getEnchantmentLevel(ench);
                if (direct > 0) return Math.min(maxLevel, direct);
                if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()
                        && item.getItemMeta() instanceof EnchantmentStorageMeta esm) {
                    int stored = esm.getStoredEnchantLevel(ench);
                    if (stored > 0) return Math.min(maxLevel, stored);
                }
            }

            if (!item.hasItemMeta()) return 0;
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return 0;
            Integer lvl = meta.getPersistentDataContainer().get(key(), PersistentDataType.INTEGER);
            return lvl != null && lvl > 0 ? Math.min(maxLevel, lvl) : 0;
        }

        public void apply(ItemStack item, int level) {
            if (item == null || item.getType().isAir() || level <= 0) return;
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return;

            level = Math.min(level, maxLevel);
            Enchantment ench = getEnchantment();

            // Clean up any legacy PDC or lore representation first
            meta.getPersistentDataContainer().remove(key());
            removeLegacyLore(meta);

            if (ench != null) {
                if (meta instanceof EnchantmentStorageMeta esm) {
                    esm.addStoredEnchant(ench, level, true);
                } else {
                    meta.addEnchant(ench, level, true);
                }
                if (meta.hasEnchantmentGlintOverride() && !hasAnyLegacyPdc(meta)) {
                    meta.setEnchantmentGlintOverride(null);
                }
            } else {
                // Fallback if registry enchantment is unavailable
                meta.getPersistentDataContainer().set(key(), PersistentDataType.INTEGER, level);
                meta.setEnchantmentGlintOverride(true);
                List<Component> lore = (meta.hasLore() && meta.lore() != null)
                        ? new ArrayList<>(meta.lore())
                        : new ArrayList<>();
                String label = maxLevel == 1 ? displayName : displayName + " " + romanOf(level);
                Component enchantLine = Component.text(label)
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, false);
                lore.add(0, enchantLine);
                meta.lore(lore);
            }

            item.setItemMeta(meta);
        }

        public boolean remove(ItemMeta meta) {
            if (meta == null) return false;
            boolean changed = false;

            Enchantment ench = getEnchantment();
            if (ench != null) {
                if (meta instanceof EnchantmentStorageMeta esm) {
                    if (esm.hasStoredEnchant(ench) && esm.removeStoredEnchant(ench)) {
                        changed = true;
                    }
                }
                if (meta.hasEnchant(ench) && meta.removeEnchant(ench)) {
                    changed = true;
                }
            }

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(key(), PersistentDataType.INTEGER)) {
                pdc.remove(key());
                changed = true;
            }

            if (removeLegacyLore(meta)) {
                changed = true;
            }

            return changed;
        }

        private boolean removeLegacyLore(ItemMeta meta) {
            if (!meta.hasLore() || meta.lore() == null) return false;
            List<Component> lore = new ArrayList<>(meta.lore());
            Pattern pattern = Pattern.compile("^" + Pattern.quote(displayName) + "(?:\\s+[IVX]+)?$");
            boolean removed = lore.removeIf(line -> pattern.matcher(PlainTextComponentSerializer.plainText().serialize(line).trim()).matches());
            if (removed) {
                meta.lore(lore.isEmpty() ? null : lore);
            }
            return removed;
        }

        private static boolean hasAnyLegacyPdc(ItemMeta meta) {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            for (CustomEnchant ce : values()) {
                if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
                    return true;
                }
            }
            return false;
        }

        static String romanOf(int level) {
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

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        Long reviveTick = recentReviveClickTick.get(player.getUniqueId());
        if (reviveTick != null && Bukkit.getCurrentTick() - reviveTick <= 1
                && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            event.setCancelled(true);
            return;
        }
        if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getBlockFace() != null) {
            lastHitFace.put(player.getUniqueId(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }
        if (event.getBlockFace() != null) {
            lastHitFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
        }
    }

    private String blockKey(Block block) {
        return block.getWorld().getUID() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }
        Block block = event.getBlockPlaced();
        if (block.getY() < 40 && isGravediggerBlock(block.getType())) {
            if (placedGravediggerBlocks.size() > 20_000) {
                placedGravediggerBlocks.clear();
            }
            placedGravediggerBlocks.add(blockKey(block));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravedigger(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (breakingSet.contains(block)) return;

        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR || isAshActive(player)) return;
        boolean wasPlacedByPlayer = placedGravediggerBlocks.remove(blockKey(block));
        if (wasPlacedByPlayer) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (CustomEnchant.DRILL.getLevel(tool) > 0) return;
        int level = CustomEnchant.GRAVEDIGGER.getLevel(tool);
        if (level <= 0 || block.getY() >= 40 || !isGravediggerApplicable(tool.getType())) return;
        Material type = block.getType();
        if (!isGravediggerBlock(type)) return;

        double chance = 0.005D;
        if (ThreadLocalRandom.current().nextDouble() >= chance) return;
        Location location = block.getLocation();
        Bukkit.getScheduler().runTaskLater(this, () -> createGravediggerChest(location, player), 1L);
    }

    private boolean isGravediggerBlock(Material material) {
        return switch (material) {
            case DIRT, GRASS_BLOCK, COARSE_DIRT, ROOTED_DIRT, PODZOL, MYCELIUM, MUD,
                    DIRT_PATH, FARMLAND, CLAY, SAND, RED_SAND, GRAVEL, SOUL_SAND, SOUL_SOIL,
                    SUSPICIOUS_SAND, SUSPICIOUS_GRAVEL -> true;
            default -> false;
        };
    }

    private void createGravediggerChest(Location location, Player player) {
        if (location.getWorld() == null) return;
        if (!location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)
                || !location.getBlock().getType().isAir()) return;
        Block block = location.getBlock();
        block.setType(Material.CHEST, false);
        if (!(block.getState() instanceof Chest chest)) return;

        chest.getPersistentDataContainer().set(gravediggerChestKey, PersistentDataType.BYTE, (byte) 1);
        chest.update(true, false);
        pendingGravediggerChests.add(blockKey(block));

        if (!(block.getState() instanceof Chest liveChest)) return;
        ThreadLocalRandom rnd = ThreadLocalRandom.current();

        LootTable table = LootTables.DESERT_PYRAMID.getLootTable();
        var loot = table.populateLoot(rnd, new LootContext.Builder(location).build());
        liveChest.getBlockInventory().addItem(loot.toArray(ItemStack[]::new));

        // Add balanced valuable bonus loot (2 to 4 extra rolls)
        int extraRolls = rnd.nextInt(2, 5);
        for (int i = 0; i < extraRolls; i++) {
            ItemStack bonus = rollValuableGravediggerLoot(rnd);
            if (bonus != null) {
                liveChest.getBlockInventory().addItem(bonus);
            }
        }

        location.getWorld().spawnParticle(Particle.HAPPY_VILLAGER,
                location.clone().add(.5D, .7D, .5D), 8, .25D, .2D, .25D, .01D);
        location.getWorld().playSound(location, Sound.BLOCK_CHEST_LOCKED, .8F, 1.2F);
        if (player.isOnline()) {
            player.sendMessage(Component.text("Могильщик нашёл сундук с добычей! (45% шанс открыть без взрыва)", NamedTextColor.GOLD));
        }
    }

    private ItemStack rollValuableGravediggerLoot(ThreadLocalRandom rnd) {
        int roll = rnd.nextInt(100);
        if (roll < 20) {
            return new ItemStack(Material.DIAMOND, rnd.nextInt(1, 4));
        } else if (roll < 38) {
            return new ItemStack(Material.EMERALD, rnd.nextInt(2, 6));
        } else if (roll < 54) {
            return new ItemStack(Material.GOLD_INGOT, rnd.nextInt(3, 8));
        } else if (roll < 70) {
            return new ItemStack(Material.IRON_INGOT, rnd.nextInt(4, 9));
        } else if (roll < 82) {
            return new ItemStack(Material.GOLDEN_APPLE, rnd.nextInt(1, 3));
        } else if (roll < 90) {
            return new ItemStack(Material.EXPERIENCE_BOTTLE, rnd.nextInt(3, 7));
        } else if (roll < 95) {
            return new ItemStack(Material.NETHERITE_SCRAP, 1);
        } else {
            CustomEnchant[] allEnchants = CustomEnchant.values();
            CustomEnchant chosen = allEnchants[rnd.nextInt(allEnchants.length)];
            int chosenLvl = rnd.nextInt(1, chosen.getMaxLevel() + 1);
            return createEnchantedBook(chosen, chosenLvl);
        }
    }

    private boolean isPendingGravediggerChest(Block block) {
        if (block == null || block.getType() != Material.CHEST) return false;
        if (pendingGravediggerChests.contains(blockKey(block))) return true;
        if (block.getState() instanceof Chest chest) {
            return chest.getPersistentDataContainer().has(gravediggerChestKey, PersistentDataType.BYTE);
        }
        return false;
    }

    private void clearPendingGravediggerFlag(Block block) {
        pendingGravediggerChests.remove(blockKey(block));
        if (block.getState() instanceof Chest chest
                && chest.getPersistentDataContainer().has(gravediggerChestKey, PersistentDataType.BYTE)) {
            chest.getSnapshotInventory().setContents(chest.getBlockInventory().getContents());
            chest.getPersistentDataContainer().remove(gravediggerChestKey);
            chest.update(true, false);
        }
    }

    private void explodeGravediggerChest(Block block, Player player) {
        pendingGravediggerChests.remove(blockKey(block));
        if (block.getState() instanceof Chest chest) {
            chest.getBlockInventory().clear();
            chest.getSnapshotInventory().clear();
            chest.getPersistentDataContainer().remove(gravediggerChestKey);
            chest.update(true, false);
        }
        block.setType(Material.AIR, false);
        Location center = block.getLocation().add(0.5D, 0.5D, 0.5D);
        block.getWorld().createExplosion(center, 3.0F, false, false);
        block.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, center, 1);
        block.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
        if (player != null && player.isOnline()) {
            player.sendMessage(Component.text("Не повезло! Сундук Могильщика взорвался!", NamedTextColor.RED));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravediggerChestOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!(event.getInventory().getHolder() instanceof Chest chest)) return;
        Block block = chest.getBlock();
        if (!isPendingGravediggerChest(block)) return;

        if (ThreadLocalRandom.current().nextDouble() < 0.45D) {
            clearPendingGravediggerFlag(block);
            player.playSound(block.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
            player.sendMessage(Component.text("Повезло! Сундук Могильщика успешно открыт!", NamedTextColor.GREEN));
        } else {
            event.setCancelled(true);
            explodeGravediggerChest(block, player);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onGravediggerChestBreakAttempt(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!isPendingGravediggerChest(block)) return;
        Player player = event.getPlayer();
        if (ThreadLocalRandom.current().nextDouble() < 0.45D) {
            clearPendingGravediggerFlag(block);
            player.playSound(block.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
            player.sendMessage(Component.text("Повезло! Сундук Могильщика не взорвался!", NamedTextColor.GREEN));
        } else {
            event.setCancelled(true);
            explodeGravediggerChest(block, player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravediggerChestHopper(InventoryMoveItemEvent event) {
        if (event.getSource().getHolder() instanceof Chest chest && isPendingGravediggerChest(chest.getBlock())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravediggerEntityExplode(EntityExplodeEvent event) {
        event.blockList().removeIf(this::isPendingGravediggerChest);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravediggerBlockExplode(BlockExplodeEvent event) {
        event.blockList().removeIf(this::isPendingGravediggerChest);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShadowDealBow(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player p && isAshActive(p)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getEntity() instanceof Player) || !(event.getProjectile() instanceof AbstractArrow arrow)) return;
        if (arrow instanceof Trident) return;
        if (CustomEnchant.SHADOW_DEAL.getLevel(event.getBow()) <= 0) return;
        arrow.getPersistentDataContainer().set(shadowDealArrowKey, PersistentDataType.BYTE, (byte) 1);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onShadowDealSelfDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof AbstractArrow arrow)
                || !arrow.getPersistentDataContainer().has(shadowDealArrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player shooter)
                || !event.getEntity().equals(shooter)) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onShadowDealHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)
                || !arrow.getPersistentDataContainer().has(shadowDealArrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player shooter)
                || !shooter.equals(event.getHitEntity())) return;

        event.setCancelled(true);
        if (isAshActive(shooter)) {
            arrow.remove();
            return;
        }

        long now = System.currentTimeMillis();
        long readyAt = shooter.getPersistentDataContainer()
                .getOrDefault(shadowDealCooldownKey, PersistentDataType.LONG, 0L);
        if (readyAt > now) {
            shooter.sendMessage(Component.text("Теневая Сделка перезаряжается: "
                    + Math.max(1, (readyAt - now + 999L) / 1000L) + " сек.", NamedTextColor.RED));
            arrow.remove();
            return;
        }
        shooter.getPersistentDataContainer().set(shadowDealCooldownKey, PersistentDataType.LONG, now + 40_000L);

        int stolen = 0;
        for (org.bukkit.entity.Entity nearby : shooter.getNearbyEntities(10.0D, 10.0D, 10.0D)) {
            if (!(nearby instanceof LivingEntity enemy) || !isShadowDealEnemy(shooter, enemy)
                    || enemy.getLocation().distanceSquared(shooter.getLocation()) > 100.0D) continue;
            List<PotionEffect> beneficial = enemy.getActivePotionEffects().stream()
                    .filter(effect -> effect.getType().getCategory() == PotionEffectTypeCategory.BENEFICIAL)
                    .toList();
            if (beneficial.isEmpty()) continue;

            PotionEffect effect = beneficial.get(ThreadLocalRandom.current().nextInt(beneficial.size()));
            enemy.removePotionEffect(effect.getType());

            PotionEffect existing = shooter.getPotionEffect(effect.getType());
            int newAmplifier = existing != null ? Math.max(existing.getAmplifier(), effect.getAmplifier()) : effect.getAmplifier();
            int newDuration = existing != null && existing.getAmplifier() >= effect.getAmplifier()
                    ? Math.max(existing.getDuration(), effect.getDuration())
                    : effect.getDuration();
            shooter.addPotionEffect(new PotionEffect(effect.getType(), newDuration, newAmplifier,
                    effect.isAmbient(), effect.hasParticles(), effect.hasIcon()));
            stolen++;
        }
        shooter.sendMessage(Component.text(stolen == 0
                ? "Теневая Сделка не нашла положительных эффектов поблизости."
                : "Теневая Сделка украла эффектов: " + stolen, NamedTextColor.DARK_PURPLE));
        arrow.remove();
    }

    private boolean isShadowDealEnemy(Player shooter, LivingEntity entity) {
        if (!entity.isValid() || entity.isDead()) return false;
        if (entity instanceof Player other) {
            if (other.equals(shooter)) return false;
            if (other.getGameMode() == GameMode.CREATIVE || other.getGameMode() == GameMode.SPECTATOR) return false;
            if (isAshActive(other)) return false;
            return true;
        }
        return entity instanceof Enemy;
    }

    private BlockFace resolveBreakFace(Player player) {
        RayTraceResult ray = player.rayTraceBlocks(6.0D);
        if (ray != null && ray.getHitBlockFace() != null) {
            return ray.getHitBlockFace();
        }
        BlockFace cached = lastHitFace.get(player.getUniqueId());
        if (cached != null) return cached;
        float pitch = player.getLocation().getPitch();
        if (pitch > 45.0F) return BlockFace.UP;
        if (pitch < -45.0F) return BlockFace.DOWN;
        return player.getFacing().getOppositeFace();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block origin = event.getBlock();
        if (breakingSet.contains(origin)) return;

        Player player = event.getPlayer();
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) return;

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (CustomEnchant.DRILL.getLevel(tool) <= 0) return;
        if (!isDrillApplicable(tool.getType())) return;

        Material originType = origin.getType();
        float originHardness = originType.getHardness();
        if (originHardness <= 0.0F || !origin.isPreferredTool(tool)) return;

        BlockFace face = lastHitFace.getOrDefault(player.getUniqueId(), resolveBreakFace(player));

        int minX = 0, maxX = 0, minY = 0, maxY = 0, minZ = 0, maxZ = 0;
        if (face == BlockFace.UP || face == BlockFace.DOWN) {
            minX = -1; maxX = 1;
            minZ = -1; maxZ = 1;
        } else if (face == BlockFace.NORTH || face == BlockFace.SOUTH) {
            minX = -1; maxX = 1;
            minY = -1; maxY = 1;
        } else if (face == BlockFace.EAST || face == BlockFace.WEST) {
            minZ = -1; maxZ = 1;
            minY = -1; maxY = 1;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == 0 && y == 0 && z == 0) continue;
                    ItemStack currentTool = player.getInventory().getItemInMainHand();
                    if (currentTool.getType().isAir() || CustomEnchant.DRILL.getLevel(currentTool) <= 0) return;

                    Block target = origin.getRelative(x, y, z);
                    Material targetType = target.getType();
                    if (targetType.isAir() || target.isLiquid() || UNBREAKABLE.contains(targetType)) continue;
                    float targetHardness = targetType.getHardness();
                    if (targetHardness < 0.0F) continue;
                    // Prevent instant-mining high-hardness blocks (e.g. Obsidian / Ancient Debris) via soft blocks
                    if (targetHardness > originHardness * 3.5F && targetHardness > originHardness + 6.0F) continue;
                    if (!target.isPreferredTool(currentTool)) continue;

                    // Use the server's normal player break path so protection plugins,
                    // drops, experience and tool durability match ordinary mining.
                    breakingSet.add(target);
                    try {
                        player.breakBlock(target);
                    } finally {
                        breakingSet.remove(target);
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTridentLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Trident trident)) return;
        if (trident.getShooter() instanceof Player shooter && isAshActive(shooter)) {
            event.setCancelled(true);
            return;
        }

        ItemStack tridentItem = trident.getItemStack();
        if (tridentItem == null || tridentItem.getType() != Material.TRIDENT) return;

        int pullLvl = CustomEnchant.PULL.getLevel(tridentItem);
        if (pullLvl > 0) {
            trident.getPersistentDataContainer().set(tridentPullKey, PersistentDataType.INTEGER, pullLvl);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player attacker && isAshActive(attacker)) {
            event.setCancelled(true);
            return;
        }
        if (event.getEntity() instanceof LivingEntity victim) {
            if (victim instanceof Player p && isAshActive(p)) return;

            if (event.getDamager() instanceof Player attacker
                    && (event.getCause() == EntityDamageEvent.DamageCause.ENTITY_ATTACK
                    || event.getCause() == EntityDamageEvent.DamageCause.ENTITY_SWEEP_ATTACK)) {
                ItemStack weapon = attacker.getInventory().getItemInMainHand();
                int pullLvl = CustomEnchant.PULL.getLevel(weapon);
                if (pullLvl > 0 && victim.getLocation().distanceSquared(attacker.getLocation()) >= 0.64D) {
                    pullEntity(victim, attacker, pullLvl);
                }
            } else if (event.getDamager() instanceof Trident trident
                    && trident.getShooter() instanceof Player shooter
                    && !victim.equals(shooter)) {
                Integer pullLvl = trident.getPersistentDataContainer().get(tridentPullKey, PersistentDataType.INTEGER);
                if (pullLvl != null && pullLvl > 0) {
                    pullEntity(victim, shooter, pullLvl);
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChestplateCustomEnchantsDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player defender) || isAshActive(defender)) return;
        if (isUnpreventableDeathCause(event.getCause())) return;

        UUID id = defender.getUniqueId();
        if (applyingDelayedDamage.contains(id)) return;

        ItemStack chest = defender.getInventory().getChestplate();
        if (chest == null || chest.getType().isAir()) return;

        EntityDamageEvent.DamageCause cause = event.getCause();
        long now = System.currentTimeMillis();

        // 1. ADAPTATION: Check active immunity
        int adaptLvl = CustomEnchant.ADAPTATION.getLevel(chest);
        if (adaptLvl > 0) {
            Map<EntityDamageEvent.DamageCause, Long> immunities = adaptationImmunities.get(id);
            if (immunities != null) {
                Long expiresAt = immunities.get(cause);
                if (expiresAt != null) {
                    if (now < expiresAt) {
                        event.setCancelled(true);
                        defender.playSound(defender.getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.9F, 1.5F);
                        defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add(0, 1.1, 0), 8, 0.25, 0.3, 0.25, 0.05);
                        long remainingSec = (expiresAt - now + 999L) / 1000L;
                        defender.sendActionBar(Component.text("✦ Адаптация: Заблокирован урон [" + formatCause(cause) + "] (" + remainingSec + " сек.)", NamedTextColor.AQUA));
                        return;
                    } else {
                        immunities.remove(cause);
                    }
                }
            }
        }

        // 2. ADAPTATION: Check cooldown & track hits per damage cause
        if (adaptLvl > 0 && event.getDamage() > 0.0D) {
            Long cdUntil = adaptationCooldowns.get(id);
            if (cdUntil != null) {
                if (now < cdUntil) {
                    long remCd = (cdUntil - now + 999L) / 1000L;
                    defender.sendActionBar(Component.text("⏳ Адаптация на перезарядке: " + remCd + " сек.", NamedTextColor.RED));
                } else {
                    adaptationCooldowns.remove(id);
                }
            }

            if (!adaptationCooldowns.containsKey(id)) {
                Map<EntityDamageEvent.DamageCause, AdaptationCauseTracker> playerTrackers =
                        adaptationHitTrackers.computeIfAbsent(id, k -> new HashMap<>());
                AdaptationCauseTracker tracker = playerTrackers.computeIfAbsent(cause, k -> new AdaptationCauseTracker());

                if (now - tracker.lastHitMillis > 20_000L) {
                    tracker.hits = 1;
                } else {
                    tracker.hits++;
                }
                tracker.lastHitMillis = now;

                int neededHits = (adaptLvl >= 2) ? 8 : 12;
                long immunityDuration = (adaptLvl >= 2) ? 30_000L : 15_000L;

                if (tracker.hits >= neededHits) {
                    tracker.hits = 0;
                    playerTrackers.clear();

                    adaptationImmunities.computeIfAbsent(id, k -> new HashMap<>()).put(cause, now + immunityDuration);
                    adaptationCooldowns.put(id, now + immunityDuration + 30_000L);

                    int sec = (int) (immunityDuration / 1000L);
                    defender.sendMessage(Component.text("✦ Адаптация: Получен иммунитет к типу урона ["
                            + formatCause(cause) + "] на " + sec + " сек.! (Перезарядка: 30 сек.)", NamedTextColor.GOLD));
                    defender.playSound(defender.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0F, 1.2F);
                    defender.playSound(defender.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.8F, 1.6F);
                    defender.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, defender.getLocation().add(0, 1, 0), 20, 0.3, 0.5, 0.3, 0.1);
                } else {
                    defender.sendActionBar(Component.text("✦ Адаптация [" + formatCause(cause) + "]: "
                            + tracker.hits + "/" + neededHits + " ударов", NamedTextColor.YELLOW));
                }
            }
        }

        // 3. RESILIENCE: Delay damage (Lvl 1: 20%, Lvl 2: 35%)
        int resLvl = CustomEnchant.RESILIENCE.getLevel(chest);
        if (resLvl > 0 && event.getDamage() > 0.0D) {
            double delayFraction = (resLvl >= 2) ? 0.35D : 0.20D;
            double delayedAmount = event.getDamage() * delayFraction;
            event.setDamage(event.getDamage() * (1.0D - delayFraction));

            addResilienceDamage(defender, delayedAmount);
            defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add(0, 1.2, 0), 4, 0.2, 0.2, 0.2, 0.02);
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onResilienceGoldenAppleConsume(PlayerItemConsumeEvent event) {
        Material type = event.getItem().getType();
        if (type == Material.GOLDEN_APPLE || type == Material.ENCHANTED_GOLDEN_APPLE) {
            clearResilienceDamage(event.getPlayer(), true);
        }
    }

    private void addResilienceDamage(Player player, double delayedAmount) {
        if (delayedAmount <= 0.001D) return;
        UUID id = player.getUniqueId();
        List<DelayedDamageInstance> instances = playerDelayedDamages.computeIfAbsent(id, k -> new ArrayList<>());
        // 6 intervals of 10 ticks = 60 ticks = 3.0 seconds
        instances.add(new DelayedDamageInstance(delayedAmount, 6));

        if (!resilienceTasks.containsKey(id)) {
            BukkitTask task = new BukkitRunnable() {
                @Override
                public void run() {
                    processResilienceTick(id);
                }
            }.runTaskTimer(this, 10L, 10L);
            resilienceTasks.put(id, task);
        }
    }

    private void processResilienceTick(UUID id) {
        Player player = Bukkit.getPlayer(id);
        if (player == null || !player.isOnline() || player.isDead()) {
            clearResilienceDamageDirect(id);
            return;
        }

        List<DelayedDamageInstance> instances = playerDelayedDamages.get(id);
        if (instances == null || instances.isEmpty()) {
            clearResilienceDamageDirect(id);
            return;
        }

        double tickDamage = 0.0D;
        var it = instances.iterator();
        while (it.hasNext()) {
            DelayedDamageInstance inst = it.next();
            tickDamage += inst.damagePerInterval;
            inst.intervalsLeft--;
            if (inst.intervalsLeft <= 0) {
                it.remove();
            }
        }

        if (instances.isEmpty()) {
            clearResilienceDamageDirect(id);
        }

        if (tickDamage > 0.0001D && player.isOnline() && !player.isDead()) {
            applyingDelayedDamage.add(id);
            try {
                player.setNoDamageTicks(0);
                player.damage(tickDamage);
                player.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR,
                        player.getLocation().add(0, 1.0, 0), 2, 0.2, 0.2, 0.2, 0.02);
            } finally {
                applyingDelayedDamage.remove(id);
            }
        }
    }

    private void clearResilienceDamage(Player player, boolean sendFeedback) {
        if (player == null) return;
        UUID id = player.getUniqueId();
        boolean hadDamage = playerDelayedDamages.containsKey(id) && !playerDelayedDamages.get(id).isEmpty();
        clearResilienceDamageDirect(id);

        if (hadDamage && sendFeedback && player.isOnline()) {
            player.sendMessage(Component.text("✦ Стойкость: отложенный урон сброшен золотым яблоком!", NamedTextColor.GREEN));
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 1.0F, 1.4F);
            player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0, 1.2, 0), 6, 0.3, 0.3, 0.3, 0.05);
        }
    }

    private void clearResilienceDamageDirect(UUID id) {
        BukkitTask task = resilienceTasks.remove(id);
        if (task != null) {
            task.cancel();
        }
        playerDelayedDamages.remove(id);
    }

    private String formatCause(EntityDamageEvent.DamageCause cause) {
        if (cause == null) return "Неизвестный";
        return switch (cause) {
            case ENTITY_ATTACK, ENTITY_SWEEP_ATTACK -> "Ближний бой";
            case PROJECTILE -> "Снаряды";
            case FIRE, FIRE_TICK -> "Огонь";
            case LAVA -> "Лава";
            case FALL -> "Падение";
            case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> "Взрывы";
            case MAGIC -> "Магия";
            case WITHER -> "Иссушение";
            case POISON -> "Яд";
            case THORNS -> "Шипы";
            case DRAGON_BREATH -> "Дыхание дракона";
            case FREEZE -> "Замерзание";
            case LIGHTNING -> "Молния";
            case FALLING_BLOCK -> "Падающие блоки";
            case FLY_INTO_WALL -> "Удар о стену";
            case HOT_FLOOR -> "Магма";
            case CAMPFIRE -> "Костёр";
            case CRAMMING -> "Сдавливание";
            case DROWNING -> "Утопление";
            case STARVATION -> "Голод";
            case SONIC_BOOM -> "Звуковой удар";
            case CONTACT -> "Кактус";
            case SUFFOCATION -> "Удушение";
            default -> cause.name();
        };
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onJackalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player defender) || isAshActive(defender)) return;
        if (isUnpreventableDeathCause(event.getCause())) return;
        if (applyingDelayedDamage.contains(defender.getUniqueId())) return;

        ItemStack[] armor = defender.getInventory().getArmorContents();
        if (armor.length < 4) return;

        int minLevel = Integer.MAX_VALUE;
        for (ItemStack piece : armor) {
            if (piece == null || piece.getType().isAir()) return;
            int lvl = CustomEnchant.JACKAL.getLevel(piece);
            if (lvl <= 0) return;
            minLevel = Math.min(minLevel, lvl);
        }

        AttributeInstance maxHpAttr = defender.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHpAttr != null ? maxHpAttr.getValue() : 20.0D;
        if (event.getFinalDamage() < maxHealth * HEAVY_DAMAGE_RATIO) return;

        double reduction = switch (minLevel) {
            case 1 -> 0.10D;
            case 2 -> 0.15D;
            case 3 -> 0.30D;
            case 4 -> 0.60D;
            case 5 -> 0.85D;
            default -> 0.0D;
        };
        if (reduction <= 0.0D) return;

        event.setDamage(event.getDamage() * (1.0D - reduction));
        damageArmorByFraction(defender, JACKAL_DURABILITY_LOSS);
    }

    private void damageArmorByFraction(Player player, double fraction) {
        ItemStack[] armor = player.getInventory().getArmorContents();
        // ВАЖНО: getArmorContents() возвращает [0]=BOOTS(36), [1]=LEGGINGS(37), [2]=CHESTPLATE(38), [3]=HELMET(39)!
        for (int i = 0; i < armor.length; i++) {
            ItemStack piece = armor[i];
            if (piece == null || piece.getType().isAir()) continue;

            ItemMeta meta = piece.getItemMeta();
            if (meta == null || meta.isUnbreakable() || !(meta instanceof Damageable dmg)) continue;

            int max = piece.getType().getMaxDurability();
            if (max <= 0) continue;

            int current = dmg.getDamage();
            int remaining = max - current;
            if (remaining <= 0) {
                armor[i] = null;
                continue;
            }

            int unbreaking = piece.getEnchantmentLevel(Enchantment.UNBREAKING);
            double chanceToDamage = 0.6D + (0.4D / (unbreaking + 1.0D));
            int rawLoss = Math.max(1, (int) Math.ceil(max * fraction));
            int actualLoss = 0;
            for (int d = 0; d < rawLoss; d++) {
                if (ThreadLocalRandom.current().nextDouble() < chanceToDamage) {
                    actualLoss++;
                }
            }
            if (actualLoss <= 0) continue;

            int newDamage = current + actualLoss;
            if (newDamage >= max) {
                armor[i] = null;
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
            } else {
                dmg.setDamage(newDamage);
                piece.setItemMeta(meta);
            }
        }
        player.getInventory().setArmorContents(armor);
    }

    private void pullEntity(LivingEntity victim, Player attacker, int level) {
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!victim.isValid() || !attacker.isOnline()) return;
            if (!victim.getWorld().equals(attacker.getWorld())) return;

            Vector dir = attacker.getLocation().toVector().subtract(victim.getLocation().toVector());
            if (dir.lengthSquared() < 0.0001D) return;

            double mult = (level >= 2) ? 1.5D : 0.85D;
            Vector vel = dir.normalize().multiply(mult);
            vel.setY(Math.max(0.35D, Math.min(1.2D, vel.getY() + 0.25D)));
            victim.setVelocity(vel);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        if (isAshActive(event.getEnchanter())) {
            event.setCancelled(true);
            return;
        }
        ItemStack item = event.getItem();
        if (item.getType().isAir()) return;

        // If the vanilla enchanting table already rolled one of our registered custom enchantments,
        // ensure DRILL and GRAVEDIGGER never coexist and let vanilla apply them natively.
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
        boolean isBook = item.getType() == Material.BOOK;

        record Candidate(CustomEnchant enchant, int level) {}
        List<Candidate> rolled = new ArrayList<>();

        if ((isDrillApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 100.0D)) {
            rolled.add(new Candidate(CustomEnchant.DRILL, 1));
        }

        if ((isPullApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 90.0D)) {
            int lvl = (cost >= 25 && rnd.nextDouble() < 0.35D) ? 2 : 1;
            rolled.add(new Candidate(CustomEnchant.PULL, lvl));
        }

        if ((isJackalApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 80.0D)) {
            int lvl;
            if (cost >= 30 && rnd.nextDouble() < 0.25D) {
                lvl = 3;
            } else if (cost >= 20 && rnd.nextDouble() < 0.45D) {
                lvl = 2;
            } else {
                lvl = 1;
            }
            rolled.add(new Candidate(CustomEnchant.JACKAL, lvl));
        }

        if ((isAshApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 150.0D)) {
            rolled.add(new Candidate(CustomEnchant.ASH, 1));
        }

        if ((isGravediggerApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 100.0D)) {
            rolled.add(new Candidate(CustomEnchant.GRAVEDIGGER, 1));
        }

        if ((isShadowDealApplicable(item.getType()) || isBook) && rnd.nextDouble() < (cost / 140.0D)) {
            rolled.add(new Candidate(CustomEnchant.SHADOW_DEAL, 1));
        }

        if (rolled.isEmpty()) return;

        Candidate chosen = rolled.get(rnd.nextInt(rolled.size()));
        Enchantment chosenBukkit = chosen.enchant().getEnchantment();
        if (chosenBukkit != null) {
            for (Enchantment existing : toAdd.keySet()) {
                if (chosenBukkit.conflictsWith(existing)) return;
            }
            toAdd.put(chosenBukkit, chosen.level());
        } else {
            chosen.enchant().apply(item, chosen.level());
        }
    }

    private boolean hasConflictingVanillaEnchant(ItemMeta targetMeta, Enchantment candidate) {
        Map<Enchantment, Integer> existing = (targetMeta instanceof EnchantmentStorageMeta esm)
                ? esm.getStoredEnchants()
                : targetMeta.getEnchants();
        for (Enchantment ench : existing.keySet()) {
            if (!ench.equals(candidate) && candidate.conflictsWith(ench)) {
                return true;
            }
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);

        if (first == null || first.getType().isAir() || first.getAmount() > 1) return;
        if (second == null || second.getType().isAir()) return;

        // Migrate any legacy PDC items in-place so the anvil sees real Enchantments
        migrateLegacyItem(first);
        migrateLegacyItem(second);

        boolean leftBook = first.getType() == Material.ENCHANTED_BOOK;
        boolean rightBook = second.getType() == Material.ENCHANTED_BOOK;
        boolean sameItems = !leftBook && !rightBook && first.getType() == second.getType();

        // Нельзя прикладывать предмет справа к книге слева (если только оба не книги)
        if (leftBook && !rightBook) return;
        if (!rightBook && !sameItems) return;

        ItemMeta firstMeta = first.getItemMeta();
        ItemMeta secondMeta = second.getItemMeta();
        if (firstMeta == null || secondMeta == null) return;

        ItemStack vanillaResult = event.getResult();
        boolean hasVanillaResult = vanillaResult != null && !vanillaResult.getType().isAir();
        ItemStack result = hasVanillaResult ? vanillaResult.clone() : first.clone();

        int fallbackCost = 0;
        if (!hasVanillaResult) {
            ItemMeta resultMeta = result.getItemMeta();
            if (resultMeta == null) return;

            String renameText = event.getView().getRenameText();
            if (renameText != null && !renameText.isBlank()) {
                String currentPlain = resultMeta.hasDisplayName() && resultMeta.displayName() != null
                        ? PlainTextComponentSerializer.plainText().serialize(resultMeta.displayName())
                        : "";
                if (!renameText.equals(currentPlain)) {
                    resultMeta.displayName(Component.text(renameText));
                    fallbackCost += 1;
                }
            }

            Map<Enchantment, Integer> sourceVanilla = new HashMap<>();
            if (secondMeta instanceof EnchantmentStorageMeta esm) {
                sourceVanilla.putAll(esm.getStoredEnchants());
            } else {
                sourceVanilla.putAll(secondMeta.getEnchants());
            }

            for (Map.Entry<Enchantment, Integer> e : sourceVanilla.entrySet()) {
                Enchantment ench = e.getKey();
                if (!leftBook && !ench.canEnchantItem(result)) continue;
                if (hasConflictingVanillaEnchant(resultMeta, ench)) continue;
                int baseLvl = (resultMeta instanceof EnchantmentStorageMeta resEsm)
                        ? resEsm.getStoredEnchantLevel(ench)
                        : resultMeta.getEnchantLevel(ench);
                int srcLvl = e.getValue();
                int newLvl = (baseLvl > 0 && baseLvl == srcLvl)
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
            if (lvl1 == 0 && lvl2 == 0) continue;

            if (!leftBook && !isEnchantApplicable(enchant, first.getType())) continue;

            // If the first item already has a conflicting custom enchant (e.g. DRILL vs GRAVEDIGGER),
            // keep the first item's enchant and reject the conflicting enchant from the second item.
            if (lvl1 == 0 && hasConflictingCustomEnchant(first, enchant)) {
                ItemMeta cleanMeta = result.getItemMeta();
                if (cleanMeta != null && enchant.remove(cleanMeta)) {
                    result.setItemMeta(cleanMeta);
                }
                continue;
            }
            if (lvl1 == 0 && hasConflictingCustomEnchant(result, enchant)) {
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

        // Ensure DRILL and GRAVEDIGGER never both remain on the anvil result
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

        // If the second item only had a conflicting custom enchantment and nothing changed on result,
        // cancel the output so the anvil does not eat the second item for nothing.
        if (sameMaterialsAndEnchantments(first, result) && sameDisplayName(first, result) && !isDamagedRepair(first, second, result)) {
            event.setResult(null);
            return;
        }

        if (!hasVanillaResult && !secondContributedCustom) {
            return;
        }

        if (customAppliedToResult) {
            event.setResult(result);
            int baseCost = hasVanillaResult ? Math.max(0, event.getView().getRepairCost()) : fallbackCost;
            int finalCost = Math.max(1, baseCost + customCostAdded);
            event.getView().setRepairCost(finalCost);
        }
    }

    private boolean sameMaterialsAndEnchantments(ItemStack a, ItemStack b) {
        if (a.getType() != b.getType()) return false;
        ItemMeta ma = a.getItemMeta();
        ItemMeta mb = b.getItemMeta();
        if (ma == null || mb == null) return ma == mb;
        if (ma instanceof EnchantmentStorageMeta ea && mb instanceof EnchantmentStorageMeta eb) {
            if (!ea.getStoredEnchants().equals(eb.getStoredEnchants())) return false;
        } else if (!ma.getEnchants().equals(mb.getEnchants())) {
            return false;
        }
        for (CustomEnchant ce : CustomEnchant.values()) {
            if (ce.getLevel(a) != ce.getLevel(b)) return false;
        }
        return true;
    }

    private boolean sameDisplayName(ItemStack a, ItemStack b) {
        ItemMeta ma = a.getItemMeta();
        ItemMeta mb = b.getItemMeta();
        if (ma == null || mb == null) return ma == mb;
        Component da = ma.hasDisplayName() ? ma.displayName() : null;
        Component db = mb.hasDisplayName() ? mb.displayName() : null;
        return java.util.Objects.equals(da, db);
    }

    private boolean isDamagedRepair(ItemStack first, ItemStack second, ItemStack result) {
        if (first.getType() != second.getType()) return false;
        if (first.getItemMeta() instanceof Damageable d1 && result.getItemMeta() instanceof Damageable dr) {
            return dr.getDamage() < d1.getDamage();
        }
        return false;
    }

    private boolean hasAnyLegacyCustomEnchant(ItemStack item) {
        if (item == null || item.getType().isAir() || !item.hasItemMeta()) return false;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return false;
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        for (CustomEnchant ce : CustomEnchant.values()) {
            if (pdc.has(ce.key(), PersistentDataType.INTEGER)) return true;
        }
        return false;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        GrindstoneInventory inv = event.getInventory();
        ItemStack result = event.getResult();

        // Если на старом предмете были только legacy PDC/lore чары, ванильное точило могло не создать результат
        if (result == null || result.getType().isAir()) {
            ItemStack top = inv.getUpperItem();
            ItemStack bottom = inv.getLowerItem();
            ItemStack single = (top != null && !top.getType().isAir() && (bottom == null || bottom.getType().isAir())) ? top
                    : ((bottom != null && !bottom.getType().isAir() && (top == null || top.getType().isAir())) ? bottom : null);
            if (single == null || !hasAnyLegacyCustomEnchant(single)) return;
            result = single.clone();
        } else {
            if (!hasAnyLegacyCustomEnchant(inv.getUpperItem()) && !hasAnyLegacyCustomEnchant(inv.getLowerItem())) {
                return;
            }
            result = result.clone();
        }

        ItemMeta meta = result.getItemMeta();
        if (meta == null) return;

        boolean changed = false;
        for (CustomEnchant enchant : CustomEnchant.values()) {
            if (enchant.remove(meta)) {
                changed = true;
            }
        }

        if (changed) {
            if (meta instanceof Repairable repairable) {
                repairable.setRepairCost(0);
            }
            boolean hasVanillaEnchants = !meta.getEnchants().isEmpty()
                    || (meta instanceof EnchantmentStorageMeta esm && !esm.getStoredEnchants().isEmpty());
            if (!hasVanillaEnchants) {
                meta.setEnchantmentGlintOverride(null);
            }
            result.setItemMeta(meta);
            if (result.getType() == Material.ENCHANTED_BOOK && !hasVanillaEnchants) {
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
    }

    private static boolean isDrillApplicable(Material m) {
        String name = m.name();
        return name.endsWith("_PICKAXE") || name.endsWith("_SHOVEL");
    }

    private static boolean isPullApplicable(Material m) {
        if (m.name().equals("MACE")) return false;
        String name = m.name();
        return name.endsWith("_SWORD") || name.endsWith("_AXE") || m == Material.TRIDENT;
    }

    private static boolean isJackalApplicable(Material m) {
        String name = m.name();
        return name.endsWith("_HELMET") || name.endsWith("_CHESTPLATE") || name.endsWith("_LEGGINGS") || name.endsWith("_BOOTS");
    }

    private static boolean isAshApplicable(Material m) {
        return m.name().endsWith("_CHESTPLATE");
    }

    private static boolean isGravediggerApplicable(Material m) {
        return m.name().endsWith("_SHOVEL");
    }

    private static boolean isShadowDealApplicable(Material m) {
        return m == Material.BOW || m.name().endsWith("_BOW");
    }

    private boolean isEnchantApplicable(CustomEnchant enchant, Material m) {
        return switch (enchant) {
            case DRILL -> isDrillApplicable(m);
            case PULL -> isPullApplicable(m);
            case JACKAL -> isJackalApplicable(m);
            case ASH, ADAPTATION, RESILIENCE -> isAshApplicable(m);
            case GRAVEDIGGER -> isGravediggerApplicable(m);
            case SHADOW_DEAL -> isShadowDealApplicable(m);
        };
    }
}

package me.fokend.customenchants;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.attribute.AttributeModifier.Operation;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.block.DoubleChest;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Display.Billboard;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryMoveItemEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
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
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.LootTables;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

// тут всё в одной куче. зато ctrl+f работает
public final class FokendCustomEnchants extends JavaPlugin implements Listener {
    private static final long ASH_DURATION_MILLIS = 10_000L;
    private static final long ASH_COOLDOWN_MILLIS = 600_000L;
    private static final double HEAVY_DAMAGE_RATIO = 0.3;
    private static final double JACKAL_DURABILITY_LOSS = 0.17;

    private static final Set<Material> UNBREAKABLE = EnumSet.of(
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
            Material.LIGHT);

    private static final Set<Material> GRAVEDIGGER_BLOCKS = EnumSet.of(
            Material.DIRT,
            Material.GRASS_BLOCK,
            Material.COARSE_DIRT,
            Material.ROOTED_DIRT,
            Material.PODZOL,
            Material.MYCELIUM,
            Material.MUD,
            Material.DIRT_PATH,
            Material.FARMLAND,
            Material.CLAY,
            Material.SAND,
            Material.RED_SAND,
            Material.GRAVEL,
            Material.SOUL_SAND,
            Material.SOUL_SOIL,
            Material.SUSPICIOUS_SAND,
            Material.SUSPICIOUS_GRAVEL);

    private static FokendCustomEnchants instance;

    private NamespacedKey tridentPullKey;
    private NamespacedKey shadowDealArrowKey;
    private NamespacedKey shadowDealCooldownKey;
    private NamespacedKey ashActiveKey;
    private NamespacedKey ashExpiresKey;
    private NamespacedKey ashCooldownKey;
    private NamespacedKey ashPendingKey;
    private NamespacedKey gravediggerChestKey;
    private NamespacedKey duelistSpeedKey;
    private NamespacedKey bracingKbKey;
    private NamespacedKey bracingSpeedKey;

    private AnvilGrindstoneListener anvilGrindstone;

    private final Map<UUID, BlockFace> lastHitFace = new HashMap<>();
    private final Map<UUID, BukkitTask> ashTasks = new HashMap<>();
    private final Map<UUID, Long> recentReviveClickTick = new HashMap<>();
    private final Set<UUID> executingAshDeath = new HashSet<>();
    private final Set<Block> breakingSet = new HashSet<>();
    private final Set<String> placedGravediggerBlocks = new HashSet<>();
    private final Set<String> pendingGravediggerChests = new HashSet<>();
    private final Map<UUID, Map<DamageCause, AdaptationCauseTracker>> adaptationHitTrackers = new HashMap<>();
    private final Map<UUID, Map<DamageCause, Long>> adaptationImmunities = new HashMap<>();
    private final Map<UUID, Long> adaptationCooldowns = new HashMap<>();
    private final Map<UUID, List<DelayedDamageInstance>> playerDelayedDamages = new HashMap<>();
    private final Map<UUID, BukkitTask> resilienceTasks = new HashMap<>();
    private final Set<UUID> applyingDelayedDamage = new HashSet<>();
    private final Map<UUID, Long> duelistCombatUntil = new HashMap<>();
    private final Map<UUID, Long> gravityLeapCooldowns = new HashMap<>();
    private final Map<UUID, Long> gravityLeapFallImmunity = new HashMap<>();
    private final Map<UUID, Map<UUID, TextDisplay>> scannerDisplays = new HashMap<>();

    private long customTickCounter;
    private BukkitTask customEnchantsTickTask;

    @Override
    public void onEnable() {
        instance = this;
        String ns = CustomEnchantsBootstrap.NAMESPACE;
        this.tridentPullKey = new NamespacedKey(ns, "trident_pull_lvl");
        this.shadowDealArrowKey = new NamespacedKey(ns, "shadow_deal_arrow");
        this.shadowDealCooldownKey = new NamespacedKey(ns, "shadow_deal_cooldown");
        this.ashActiveKey = new NamespacedKey(ns, "ash_active");
        this.ashExpiresKey = new NamespacedKey(ns, "ash_expires");
        this.ashCooldownKey = new NamespacedKey(ns, "ash_cooldown");
        this.ashPendingKey = new NamespacedKey(ns, "ash_pending");
        this.gravediggerChestKey = new NamespacedKey(ns, "gravedigger_chest");
        this.duelistSpeedKey = new NamespacedKey(ns, "duelist_attack_speed");
        this.bracingKbKey = new NamespacedKey(ns, "bracing_knockback_resistance");
        this.bracingSpeedKey = new NamespacedKey(ns, "bracing_movement_speed");

        this.anvilGrindstone = new AnvilGrindstoneListener(this);
        this.customEnchantsTickTask = Bukkit.getScheduler().runTaskTimer(this, this::onCustomEnchantsTick, 2L, 2L);
        this.getServer().getPluginManager().registerEvents(this, this);
        this.getServer().getPluginManager().registerEvents(this.anvilGrindstone, this);

        CustomEnchantsCommand command = new CustomEnchantsCommand();
        this.registerCommand("ce", "Custom Enchants Command", List.of("customenchants", "customenchant"), command);

        for (Player player : Bukkit.getOnlinePlayers()) {
            this.anvilGrindstone.migratePlayerInventory(player);
            if (isAshActive(player)) {
                long expires = player.getPersistentDataContainer().getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
                if (expires <= System.currentTimeMillis()) {
                    endAshByDeath(player);
                } else {
                    scheduleAshTask(player);
                }
            }
        }

        this.getLogger().info("FokendCustomEnchants enabled (" + CustomEnchant.values().length + " custom enchantments).");
    }

    @Override
    public void onDisable() {
        for (BukkitTask task : this.ashTasks.values()) {
            if (task != null) {
                task.cancel();
            }
        }
        this.ashTasks.clear();

        for (BukkitTask task : this.resilienceTasks.values()) {
            if (task != null) {
                task.cancel();
            }
        }
        this.resilienceTasks.clear();
        this.playerDelayedDamages.clear();
        this.applyingDelayedDamage.clear();
        this.adaptationHitTrackers.clear();
        this.adaptationImmunities.clear();
        this.adaptationCooldowns.clear();
        this.lastHitFace.clear();
        this.recentReviveClickTick.clear();
        this.executingAshDeath.clear();
        this.breakingSet.clear();
        this.placedGravediggerBlocks.clear();
        this.pendingGravediggerChests.clear();

        if (this.customEnchantsTickTask != null) {
            this.customEnchantsTickTask.cancel();
            this.customEnchantsTickTask = null;
        }

        for (Map<UUID, TextDisplay> displays : this.scannerDisplays.values()) {
            for (TextDisplay td : displays.values()) {
                if (td != null && td.isValid()) {
                    td.remove();
                }
            }
        }
        this.scannerDisplays.clear();

        for (Player player : Bukkit.getOnlinePlayers()) {
            clearPlayerTemporaryBuffs(player);
        }

        this.duelistCombatUntil.clear();
        this.gravityLeapCooldowns.clear();
        this.gravityLeapFallImmunity.clear();
        instance = null;
    }

    public static FokendCustomEnchants getInstance() {
        return instance;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        this.lastHitFace.remove(id);
        this.recentReviveClickTick.remove(id);
        cancelAshTask(id);
        this.adaptationHitTrackers.remove(id);
        this.adaptationImmunities.remove(id);
        this.adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
        this.gravityLeapFallImmunity.remove(id);
        clearScannerDisplaysForPlayer(id);
        clearPlayerTemporaryBuffs(event.getPlayer());
        this.duelistCombatUntil.remove(id);
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.anvilGrindstone.migratePlayerInventory(player);
        PersistentDataContainer data = player.getPersistentDataContainer();
        if (data.has(this.ashPendingKey, PersistentDataType.BYTE)) {
            data.remove(this.ashPendingKey);
            Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
        } else if (isAshActive(player)) {
            long expires = data.getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
            if (expires <= System.currentTimeMillis()) {
                endAshByDeath(player);
            } else {
                scheduleAshTask(player);
            }
        }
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

    // подменяем /enchant на лету. костыль? костыль. работает? работает
    private String rewriteVanillaEnchantCommand(String raw, boolean hasLeadingSlash) {
        String trimmed = raw.trim();
        String body = hasLeadingSlash && trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
        String[] parts = body.split("\\s+");
        if (parts.length < 3) {
            return null;
        }
        String cmd = parts[0].toLowerCase(Locale.ROOT);
        if (!cmd.equals("enchant") && !cmd.equals("minecraft:enchant")) {
            return null;
        }
        String enchToken = parts[2].toLowerCase(Locale.ROOT);
        String bareName;
        if (enchToken.startsWith("minecraft:")) {
            bareName = enchToken.substring("minecraft:".length());
        } else if (enchToken.contains(":")) {
            return null;
        } else {
            bareName = enchToken;
        }

        CustomEnchant matched = CustomEnchant.parse(bareName);
        if (matched == null) {
            return null;
        }
        parts[2] = CustomEnchantsBootstrap.NAMESPACE + ":" + matched.name().toLowerCase(Locale.ROOT);
        return (hasLeadingSlash ? "/" : "") + String.join(" ", parts);
    }

    // если записали в тетрадь то пепел не поможет, прости
    private boolean isDeathNoteExecution(Player player) {
        if (player == null) {
            return false;
        }
        if (player.hasMetadata("death_note_executing") || player.hasMetadata("death_note_kill")) {
            return true;
        }
        for (MetadataValue value : player.getMetadata("legendary_death_reason")) {
            String reason = value.asString().toLowerCase(Locale.ROOT);
            if (reason.contains("сердечного приступа") || reason.contains("death_note")) {
                return true;
            }
        }
        return false;
    }

    boolean isAshActive(Player player) {
        return player != null && player.getPersistentDataContainer().has(this.ashActiveKey, PersistentDataType.BYTE);
    }

    // ты умер но не совсем. подожди друга с яблоком
    private void beginAsh(Player player, long expiresAt) {
        if (player == null || !player.isOnline() || player.isDead()) {
            return;
        }
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(this.ashActiveKey, PersistentDataType.BYTE, (byte) 1);
        data.set(this.ashExpiresKey, PersistentDataType.LONG, expiresAt);
        player.setFireTicks(0);
        if (player.getHealth() > 1.0) {
            player.setHealth(1.0);
        }
        player.setVelocity(new Vector());
        player.closeInventory();
        player.sendMessage(Component.text(
                "Вы стали пеплом. У вас есть 10 секунд: пусть союзник кликнет по вам золотым яблоком.",
                NamedTextColor.GRAY));
        player.playSound(player.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 1.0F, 0.7F);
        scheduleAshTask(player);
    }

    private void scheduleAshTask(Player player) {
        UUID id = player.getUniqueId();
        cancelAshTask(id);
        this.ashTasks.put(id, Bukkit.getScheduler().runTaskTimer(this, () -> {
            if (!player.isOnline() || !isAshActive(player) || player.isDead()) {
                cancelAshTask(id);
                return;
            }
            long expiresAt = player.getPersistentDataContainer().getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
            if (System.currentTimeMillis() >= expiresAt) {
                endAshByDeath(player);
            } else {
                player.setFireTicks(0);
                player.setVelocity(new Vector());
                player.getWorld().spawnParticle(Particle.ASH, player.getLocation().add(0.0, 1.0, 0.0), 5, 0.22, 0.35, 0.22, 0.01);
            }
        }, 0L, 2L));
    }

    private void cancelAshTask(UUID id) {
        BukkitTask task = this.ashTasks.remove(id);
        if (task != null) {
            task.cancel();
        }
    }

    private void clearAsh(Player player) {
        cancelAshTask(player.getUniqueId());
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.remove(this.ashActiveKey);
        data.remove(this.ashExpiresKey);
        data.remove(this.ashPendingKey);
    }

    private void endAshByDeath(Player player) {
        UUID id = player.getUniqueId();
        clearAsh(player);
        if (!player.isDead()) {
            this.executingAshDeath.add(id);
            try {
                player.setHealth(0.0);
            } finally {
                this.executingAshDeath.remove(id);
            }
        }
    }

    private static boolean isUnpreventableDeathCause(DamageCause cause) {
        return cause == DamageCause.VOID || cause == DamageCause.KILL || cause == DamageCause.SUICIDE;
    }

    private static boolean hasUsableTotem(Player player, DamageCause cause) {
        if (isUnpreventableDeathCause(cause)) {
            return false;
        }
        PlayerInventory inv = player.getInventory();
        return inv.getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING
                || inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshLethalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (isDeathNoteExecution(player)) {
            return;
        }
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        if (isUnpreventableDeathCause(event.getCause())
                || player.getLocation().getY() < player.getWorld().getMinHeight()
                || hasUsableTotem(player, event.getCause())) {
            return;
        }
        if (CustomEnchant.ASH.getLevel(player.getInventory().getChestplate()) <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long cooldownUntil = player.getPersistentDataContainer().getOrDefault(this.ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil <= now && event.getFinalDamage() >= player.getHealth() + player.getAbsorptionAmount()) {
            event.setCancelled(true);
            player.getPersistentDataContainer().set(this.ashCooldownKey, PersistentDataType.LONG, now + ASH_COOLDOWN_MILLIS);
            beginAsh(player, now + ASH_DURATION_MILLIS);
        }
    }

    // запасной план если основной план обосрался. хп ставить ОБЯЗАТЕЛЬНО, иначе бегает живой труп с 0 хп
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAshDeathFallback(PlayerDeathEvent event) {
        Player player = event.getEntity();
        UUID id = player.getUniqueId();
        this.adaptationHitTrackers.remove(id);
        this.adaptationImmunities.remove(id);
        this.adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
        this.gravityLeapFallImmunity.remove(id);

        if (isDeathNoteExecution(player) || this.executingAshDeath.contains(id) || isAshActive(player)) {
            clearAsh(player);
            return;
        }
        EntityDamageEvent lastDamage = player.getLastDamageCause();
        if ((lastDamage != null && isUnpreventableDeathCause(lastDamage.getCause()))
                || player.getLocation().getY() < player.getWorld().getMinHeight()
                || CustomEnchant.ASH.getLevel(player.getInventory().getChestplate()) <= 0) {
            return;
        }
        long now = System.currentTimeMillis();
        long cooldownUntil = player.getPersistentDataContainer().getOrDefault(this.ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil <= now) {
            player.getPersistentDataContainer().set(this.ashCooldownKey, PersistentDataType.LONG, now + ASH_COOLDOWN_MILLIS);
            event.setCancelled(true);
            event.setReviveHealth(1.0);
            Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
        }
    }

    @EventHandler
    public void onAshRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        UUID id = player.getUniqueId();
        this.adaptationHitTrackers.remove(id);
        this.adaptationImmunities.remove(id);
        this.adaptationCooldowns.remove(id);
        clearResilienceDamageDirect(id);
        this.gravityLeapFallImmunity.remove(id);
        if (player.getPersistentDataContainer().has(this.ashPendingKey, PersistentDataType.BYTE)) {
            player.getPersistentDataContainer().remove(this.ashPendingKey);
            Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onAshDamageWhileFrozen(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (isDeathNoteExecution(player)) {
            return;
        }
        if (isAshActive(player) && !this.executingAshDeath.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!isAshActive(player)) {
            return;
        }
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }
        if (!from.getWorld().equals(to.getWorld())) {
            event.setCancelled(true);
            player.setVelocity(new Vector());
        } else if (from.distanceSquared(to) > 1.0E-4) {
            event.setTo(new Location(from.getWorld(), from.getX(), from.getY(), from.getZ(), to.getYaw(), to.getPitch()));
            player.setVelocity(new Vector());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshTeleport(PlayerTeleportEvent event) {
        if (!isAshActive(event.getPlayer())) {
            return;
        }
        TeleportCause cause = event.getCause();
        if (cause == TeleportCause.ENDER_PEARL
                || cause == TeleportCause.CONSUMABLE_EFFECT
                || cause == TeleportCause.NETHER_PORTAL
                || cause == TeleportCause.END_PORTAL
                || cause == TeleportCause.END_GATEWAY) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshDrop(PlayerDropItemEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshSwapHands(PlayerSwapHandItemsEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
        }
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
        Long reviveTick = this.recentReviveClickTick.get(player.getUniqueId());
        if (reviveTick != null && Bukkit.getCurrentTick() - reviveTick <= 2L) {
            event.setCancelled(true);
        }
    }

    // кормим пепел яблоком. не спрашивай
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshRevive(PlayerInteractEntityEvent event) {
        Player reviver = event.getPlayer();
        if (isAshActive(reviver)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getRightClicked() instanceof Player target)) {
            return;
        }
        if (isDeathNoteExecution(target)) {
            event.setCancelled(true);
            return;
        }
        if (!isAshActive(target) || target.isDead()) {
            return;
        }

        ItemStack held = event.getHand() == EquipmentSlot.HAND
                ? reviver.getInventory().getItemInMainHand()
                : reviver.getInventory().getItemInOffHand();
        if (held.getType() != Material.GOLDEN_APPLE && held.getType() != Material.ENCHANTED_GOLDEN_APPLE) {
            return;
        }

        event.setCancelled(true);
        this.recentReviveClickTick.put(reviver.getUniqueId(), (long) Bukkit.getCurrentTick());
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
        double maxHp = maxHealth == null ? 20.0 : maxHealth.getValue();
        double health = Math.max(1.0, maxHp / 2.0);
        target.setHealth(Math.min(health, maxHp));
        target.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target.getLocation().add(0.0, 1.0, 0.0), 30, 0.4, 0.6, 0.4);
        target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
        target.sendMessage(Component.text("Вас возродили золотым яблоком!", NamedTextColor.GOLD));
        reviver.sendMessage(Component.text("Вы вернули игрока к жизни.", NamedTextColor.GREEN));
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        Long reviveTick = this.recentReviveClickTick.get(player.getUniqueId());
        if (reviveTick != null
                && Bukkit.getCurrentTick() - reviveTick <= 1L
                && (event.getAction() == Action.RIGHT_CLICK_AIR || event.getAction() == Action.RIGHT_CLICK_BLOCK)) {
            event.setCancelled(true);
            return;
        }
        if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getBlockFace() != null) {
            this.lastHitFace.put(player.getUniqueId(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockDamage(BlockDamageEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
        } else if (event.getBlockFace() != null) {
            this.lastHitFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
        }
    }

    private static String blockKey(Block block) {
        return block.getWorld().getUID() + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }
        Block block = event.getBlockPlaced();
        if (block.getY() < 40 && GRAVEDIGGER_BLOCKS.contains(block.getType())) {
            if (this.placedGravediggerBlocks.size() > 20_000) {
                this.placedGravediggerBlocks.clear();
            }
            this.placedGravediggerBlocks.add(blockKey(block));
        }
    }

    // 0.5% на сундук. я копал 3 часа чтобы проверить
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravedigger(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (this.breakingSet.contains(block)) {
            return;
        }
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE
                || player.getGameMode() == GameMode.SPECTATOR
                || isAshActive(player)) {
            return;
        }
        if (this.placedGravediggerBlocks.remove(blockKey(block))) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (CustomEnchant.DRILL.getLevel(tool) > 0) {
            return;
        }
        if (CustomEnchant.GRAVEDIGGER.getLevel(tool) <= 0
                || block.getY() >= 40
                || !CustomEnchant.GRAVEDIGGER.isApplicable(tool.getType())
                || !GRAVEDIGGER_BLOCKS.contains(block.getType())) {
            return;
        }
        if (ThreadLocalRandom.current().nextDouble() < 0.005) {
            Location location = block.getLocation();
            Bukkit.getScheduler().runTaskLater(this, () -> createGravediggerChest(location, player), 1L);
        }
    }

    private void createGravediggerChest(Location location, Player player) {
        if (location.getWorld() == null
                || !location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)
                || !location.getBlock().getType().isAir()) {
            return;
        }
        Block block = location.getBlock();
        block.setType(Material.CHEST, false);
        if (!(block.getState() instanceof Chest chest)) {
            return;
        }
        chest.getPersistentDataContainer().set(this.gravediggerChestKey, PersistentDataType.BYTE, (byte) 1);
        chest.update(true, false);
        this.pendingGravediggerChests.add(blockKey(block));

        if (!(block.getState() instanceof Chest liveChest)) {
            return;
        }
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        LootTable table = LootTables.DESERT_PYRAMID.getLootTable();
        Collection<ItemStack> loot = table.populateLoot(rnd, new LootContext.Builder(location).build());
        liveChest.getBlockInventory().addItem(loot.toArray(new ItemStack[0]));

        int extraRolls = rnd.nextInt(2, 5);
        for (int i = 0; i < extraRolls; i++) {
            ItemStack bonus = rollValuableGravediggerLoot(rnd);
            if (bonus != null) {
                liveChest.getBlockInventory().addItem(bonus);
            }
        }

        location.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, location.clone().add(0.5, 0.7, 0.5), 8, 0.25, 0.2, 0.25, 0.01);
        location.getWorld().playSound(location, Sound.BLOCK_CHEST_LOCKED, 0.8F, 1.2F);
        if (player.isOnline()) {
            player.sendMessage(Component.text(
                    "Могильщик нашёл сундук с добычей! (45% шанс открыть без взрыва)",
                    NamedTextColor.GOLD));
        }
    }

    private static ItemStack rollValuableGravediggerLoot(ThreadLocalRandom rnd) {
        int roll = rnd.nextInt(100);
        if (roll < 20) {
            return new ItemStack(Material.DIAMOND, rnd.nextInt(1, 4));
        }
        if (roll < 38) {
            return new ItemStack(Material.EMERALD, rnd.nextInt(2, 6));
        }
        if (roll < 54) {
            return new ItemStack(Material.GOLD_INGOT, rnd.nextInt(3, 8));
        }
        if (roll < 70) {
            return new ItemStack(Material.IRON_INGOT, rnd.nextInt(4, 9));
        }
        if (roll < 82) {
            return new ItemStack(Material.GOLDEN_APPLE, rnd.nextInt(1, 3));
        }
        if (roll < 90) {
            return new ItemStack(Material.EXPERIENCE_BOTTLE, rnd.nextInt(3, 7));
        }
        if (roll < 95) {
            return new ItemStack(Material.NETHERITE_SCRAP, 1);
        }
        List<CustomEnchant> allowedLoot = Arrays.stream(CustomEnchant.values())
                .filter(e -> e != CustomEnchant.ADAPTATION && e != CustomEnchant.GRAVEDIGGER && e != CustomEnchant.GRAVITY_LEAP)
                .toList();
        CustomEnchant chosen = allowedLoot.get(rnd.nextInt(allowedLoot.size()));
        int chosenLvl = rnd.nextInt(1, chosen.getMaxLevel() + 1);
        return CustomEnchant.createEnchantedBook(chosen, chosenLvl);
    }

    private boolean isPendingGravediggerChest(Block block) {
        if (block == null || block.getType() != Material.CHEST) {
            return false;
        }
        if (this.pendingGravediggerChests.contains(blockKey(block))) {
            return true;
        }
        return block.getState() instanceof Chest chest
                && chest.getPersistentDataContainer().has(this.gravediggerChestKey, PersistentDataType.BYTE);
    }

    // двойной сундук смотрим с ДВУХ сторон. обходили, знаем
    private List<Block> pendingGravediggerBlocks(InventoryHolder holder) {
        List<Block> out = new ArrayList<>(2);
        if (holder instanceof Chest chest) {
            if (isPendingGravediggerChest(chest.getBlock())) {
                out.add(chest.getBlock());
            }
        } else if (holder instanceof DoubleChest dc) {
            for (InventoryHolder side : new InventoryHolder[]{dc.getLeftSide(false), dc.getRightSide(false)}) {
                if (side instanceof Chest chest && isPendingGravediggerChest(chest.getBlock())) {
                    out.add(chest.getBlock());
                }
            }
        }
        return out;
    }

    private void clearPendingGravediggerFlag(Block block) {
        this.pendingGravediggerChests.remove(blockKey(block));
        if (block.getState() instanceof Chest chest
                && chest.getPersistentDataContainer().has(this.gravediggerChestKey, PersistentDataType.BYTE)) {
            chest.getSnapshotInventory().setContents(chest.getBlockInventory().getContents());
            chest.getPersistentDataContainer().remove(this.gravediggerChestKey);
            chest.update(true, false);
        }
    }

    // сюрприз
    private void explodeGravediggerChest(Block block, Player player) {
        this.pendingGravediggerChests.remove(blockKey(block));
        if (block.getState() instanceof Chest chest) {
            chest.getBlockInventory().clear();
            chest.getSnapshotInventory().clear();
            chest.getPersistentDataContainer().remove(this.gravediggerChestKey);
            chest.update(true, false);
        }
        block.setType(Material.AIR, false);
        Location center = block.getLocation().add(0.5, 0.5, 0.5);
        block.getWorld().createExplosion(center, 3.0F, false, false);
        block.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, center, 1);
        block.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
        if (player != null && player.isOnline()) {
            player.sendMessage(Component.text("Не повезло! Сундук Могильщика взорвался!", NamedTextColor.RED));
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravediggerChestOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player player)) {
            return;
        }
        for (Block chestBlock : pendingGravediggerBlocks(event.getInventory().getHolder())) {
            if (ThreadLocalRandom.current().nextDouble() < 0.45) {
                clearPendingGravediggerFlag(chestBlock);
                player.playSound(chestBlock.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
                player.sendMessage(Component.text("Повезло! Сундук Могильщика успешно открыт!", NamedTextColor.GREEN));
            } else {
                event.setCancelled(true);
                explodeGravediggerChest(chestBlock, player);
                return;
            }
        }
    }

    @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
    public void onGravediggerChestBreakAttempt(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (!isPendingGravediggerChest(block)) {
            return;
        }
        Player player = event.getPlayer();
        if (ThreadLocalRandom.current().nextDouble() < 0.45) {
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
        if (!pendingGravediggerBlocks(event.getSource().getHolder()).isEmpty()) {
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

    // стреляешь в себя и тебе хорошо. дома не повторять
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShadowDealBow(EntityShootBowEvent event) {
        if (event.getEntity() instanceof Player shooter && isAshActive(shooter)) {
            event.setCancelled(true);
            return;
        }
        if (event.getEntity() instanceof Player
                && event.getProjectile() instanceof AbstractArrow arrow
                && !(arrow instanceof Trident)
                && CustomEnchant.SHADOW_DEAL.getLevel(event.getBow()) > 0) {
            arrow.getPersistentDataContainer().set(this.shadowDealArrowKey, PersistentDataType.BYTE, (byte) 1);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onShadowDealSelfDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof AbstractArrow arrow
                && arrow.getPersistentDataContainer().has(this.shadowDealArrowKey, PersistentDataType.BYTE)
                && arrow.getShooter() instanceof Player shooter
                && event.getEntity().equals(shooter)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onShadowDealHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof AbstractArrow arrow)
                || !arrow.getPersistentDataContainer().has(this.shadowDealArrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player shooter)
                || !shooter.equals(event.getHitEntity())) {
            return;
        }

        event.setCancelled(true);
        if (isAshActive(shooter)) {
            arrow.remove();
            return;
        }

        long now = System.currentTimeMillis();
        long readyAt = shooter.getPersistentDataContainer().getOrDefault(this.shadowDealCooldownKey, PersistentDataType.LONG, 0L);
        if (readyAt > now) {
            long remSec = Math.max(1L, (readyAt - now + 999L) / 1000L);
            shooter.sendMessage(Component.text("Теневая Сделка перезаряжается: " + remSec + " сек.", NamedTextColor.RED));
            arrow.remove();
            return;
        }

        shooter.getPersistentDataContainer().set(this.shadowDealCooldownKey, PersistentDataType.LONG, now + 40_000L);
        int stolen = 0;

        for (Entity nearby : shooter.getNearbyEntities(10.0, 10.0, 10.0)) {
            if (!(nearby instanceof LivingEntity enemy)
                    || !isShadowDealEnemy(shooter, enemy)
                    || enemy.getLocation().distanceSquared(shooter.getLocation()) > 100.0) {
                continue;
            }
            List<PotionEffect> beneficial = enemy.getActivePotionEffects().stream()
                    .filter(eff -> eff.getType().getCategory() == PotionEffectTypeCategory.BENEFICIAL)
                    .toList();
            if (beneficial.isEmpty()) {
                continue;
            }
            PotionEffect picked = beneficial.get(ThreadLocalRandom.current().nextInt(beneficial.size()));
            enemy.removePotionEffect(picked.getType());
            PotionEffect existing = shooter.getPotionEffect(picked.getType());
            int newAmplifier = existing != null ? Math.max(existing.getAmplifier(), picked.getAmplifier()) : picked.getAmplifier();
            int newDuration = existing != null && existing.getAmplifier() >= picked.getAmplifier()
                    ? Math.max(existing.getDuration(), picked.getDuration())
                    : picked.getDuration();
            shooter.addPotionEffect(new PotionEffect(
                    picked.getType(), newDuration, newAmplifier,
                    picked.isAmbient(), picked.hasParticles(), picked.hasIcon()));
            stolen++;
        }

        shooter.sendMessage(Component.text(
                stolen == 0 ? "Теневая Сделка не нашла положительных эффектов поблизости." : "Теневая Сделка украла эффектов: " + stolen,
                NamedTextColor.DARK_PURPLE));
        arrow.remove();
    }

    private boolean isShadowDealEnemy(Player shooter, LivingEntity entity) {
        if (!entity.isValid() || entity.isDead()) {
            return false;
        }
        if (entity instanceof Player other) {
            return !other.equals(shooter)
                    && other.getGameMode() != GameMode.CREATIVE
                    && other.getGameMode() != GameMode.SPECTATOR
                    && !isAshActive(other);
        }
        return entity instanceof Enemy;
    }

    private BlockFace resolveBreakFace(Player player) {
        RayTraceResult ray = player.rayTraceBlocks(6.0);
        if (ray != null && ray.getHitBlockFace() != null) {
            return ray.getHitBlockFace();
        }
        BlockFace cached = this.lastHitFace.get(player.getUniqueId());
        if (cached != null) {
            return cached;
        }
        float pitch = player.getLocation().getPitch();
        if (pitch > 45.0F) {
            return BlockFace.UP;
        }
        return pitch < -45.0F ? BlockFace.DOWN : player.getFacing().getOppositeFace();
    }

    // бур 3 на 3. половина кода это чтобы приват не сломать
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Block origin = event.getBlock();
        if (this.breakingSet.contains(origin)) {
            return;
        }
        Player player = event.getPlayer();
        if (isAshActive(player)) {
            event.setCancelled(true);
            return;
        }
        if (player.getGameMode() == GameMode.CREATIVE || player.getGameMode() == GameMode.SPECTATOR) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (CustomEnchant.DRILL.getLevel(tool) <= 0 || !CustomEnchant.DRILL.isApplicable(tool.getType())) {
            return;
        }

        float originHardness = origin.getType().getHardness();
        if (originHardness <= 0.0F || !origin.isPreferredTool(tool)) {
            return;
        }

        BlockFace face = this.lastHitFace.getOrDefault(player.getUniqueId(), resolveBreakFace(player));
        int minX = 0, maxX = 0, minY = 0, maxY = 0, minZ = 0, maxZ = 0;
        if (face == BlockFace.UP || face == BlockFace.DOWN) {
            minX = -1; maxX = 1; minZ = -1; maxZ = 1;
        } else if (face == BlockFace.NORTH || face == BlockFace.SOUTH) {
            minX = -1; maxX = 1; minY = -1; maxY = 1;
        } else if (face == BlockFace.EAST || face == BlockFace.WEST) {
            minZ = -1; maxZ = 1; minY = -1; maxY = 1;
        }

        for (int x = minX; x <= maxX; x++) {
            for (int y = minY; y <= maxY; y++) {
                for (int z = minZ; z <= maxZ; z++) {
                    if (x == 0 && y == 0 && z == 0) {
                        continue;
                    }
                    ItemStack currentTool = player.getInventory().getItemInMainHand();
                    if (currentTool.getType().isAir() || CustomEnchant.DRILL.getLevel(currentTool) <= 0) {
                        return;
                    }
                    Block target = origin.getRelative(x, y, z);
                    Material targetType = target.getType();
                    if (targetType.isAir() || target.isLiquid() || UNBREAKABLE.contains(targetType)) {
                        continue;
                    }
                    float targetHardness = targetType.getHardness();
                    if (targetHardness < 0.0F
                            || (targetHardness > originHardness * 3.5F && targetHardness > originHardness + 6.0F)
                            || !target.isPreferredTool(currentTool)) {
                        continue;
                    }
                    this.breakingSet.add(target);
                    try {
                        player.breakBlock(target);
                    } finally {
                        this.breakingSet.remove(target);
                    }
                }
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTridentLaunch(ProjectileLaunchEvent event) {
        if (!(event.getEntity() instanceof Trident trident)) {
            return;
        }
        if (trident.getShooter() instanceof Player shooter && isAshActive(shooter)) {
            event.setCancelled(true);
            return;
        }
        ItemStack tridentItem = trident.getItemStack();
        if (tridentItem != null && tridentItem.getType() == Material.TRIDENT) {
            int pullLvl = CustomEnchant.PULL.getLevel(tridentItem);
            if (pullLvl > 0) {
                trident.getPersistentDataContainer().set(this.tridentPullKey, PersistentDataType.INTEGER, pullLvl);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player attacker && isAshActive(attacker)) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity victim)) {
            return;
        }
        if (victim instanceof Player defender && isAshActive(defender)) {
            return;
        }

        if (event.getDamager() instanceof Player attacker
                && (event.getCause() == DamageCause.ENTITY_ATTACK || event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK)) {
            ItemStack weapon = attacker.getInventory().getItemInMainHand();
            int pullLvl = CustomEnchant.PULL.getLevel(weapon);
            if (pullLvl > 0 && victim.getLocation().distanceSquared(attacker.getLocation()) >= 0.64) {
                pullEntity(victim, attacker, pullLvl);
            }
            return;
        }

        if (event.getDamager() instanceof Trident trident
                && trident.getShooter() instanceof Player shooter
                && !victim.equals(shooter)) {
            Integer pullLvl = trident.getPersistentDataContainer().get(this.tridentPullKey, PersistentDataType.INTEGER);
            if (pullLvl != null && pullLvl > 0) {
                pullEntity(victim, shooter, pullLvl);
            }
        }
    }

    // иди сюда
    private void pullEntity(LivingEntity victim, Player attacker, int level) {
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!victim.isValid() || !attacker.isOnline() || !victim.getWorld().equals(attacker.getWorld())) {
                return;
            }
            Vector dir = attacker.getLocation().toVector().subtract(victim.getLocation().toVector());
            if (dir.lengthSquared() < 1.0E-4) {
                return;
            }
            double mult = level >= 2 ? 1.5 : 0.85;
            Vector vel = dir.normalize().multiply(mult);
            vel.setY(Math.max(0.35, Math.min(1.2, vel.getY() + 0.25)));
            victim.setVelocity(vel);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onChestplateCustomEnchantsDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player defender)
                || isAshActive(defender)
                || isUnpreventableDeathCause(event.getCause())) {
            return;
        }
        UUID id = defender.getUniqueId();
        if (this.applyingDelayedDamage.contains(id)) {
            return;
        }
        ItemStack chest = defender.getInventory().getChestplate();
        if (chest == null || chest.getType().isAir()) {
            return;
        }

        DamageCause cause = event.getCause();
        long now = System.currentTimeMillis();
        int adaptLvl = CustomEnchant.ADAPTATION.getLevel(chest);

        if (adaptLvl > 0) {
            Map<DamageCause, Long> immunities = this.adaptationImmunities.get(id);
            if (immunities != null) {
                Long expiresAt = immunities.get(cause);
                if (expiresAt != null) {
                    if (now < expiresAt) {
                        event.setCancelled(true);
                        defender.playSound(defender.getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.9F, 1.5F);
                        defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add(0.0, 1.1, 0.0), 8, 0.25, 0.3, 0.25, 0.05);
                        long remainingSec = (expiresAt - now + 999L) / 1000L;
                        defender.sendActionBar(Component.text(
                                "✦ Адаптация: Заблокирован урон [" + EffectFormatting.formatCause(cause) + "] (" + remainingSec + " сек.)",
                                NamedTextColor.AQUA));
                        return;
                    }
                    immunities.remove(cause);
                }
            }

            if (event.getDamage() > 0.0) {
                Long cdUntil = this.adaptationCooldowns.get(id);
                if (cdUntil != null) {
                    if (now < cdUntil) {
                        long remCd = (cdUntil - now + 999L) / 1000L;
                        defender.sendActionBar(Component.text("⏳ Адаптация на перезарядке: " + remCd + " сек.", NamedTextColor.RED));
                    } else {
                        this.adaptationCooldowns.remove(id);
                    }
                }
                if (!this.adaptationCooldowns.containsKey(id)) {
                    Map<DamageCause, AdaptationCauseTracker> trackers =
                            this.adaptationHitTrackers.computeIfAbsent(id, k -> new HashMap<>());
                    AdaptationCauseTracker tracker = trackers.computeIfAbsent(cause, k -> new AdaptationCauseTracker());
                    tracker.hits = (now - tracker.lastHitMillis > 20_000L) ? 1 : tracker.hits + 1;
                    tracker.lastHitMillis = now;

                    int neededHits = adaptLvl >= 2 ? 8 : 12;
                    long immunityDuration = adaptLvl >= 2 ? 30_000L : 15_000L;
                    if (tracker.hits >= neededHits) {
                        tracker.hits = 0;
                        trackers.clear();
                        this.adaptationImmunities.computeIfAbsent(id, k -> new HashMap<>()).put(cause, now + immunityDuration);
                        this.adaptationCooldowns.put(id, now + immunityDuration + 30_000L);
                        int sec = (int) (immunityDuration / 1000L);
                        defender.sendMessage(Component.text(
                                "✦ Адаптация: Получен иммунитет к типу урона [" + EffectFormatting.formatCause(cause)
                                        + "] на " + sec + " сек.! (Перезарядка: 30 сек.)",
                                NamedTextColor.GOLD));
                        defender.playSound(defender.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0F, 1.2F);
                        defender.playSound(defender.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.8F, 1.6F);
                        defender.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, defender.getLocation().add(0.0, 1.0, 0.0), 20, 0.3, 0.5, 0.3, 0.1);
                    } else {
                        defender.sendActionBar(Component.text(
                                "✦ Адаптация [" + EffectFormatting.formatCause(cause) + "]: " + tracker.hits + "/" + neededHits + " ударов",
                                NamedTextColor.YELLOW));
                    }
                }
            }
        }

        int resLvl = CustomEnchant.RESILIENCE.getLevel(chest);
        if (resLvl > 0 && event.getDamage() > 0.0) {
            double delayFraction = resLvl >= 2 ? 0.35 : 0.2;
            double delayedAmount = event.getDamage() * delayFraction;
            event.setDamage(event.getDamage() * (1.0 - delayFraction));
            addResilienceDamage(defender, delayedAmount);
            defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add(0.0, 1.2, 0.0), 4, 0.2, 0.2, 0.2, 0.02);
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
        if (delayedAmount <= 0.001) {
            return;
        }
        UUID id = player.getUniqueId();
        List<DelayedDamageInstance> instances = this.playerDelayedDamages.computeIfAbsent(id, k -> new ArrayList<>());
        instances.add(new DelayedDamageInstance(delayedAmount, 6));
        if (!this.resilienceTasks.containsKey(id)) {
            BukkitTask task = new BukkitRunnable() {
                @Override
                public void run() {
                    processResilienceTick(id);
                }
            }.runTaskTimer(this, 10L, 10L);
            this.resilienceTasks.put(id, task);
        }
    }

    // урон в рассрочку, без процентов
    private void processResilienceTick(UUID id) {
        Player player = Bukkit.getPlayer(id);
        if (player == null || !player.isOnline() || player.isDead()) {
            clearResilienceDamageDirect(id);
            return;
        }
        List<DelayedDamageInstance> instances = this.playerDelayedDamages.get(id);
        if (instances == null || instances.isEmpty()) {
            clearResilienceDamageDirect(id);
            return;
        }
        double tickDamage = 0.0;
        Iterator<DelayedDamageInstance> it = instances.iterator();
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
        if (tickDamage > 1.0E-4 && player.isOnline() && !player.isDead()) {
            this.applyingDelayedDamage.add(id);
            try {
                player.setNoDamageTicks(0);
                player.damage(tickDamage);
                player.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, player.getLocation().add(0.0, 1.0, 0.0), 2, 0.2, 0.2, 0.2, 0.02);
            } finally {
                this.applyingDelayedDamage.remove(id);
            }
        }
    }

    private void clearResilienceDamage(Player player, boolean sendFeedback) {
        if (player == null) {
            return;
        }
        UUID id = player.getUniqueId();
        List<DelayedDamageInstance> existing = this.playerDelayedDamages.get(id);
        boolean hadDamage = existing != null && !existing.isEmpty();
        clearResilienceDamageDirect(id);
        if (hadDamage && sendFeedback && player.isOnline()) {
            player.sendMessage(Component.text("✦ Стойкость: отложенный урон сброшен золотым яблоком!", NamedTextColor.GREEN));
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 1.0F, 1.4F);
            player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add(0.0, 1.2, 0.0), 6, 0.3, 0.3, 0.3, 0.05);
        }
    }

    private void clearResilienceDamageDirect(UUID id) {
        BukkitTask task = this.resilienceTasks.remove(id);
        if (task != null) {
            task.cancel();
        }
        this.playerDelayedDamages.remove(id);
    }

    // броня страдает вместо тебя. спасибо ей
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onJackalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player defender)
                || isAshActive(defender)
                || isUnpreventableDeathCause(event.getCause())
                || this.applyingDelayedDamage.contains(defender.getUniqueId())) {
            return;
        }
        ItemStack[] armor = defender.getInventory().getArmorContents();
        if (armor.length < 4) {
            return;
        }
        int minLevel = Integer.MAX_VALUE;
        for (ItemStack piece : armor) {
            if (piece == null || piece.getType().isAir()) {
                return;
            }
            int lvl = CustomEnchant.JACKAL.getLevel(piece);
            if (lvl <= 0) {
                return;
            }
            minLevel = Math.min(minLevel, lvl);
        }

        AttributeInstance maxHpAttr = defender.getAttribute(Attribute.MAX_HEALTH);
        double maxHealth = maxHpAttr != null ? maxHpAttr.getValue() : 20.0;
        if (event.getFinalDamage() < maxHealth * HEAVY_DAMAGE_RATIO) {
            return;
        }

        double reduction = switch (minLevel) {
            case 1 -> 0.10;
            case 2 -> 0.15;
            case 3 -> 0.30;
            case 4 -> 0.60;
            case 5 -> 0.85;
            default -> 0.0;
        };
        if (reduction > 0.0) {
            event.setDamage(event.getDamage() * (1.0 - reduction));
            damageArmorByFraction(defender, JACKAL_DURABILITY_LOSS);
        }
    }

    private static void damageArmorByFraction(Player player, double fraction) {
        ItemStack[] armor = player.getInventory().getArmorContents();
        for (int i = 0; i < armor.length; i++) {
            ItemStack piece = armor[i];
            if (piece == null || piece.getType().isAir()) {
                continue;
            }
            ItemMeta meta = piece.getItemMeta();
            if (meta == null || meta.isUnbreakable() || !(meta instanceof Damageable dmg)) {
                continue;
            }
            int max = piece.getType().getMaxDurability();
            if (max <= 0) {
                continue;
            }
            int current = dmg.getDamage();
            if (max - current <= 0) {
                armor[i] = null;
                continue;
            }
            int unbreaking = piece.getEnchantmentLevel(Enchantment.UNBREAKING);
            double chanceToDamage = 0.6 + 0.4 / (unbreaking + 1.0);
            int rawLoss = Math.max(1, (int) Math.ceil(max * fraction));
            int actualLoss = 0;
            for (int d = 0; d < rawLoss; d++) {
                if (ThreadLocalRandom.current().nextDouble() < chanceToDamage) {
                    actualLoss++;
                }
            }
            if (actualLoss > 0) {
                int newDamage = current + actualLoss;
                if (newDamage >= max) {
                    armor[i] = null;
                    player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
                } else {
                    dmg.setDamage(newDamage);
                    piece.setItemMeta(meta);
                }
            }
        }
        player.getInventory().setArmorContents(armor);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravityLeapJump(PlayerJumpEvent event) {
        Player player = event.getPlayer();
        if (CustomEnchant.GRAVITY_LEAP.getLevel(player.getInventory().getBoots()) > 0) {
            tryGravityLeap(player);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravityLeapSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return;
        }
        Player player = event.getPlayer();
        if (player.isOnGround()) {
            return;
        }
        if (CustomEnchant.GRAVITY_LEAP.getLevel(player.getInventory().getBoots()) > 0) {
            tryGravityLeap(player);
        }
    }

    // прыг
    private void tryGravityLeap(Player player) {
        long now = System.currentTimeMillis();
        Long last = this.gravityLeapCooldowns.get(player.getUniqueId());
        if (last != null && now - last < 10_000L) {
            long remainingSec = (10_000L - (now - last) + 999L) / 1000L;
            player.sendActionBar(Component.text("Гравитационный прыжок на кулдауне: " + remainingSec + " сек.", NamedTextColor.RED));
            return;
        }
        this.gravityLeapCooldowns.put(player.getUniqueId(), now);
        this.gravityLeapFallImmunity.put(player.getUniqueId(), now + 5_000L);

        Bukkit.getScheduler().runTask(this, () -> {
            if (!player.isOnline()) {
                return;
            }
            Vector dir = player.getLocation().getDirection().setY(0.0);
            if (dir.lengthSquared() < 1.0E-4) {
                dir = new Vector(0, 0, 1);
            } else {
                dir.normalize();
            }
            player.setVelocity(dir.multiply(1.4).setY(0.72));
            player.setFallDistance(0.0F);

            Location loc = player.getLocation();
            loc.getWorld().playSound(loc, Sound.ENTITY_BREEZE_WIND_BURST, 1.0F, 1.2F);
            loc.getWorld().playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.7F, 1.0F);
            loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0.0, 0.1, 0.0), 12, 0.25, 0.1, 0.25, 0.05);
            loc.getWorld().spawnParticle(Particle.GUST, loc.clone().add(0.0, 0.2, 0.0), 4, 0.1, 0.1, 0.1, 0.02);
            player.sendActionBar(Component.text("Гравитационный прыжок активирован! [Перезарядка 10 сек]", NamedTextColor.AQUA));
        });
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGravityLeapFallDamage(EntityDamageEvent event) {
        if (event.getCause() == DamageCause.FALL && event.getEntity() instanceof Player player) {
            Long until = this.gravityLeapFallImmunity.get(player.getUniqueId());
            if (until != null && System.currentTimeMillis() < until) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBracingKnockback(EntityKnockbackEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        int bracingLvl = CustomEnchant.BRACING.getLevel(player.getInventory().getLeggings());
        if (bracingLvl <= 0) {
            return;
        }
        if (bracingLvl >= 2 || player.isSneaking()) {
            event.setCancelled(true);
        } else {
            event.getKnockback().multiply(0.5);
        }
        player.playSound(player.getLocation(), Sound.BLOCK_CHAIN_HIT, 0.6F, 1.1F);
        player.getWorld().spawnParticle(Particle.DUST_PLUME, player.getLocation().add(0.0, 0.2, 0.0), 3, 0.15, 0.1, 0.15, 0.02);
    }

    private void onCustomEnchantsTick() {
        long now = System.currentTimeMillis();
        if (++this.customTickCounter % 600 == 0) {
            this.gravityLeapCooldowns.values().removeIf(last -> now - last >= 10_000L);
            this.gravityLeapFallImmunity.values().removeIf(until -> now >= until);
            this.duelistCombatUntil.values().removeIf(until -> now >= until);
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isValid() || player.isDead() || isAshActive(player)) {
                clearPlayerTemporaryBuffs(player);
                continue;
            }

            int bracingLvl = CustomEnchant.BRACING.getLevel(player.getInventory().getLeggings());
            if (bracingLvl > 0) {
                applyBracingModifiers(player, bracingLvl);
                if (player.isSneaking() && player.getTicksLived() % 10 == 0) {
                    player.getWorld().spawnParticle(Particle.DUST_PLUME, player.getLocation().add(0.0, 0.1, 0.0), 2, 0.15, 0.05, 0.15, 0.01);
                }
            } else {
                removeBracingModifiers(player);
            }

            int duelistLvl = CustomEnchant.DUELIST.getLevel(player.getInventory().getItemInMainHand());
            if (duelistLvl > 0) {
                boolean inDuel = isPlayerInDuelArea(player);
                Long combatUntil = this.duelistCombatUntil.get(player.getUniqueId());
                if (inDuel || (combatUntil != null && now < combatUntil)) {
                    applyDuelistSpeedModifier(player, duelistLvl);
                } else {
                    removeDuelistSpeedModifier(player);
                }
            } else {
                removeDuelistSpeedModifier(player);
            }

            int scannerLvl = CustomEnchant.EFFECT_SCANNER.getLevel(player.getInventory().getHelmet());
            if (scannerLvl > 0) {
                tickEffectScanner(player);
            } else {
                clearScannerDisplaysForPlayer(player.getUniqueId());
            }
        }
    }

    // проверяем что вас реально двое, а не двое и друг в кустах
    private static boolean isPlayerInDuelArea(Player player) {
        Location loc = player.getLocation();
        int count = 0;
        for (Entity entity : loc.getWorld().getNearbyEntities(loc, 10.0, 10.0, 10.0)) {
            if (!entity.equals(player)
                    && !entity.isDead()
                    && entity.isValid()
                    && entity.getLocation().distanceSquared(loc) <= 100.0
                    && (entity instanceof Player || entity instanceof Mob)) {
                if (++count > 1) {
                    return false;
                }
            }
        }
        return count == 1;
    }

    private void applyDuelistSpeedModifier(Player player, int lvl) {
        AttributeInstance attr = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attr == null) {
            return;
        }
        double bonus = lvl == 1 ? 0.05 : 0.10;
        AttributeModifier existing = attr.getModifier(this.duelistSpeedKey);
        if (existing == null || Math.abs(existing.getAmount() - bonus) > 0.001) {
            if (existing != null) {
                attr.removeModifier(this.duelistSpeedKey);
            }
            attr.addModifier(new AttributeModifier(this.duelistSpeedKey, bonus, Operation.ADD_SCALAR, EquipmentSlotGroup.MAINHAND));
        }
    }

    private void removeDuelistSpeedModifier(Player player) {
        AttributeInstance attr = player.getAttribute(Attribute.ATTACK_SPEED);
        if (attr != null) {
            attr.removeModifier(this.duelistSpeedKey);
        }
    }

    private void applyBracingModifiers(Player player, int lvl) {
        AttributeInstance kbAttr = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (kbAttr == null) {
            return;
        }
        double targetKb = lvl == 1 ? 0.5 : 1.0;
        AttributeModifier existing = kbAttr.getModifier(this.bracingKbKey);
        if (existing == null || Math.abs(existing.getAmount() - targetKb) > 0.001) {
            if (existing != null) {
                kbAttr.removeModifier(this.bracingKbKey);
            }
            kbAttr.addModifier(new AttributeModifier(this.bracingKbKey, targetKb, Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
        }
    }

    private void removeBracingModifiers(Player player) {
        AttributeInstance kbAttr = player.getAttribute(Attribute.KNOCKBACK_RESISTANCE);
        if (kbAttr != null) {
            kbAttr.removeModifier(this.bracingKbKey);
        }
        AttributeInstance speedAttr = player.getAttribute(Attribute.MOVEMENT_SPEED);
        if (speedAttr != null) {
            speedAttr.removeModifier(this.bracingSpeedKey);
        }
    }

    // снимаем всё лишнее при выходе, а то кто то убегал с бафами навсегда
    private void clearPlayerTemporaryBuffs(Player player) {
        removeDuelistSpeedModifier(player);
        removeBracingModifiers(player);
    }

    private void tickEffectScanner(Player scanner) {
        UUID scannerId = scanner.getUniqueId();
        Map<UUID, TextDisplay> currentDisplays = this.scannerDisplays.computeIfAbsent(scannerId, k -> new HashMap<>());
        Set<UUID> seenTargets = new HashSet<>();
        Location loc = scanner.getLocation();

        for (Entity entity : scanner.getWorld().getNearbyEntities(loc, 10.0, 10.0, 10.0)) {
            if (!(entity instanceof LivingEntity target)
                    || entity.equals(scanner)
                    || entity.isDead()
                    || !entity.isValid()
                    || entity.getLocation().distanceSquared(loc) > 100.0) {
                continue;
            }
            Collection<PotionEffect> effects = target.getActivePotionEffects();
            if (effects.isEmpty()) {
                continue;
            }
            seenTargets.add(target.getUniqueId());
            Component text = EffectFormatting.formatPotionEffects(effects);
            Location displayLoc = target.getLocation().add(0.0, target.getHeight() + 0.35, 0.0);
            TextDisplay display = currentDisplays.get(target.getUniqueId());
            if (display != null && display.isValid() && !display.isDead()) {
                display.teleport(displayLoc);
                display.text(text);
            } else {
                if (display != null) {
                    display.remove();
                }
                TextDisplay spawned = target.getWorld().spawn(displayLoc, TextDisplay.class, td -> {
                    td.setVisibleByDefault(false);
                    td.setPersistent(false);
                    td.setBillboard(Billboard.CENTER);
                    td.setDefaultBackground(false);
                    td.setBackgroundColor(Color.fromARGB(150, 20, 20, 25));
                    td.text(text);
                });
                scanner.showEntity(this, spawned);
                currentDisplays.put(target.getUniqueId(), spawned);
            }
        }

        Iterator<Map.Entry<UUID, TextDisplay>> it = currentDisplays.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, TextDisplay> entry = it.next();
            if (!seenTargets.contains(entry.getKey())) {
                TextDisplay td = entry.getValue();
                if (td != null) {
                    td.remove();
                }
                it.remove();
            }
        }
    }

    private void clearScannerDisplaysForPlayer(UUID playerId) {
        Map<UUID, TextDisplay> map = this.scannerDisplays.remove(playerId);
        if (map != null) {
            for (TextDisplay td : map.values()) {
                if (td != null && td.isValid()) {
                    td.remove();
                }
            }
            map.clear();
        }
    }

    private static final class AdaptationCauseTracker {
        int hits;
        long lastHitMillis;
    }

    private static final class DelayedDamageInstance {
        final double damagePerInterval;
        int intervalsLeft;

        DelayedDamageInstance(double totalAmount, int intervals) {
            this.intervalsLeft = intervals;
            this.damagePerInterval = totalAmount / intervals;
        }
    }
}

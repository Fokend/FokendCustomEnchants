package me.fokend.fUCKenchantsFOKEND;

import com.destroystokyo.paper.event.player.PlayerJumpEvent;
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
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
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
import org.bukkit.block.BlockState;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Entity;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Trident;
import org.bukkit.entity.Display.Billboard;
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
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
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
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import io.papermc.paper.event.entity.EntityKnockbackEvent;
import org.bukkit.event.server.ServerCommandEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.InventoryHolder;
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
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.projectiles.ProjectileSource;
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
   private final Map<UUID, BlockFace> lastHitFace = new HashMap();
   private final Map<UUID, BukkitTask> ashTasks = new HashMap();
   private final Map<UUID, Long> recentReviveClickTick = new HashMap();
   private final Set<UUID> executingAshDeath = new HashSet();
   private final Set<Block> breakingSet = new HashSet();
   private final Set<String> placedGravediggerBlocks = new HashSet();
   private final Set<String> pendingGravediggerChests = new HashSet();
   private final Map<UUID, Map<EntityDamageEvent.DamageCause, AdaptationCauseTracker>> adaptationHitTrackers = new HashMap();
   private final Map<UUID, Map<EntityDamageEvent.DamageCause, Long>> adaptationImmunities = new HashMap();
   private final Map<UUID, Long> adaptationCooldowns = new HashMap();
   private final Map<UUID, List<DelayedDamageInstance>> playerDelayedDamages = new HashMap();
   private final Map<UUID, BukkitTask> resilienceTasks = new HashMap();
   private final Set<UUID> applyingDelayedDamage = new HashSet();
   private NamespacedKey headhunterArrowKey;
   private NamespacedKey duelistSpeedKey;
   private NamespacedKey bracingKbKey;
   private NamespacedKey bracingSpeedKey;
   private final Map<UUID, Long> bracingSneakStart = new HashMap();
   private final Set<UUID> activeBracing = new HashSet();
   private final Map<UUID, Long> duelistCombatUntil = new HashMap();
   private final Map<UUID, Long> gravityLeapCooldowns = new HashMap();
   private long customTickCounter;
   private final Map<UUID, Long> gravityLeapFallImmunity = new HashMap();
   private final Map<UUID, Map<UUID, TextDisplay>> scannerDisplays = new HashMap();
   private BukkitTask customEnchantsTickTask;
   private static final long ASH_DURATION_MILLIS = 10000L;
   private static final long ASH_COOLDOWN_MILLIS = 600000L;
   private static final Set<Material> UNBREAKABLE;
   private static final double HEAVY_DAMAGE_RATIO = 0.3;
   private static final double JACKAL_DURABILITY_LOSS = 0.17;

   public void onEnable() {
      instance = this;
      this.tridentPullKey = new NamespacedKey(this, "trident_pull_lvl");
      this.shadowDealArrowKey = new NamespacedKey(this, "shadow_deal_arrow");
      this.shadowDealCooldownKey = new NamespacedKey(this, "shadow_deal_cooldown");
      this.ashActiveKey = new NamespacedKey(this, "ash_active");
      this.ashExpiresKey = new NamespacedKey(this, "ash_expires");
      this.ashCooldownKey = new NamespacedKey(this, "ash_cooldown");
      this.ashPendingKey = new NamespacedKey(this, "ash_pending");
      this.gravediggerChestKey = new NamespacedKey(this, "gravedigger_chest");
      this.headhunterArrowKey = new NamespacedKey(this, "headhunter_arrow");
      this.duelistSpeedKey = new NamespacedKey(this, "duelist_attack_speed");
      this.bracingKbKey = new NamespacedKey(this, "bracing_knockback_resistance");
      this.bracingSpeedKey = new NamespacedKey(this, "bracing_movement_speed");
      this.customEnchantsTickTask = Bukkit.getScheduler().runTaskTimer(this, this::onCustomEnchantsTick, 2L, 2L);
      this.getServer().getPluginManager().registerEvents(this, this);
      this.registerCommand("ce", "Custom Enchants Command", List.of("customenchants", "customenchant"), new BasicCommand() {
         public void execute(@NotNull CommandSourceStack stack, @NotNull String[] args) {
            FUCKenchantsFOKEND.this.handleCommand(stack.getSender(), args);
         }

         public @NotNull Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
            return FUCKenchantsFOKEND.this.handleTabComplete(stack.getSender(), args);
         }
      });

      for(Player player : Bukkit.getOnlinePlayers()) {
         this.migratePlayerInventory(player);
         if (this.isAshActive(player)) {
            long expires = (Long)player.getPersistentDataContainer().getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
            if (expires <= System.currentTimeMillis()) {
               this.endAshByDeath(player);
            } else {
               this.scheduleAshTask(player);
            }
         }
      }

      this.getLogger().info("fUCKenchantsFOKEND успешно запущен!");
   }

   public void onDisable() {
      for(BukkitTask task : this.ashTasks.values()) {
         if (task != null) {
            task.cancel();
         }
      }

      this.ashTasks.clear();

      for(BukkitTask taskx : this.resilienceTasks.values()) {
         if (taskx != null) {
            taskx.cancel();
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

      for(Map<UUID, TextDisplay> map : this.scannerDisplays.values()) {
         for(TextDisplay td : map.values()) {
            if (td != null && td.isValid()) {
               td.remove();
            }
         }
      }

      this.scannerDisplays.clear();

      for(Player p : Bukkit.getOnlinePlayers()) {
         this.clearPlayerTemporaryBuffs(p);
      }

      this.bracingSneakStart.clear();
      this.activeBracing.clear();
      this.duelistCombatUntil.clear();
      this.gravityLeapCooldowns.clear();
      this.gravityLeapFallImmunity.clear();
      instance = null;
   }

   public static FUCKenchantsFOKEND getInstance() {
      return instance;
   }

   @EventHandler
   public void onPlayerQuit(PlayerQuitEvent event) {
      UUID id = event.getPlayer().getUniqueId();
      this.lastHitFace.remove(id);
      this.recentReviveClickTick.remove(id);
      this.cancelAshTask(id);
      this.adaptationHitTrackers.remove(id);
      this.adaptationImmunities.remove(id);
      this.adaptationCooldowns.remove(id);
      this.clearResilienceDamageDirect(id);
      this.gravityLeapFallImmunity.remove(id);
      this.clearScannerDisplaysForPlayer(id);
      this.clearPlayerTemporaryBuffs(event.getPlayer());
      this.duelistCombatUntil.remove(id);
      // gravityLeapCooldowns is intentionally kept (rejoining must not reset the cooldown);
      // expired entries are purged periodically in onCustomEnchantsTick.
   }

   @EventHandler
   public void onPlayerJoin(PlayerJoinEvent event) {
      Player player = event.getPlayer();
      this.migratePlayerInventory(player);
      PersistentDataContainer data = player.getPersistentDataContainer();
      if (data.has(this.ashPendingKey, PersistentDataType.BYTE)) {
         data.remove(this.ashPendingKey);
         Bukkit.getScheduler().runTask(this, () -> this.beginAsh(player, System.currentTimeMillis() + 10000L));
      } else if (this.isAshActive(player)) {
         long expires = (Long)data.getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
         if (expires <= System.currentTimeMillis()) {
            this.endAshByDeath(player);
         } else {
            this.scheduleAshTask(player);
         }
      }

   }

   private void migratePlayerInventory(Player player) {
      PlayerInventory inv = player.getInventory();

      for(int i = 0; i < inv.getSize(); ++i) {
         ItemStack item = inv.getItem(i);
         if (item != null && !item.getType().isAir() && this.migrateLegacyItem(item)) {
            inv.setItem(i, item);
         }
      }

   }

   private boolean migrateLegacyItem(ItemStack item) {
      if (item != null && !item.getType().isAir() && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return false;
         } else {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            boolean hasLegacy = false;

            for(CustomEnchant ce : FUCKenchantsFOKEND.CustomEnchant.values()) {
               if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
                  hasLegacy = true;
                  break;
               }
            }

            if (!hasLegacy) {
               return false;
            } else {
               Map<CustomEnchant, Integer> legacyLevels = new HashMap();

               for(CustomEnchant cex : FUCKenchantsFOKEND.CustomEnchant.values()) {
                  Integer lvl = (Integer)pdc.get(cex.key(), PersistentDataType.INTEGER);
                  if (lvl != null && lvl > 0) {
                     legacyLevels.put(cex, Math.min(lvl, cex.getMaxLevel()));
                  }
               }

               if (legacyLevels.containsKey(FUCKenchantsFOKEND.CustomEnchant.DRILL) && legacyLevels.containsKey(FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER)) {
                  legacyLevels.remove(FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER);
               }

               for(Map.Entry<CustomEnchant, Integer> entry : legacyLevels.entrySet()) {
                  ((CustomEnchant)entry.getKey()).apply(item, (Integer)entry.getValue());
               }

               if (legacyLevels.containsKey(FUCKenchantsFOKEND.CustomEnchant.DRILL)) {
                  ItemMeta updated = item.getItemMeta();
                  if (updated != null && FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.remove(updated)) {
                     item.setItemMeta(updated);
                  }
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
      String rewritten = this.rewriteVanillaEnchantCommand(event.getMessage(), true);
      if (rewritten != null) {
         event.setMessage(rewritten);
      }

   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onServerCommand(ServerCommandEvent event) {
      String rewritten = this.rewriteVanillaEnchantCommand(event.getCommand(), false);
      if (rewritten != null) {
         event.setCommand(rewritten);
      }

   }

   private String rewriteVanillaEnchantCommand(String raw, boolean hasLeadingSlash) {
      String trimmed = raw.trim();
      String body = hasLeadingSlash && trimmed.startsWith("/") ? trimmed.substring(1) : trimmed;
      String[] parts = body.split("\\s+");
      if (parts.length < 3) {
         return null;
      } else {
         String cmd = parts[0].toLowerCase(Locale.ROOT);
         if (!cmd.equals("enchant") && !cmd.equals("minecraft:enchant")) {
            return null;
         } else {
            String enchToken = parts[2].toLowerCase(Locale.ROOT);
            String bareName = enchToken;
            if (enchToken.startsWith("minecraft:")) {
               bareName = enchToken.substring("minecraft:".length());
            } else if (enchToken.contains(":")) {
               return null;
            }

            CustomEnchant matched = this.parseEnchant(bareName);
            if (matched == null) {
               return null;
            } else {
               String var10002 = matched.name().toLowerCase(Locale.ROOT);
               parts[2] = "fuckenchantsfokend:" + var10002;
               return (hasLeadingSlash ? "/" : "") + String.join(" ", parts);
            }
         }
      }
   }

   private boolean isDeathNoteExecution(Player player) {
      if (player == null) return false;
      if (player.hasMetadata("death_note_executing") || player.hasMetadata("death_note_kill")) {
         return true;
      }
      for (org.bukkit.metadata.MetadataValue v : player.getMetadata("legendary_death_reason")) {
         String s = v.asString().toLowerCase(Locale.ROOT);
         if (s.contains("сердечного приступа") || s.contains("death_note")) {
            return true;
         }
      }
      return false;
   }

   private boolean isAshActive(Player player) {
      return player != null && player.getPersistentDataContainer().has(this.ashActiveKey, PersistentDataType.BYTE);
   }

   private void beginAsh(Player player, long expiresAt) {
      if (player != null && player.isOnline() && !player.isDead()) {
         PersistentDataContainer data = player.getPersistentDataContainer();
         data.set(this.ashActiveKey, PersistentDataType.BYTE, (byte)1);
         data.set(this.ashExpiresKey, PersistentDataType.LONG, expiresAt);
         player.setFireTicks(0);
         if (player.getHealth() > (double)1.0F) {
            player.setHealth((double)1.0F);
         }

         player.setVelocity(new Vector());
         player.closeInventory();
         player.sendMessage(Component.text("Вы стали пеплом. У вас есть 10 секунд: пусть союзник кликнет по вам золотым яблоком.", NamedTextColor.GRAY));
         player.playSound(player.getLocation(), Sound.BLOCK_FIRE_EXTINGUISH, 1.0F, 0.7F);
         this.scheduleAshTask(player);
      }

   }

   private void scheduleAshTask(Player player) {
      UUID id = player.getUniqueId();
      this.cancelAshTask(id);
      this.ashTasks.put(id, Bukkit.getScheduler().runTaskTimer(this, () -> {
         if (!player.isOnline()) {
            this.cancelAshTask(id);
         } else if (this.isAshActive(player) && !player.isDead()) {
            long expiresAt = (Long)player.getPersistentDataContainer().getOrDefault(this.ashExpiresKey, PersistentDataType.LONG, 0L);
            if (System.currentTimeMillis() >= expiresAt) {
               this.endAshByDeath(player);
            } else {
               player.setFireTicks(0);
               player.setVelocity(new Vector());
               player.getWorld().spawnParticle(Particle.ASH, player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 5, 0.22, 0.35, 0.22, 0.01);
            }
         } else {
            this.cancelAshTask(id);
         }

      }, 0L, 2L));
   }

   private void cancelAshTask(UUID id) {
      BukkitTask task = (BukkitTask)this.ashTasks.remove(id);
      if (task != null) {
         task.cancel();
      }

   }

   private void clearAsh(Player player) {
      this.cancelAshTask(player.getUniqueId());
      PersistentDataContainer data = player.getPersistentDataContainer();
      data.remove(this.ashActiveKey);
      data.remove(this.ashExpiresKey);
      data.remove(this.ashPendingKey);
   }

   private void endAshByDeath(Player player) {
      UUID id = player.getUniqueId();
      this.clearAsh(player);
      if (!player.isDead()) {
         this.executingAshDeath.add(id);

         try {
            player.setHealth((double)0.0F);
         } finally {
            this.executingAshDeath.remove(id);
         }
      }

   }

   private boolean isUnpreventableDeathCause(EntityDamageEvent.DamageCause cause) {
      return cause == DamageCause.VOID || cause == DamageCause.KILL || cause == DamageCause.SUICIDE;
   }

   private boolean hasUsableTotem(Player player, EntityDamageEvent.DamageCause cause) {
      if (this.isUnpreventableDeathCause(cause)) {
         return false;
      } else {
         PlayerInventory inv = player.getInventory();
         return inv.getItemInMainHand().getType() == Material.TOTEM_OF_UNDYING || inv.getItemInOffHand().getType() == Material.TOTEM_OF_UNDYING;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshLethalDamage(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player player) {
         if (this.isDeathNoteExecution(player)) {
            return;
         }
         if (this.isAshActive(player)) {
            event.setCancelled(true);
         } else if (!this.isUnpreventableDeathCause(event.getCause()) && !(player.getLocation().getY() < (double)player.getWorld().getMinHeight()) && !this.hasUsableTotem(player, event.getCause())) {
            ItemStack chestplate = player.getInventory().getChestplate();
            if (FUCKenchantsFOKEND.CustomEnchant.ASH.getLevel(chestplate) > 0) {
               long now = System.currentTimeMillis();
               long cooldownUntil = (Long)player.getPersistentDataContainer().getOrDefault(this.ashCooldownKey, PersistentDataType.LONG, 0L);
               if (cooldownUntil <= now && !(event.getFinalDamage() < player.getHealth() + player.getAbsorptionAmount())) {
                  event.setCancelled(true);
                  player.getPersistentDataContainer().set(this.ashCooldownKey, PersistentDataType.LONG, now + 600000L);
                  this.beginAsh(player, now + 10000L);
               }
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST
   )
   public void onAshDeathFallback(PlayerDeathEvent event) {
      Player player = event.getEntity();
      UUID id = player.getUniqueId();
      this.adaptationHitTrackers.remove(id);
      this.adaptationImmunities.remove(id);
      this.adaptationCooldowns.remove(id);
      this.clearResilienceDamageDirect(id);
      this.gravityLeapFallImmunity.remove(id);
      if (this.isDeathNoteExecution(player)) {
         this.clearAsh(player);
         return;
      }
      if (this.executingAshDeath.contains(id)) {
         this.clearAsh(player);
      } else if (this.isAshActive(player)) {
         this.clearAsh(player);
      } else {
         EntityDamageEvent lastDamage = player.getLastDamageCause();
         if ((lastDamage == null || !this.isUnpreventableDeathCause(lastDamage.getCause())) && !(player.getLocation().getY() < (double)player.getWorld().getMinHeight()) && FUCKenchantsFOKEND.CustomEnchant.ASH.getLevel(player.getInventory().getChestplate()) > 0) {
            long now = System.currentTimeMillis();
            long cooldownUntil = (Long)player.getPersistentDataContainer().getOrDefault(this.ashCooldownKey, PersistentDataType.LONG, 0L);
            if (cooldownUntil <= now) {
               player.getPersistentDataContainer().set(this.ashCooldownKey, PersistentDataType.LONG, now + 600000L);
               event.setCancelled(true);
               // A cancelled death keeps the player at 0 HP unless a revive health is set.
               event.setReviveHealth(1.0D);
               Bukkit.getScheduler().runTask(this, () -> this.beginAsh(player, System.currentTimeMillis() + 10000L));
            }
         }
      }

   }

   @EventHandler
   public void onAshRespawn(PlayerRespawnEvent event) {
      Player player = event.getPlayer();
      UUID id = player.getUniqueId();
      this.adaptationHitTrackers.remove(id);
      this.adaptationImmunities.remove(id);
      this.adaptationCooldowns.remove(id);
      this.clearResilienceDamageDirect(id);
      this.gravityLeapFallImmunity.remove(id);
      if (player.getPersistentDataContainer().has(this.ashPendingKey, PersistentDataType.BYTE)) {
         player.getPersistentDataContainer().remove(this.ashPendingKey);
         Bukkit.getScheduler().runTask(this, () -> this.beginAsh(player, System.currentTimeMillis() + 10000L));
      }

   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = false
   )
   public void onAshDamageWhileFrozen(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player player) {
         if (this.isDeathNoteExecution(player)) {
            return;
         }
         if (this.isAshActive(player) && !this.executingAshDeath.contains(player.getUniqueId())) {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshMove(PlayerMoveEvent event) {
      Player player = event.getPlayer();
      if (this.isAshActive(player)) {
         Location from = event.getFrom();
         Location to = event.getTo();
         if (to != null) {
            if (!from.getWorld().equals(to.getWorld())) {
               event.setCancelled(true);
               player.setVelocity(new Vector());
            } else if (from.distanceSquared(to) > 1.0E-4) {
               event.setTo(new Location(from.getWorld(), from.getX(), from.getY(), from.getZ(), to.getYaw(), to.getPitch()));
               player.setVelocity(new Vector());
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshTeleport(PlayerTeleportEvent event) {
      if (this.isAshActive(event.getPlayer())) {
         PlayerTeleportEvent.TeleportCause cause = event.getCause();
         if (cause == TeleportCause.ENDER_PEARL || cause == TeleportCause.CONSUMABLE_EFFECT || cause == TeleportCause.NETHER_PORTAL || cause == TeleportCause.END_PORTAL || cause == TeleportCause.END_GATEWAY) {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshDrop(PlayerDropItemEvent event) {
      if (this.isAshActive(event.getPlayer())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshSwapHands(PlayerSwapHandItemsEvent event) {
      if (this.isAshActive(event.getPlayer())) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshInventoryClick(InventoryClickEvent event) {
      HumanEntity var3 = event.getWhoClicked();
      if (var3 instanceof Player player) {
         if (this.isAshActive(player)) {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshPickup(EntityPickupItemEvent event) {
      LivingEntity var3 = event.getEntity();
      if (var3 instanceof Player player) {
         if (this.isAshActive(player)) {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshConsume(PlayerItemConsumeEvent event) {
      Player player = event.getPlayer();
      if (this.isAshActive(player)) {
         event.setCancelled(true);
      } else {
         Long reviveTick = (Long)this.recentReviveClickTick.get(player.getUniqueId());
         if (reviveTick != null && (long)Bukkit.getCurrentTick() - reviveTick <= 2L) {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onAshRevive(PlayerInteractEntityEvent event) {
      Player reviver = event.getPlayer();
      if (this.isAshActive(reviver)) {
         event.setCancelled(true);
      } else {
         Entity var4 = event.getRightClicked();
         if (var4 instanceof Player) {
            Player target = (Player)var4;
            if (this.isDeathNoteExecution(target)) {
               event.setCancelled(true);
               return;
            }
            if (this.isAshActive(target) && !target.isDead()) {
               ItemStack held = event.getHand() == EquipmentSlot.HAND ? reviver.getInventory().getItemInMainHand() : reviver.getInventory().getItemInOffHand();
               if (held.getType() != Material.GOLDEN_APPLE && held.getType() != Material.ENCHANTED_GOLDEN_APPLE) {
                  return;
               }

               event.setCancelled(true);
               this.recentReviveClickTick.put(reviver.getUniqueId(), (long)Bukkit.getCurrentTick());
               if (reviver.getGameMode() != GameMode.CREATIVE) {
                  if (held.getAmount() <= 1) {
                     if (event.getHand() == EquipmentSlot.HAND) {
                        reviver.getInventory().setItemInMainHand((ItemStack)null);
                     } else {
                        reviver.getInventory().setItemInOffHand((ItemStack)null);
                     }
                  } else {
                     held.setAmount(held.getAmount() - 1);
                  }
               }

               this.clearAsh(target);
               target.setFireTicks(0);
               AttributeInstance maxHealth = target.getAttribute(Attribute.MAX_HEALTH);
               double maxHp = maxHealth == null ? (double)20.0F : maxHealth.getValue();
               double health = Math.max((double)1.0F, maxHp / (double)2.0F);
               target.setHealth(Math.min(health, maxHp));
               target.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 30, 0.4, 0.6, 0.4);
               target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
               target.sendMessage(Component.text("Вас возродили золотым яблоком!", NamedTextColor.GOLD));
               reviver.sendMessage(Component.text("Вы вернули игрока к жизни.", NamedTextColor.GREEN));
               return;
            }
         }
      }

   }

   public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
      return this.handleCommand(sender, args);
   }

   private boolean handleCommand(@NotNull CommandSender sender, @NotNull String[] args) {
      if (args.length != 0 && !args[0].equalsIgnoreCase("help")) {
         if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(Component.text("Доступные чары:", NamedTextColor.GOLD));

            for(CustomEnchant ce : FUCKenchantsFOKEND.CustomEnchant.values()) {
               String var10001 = ce.name().toLowerCase(Locale.ROOT);
               sender.sendMessage(Component.text("• " + var10001 + " (" + ce.getDisplayName() + ") [макс. ур. " + ce.getMaxLevel() + "]", NamedTextColor.AQUA));
            }

            return true;
         } else if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
            sender.sendMessage(Component.text("У вас нет прав для выполнения этой команды!", NamedTextColor.RED));
            return true;
         } else if (args[0].equalsIgnoreCase("enchant")) {
            if (sender instanceof Player) {
               Player player = (Player)sender;
               if (args.length < 2) {
                  player.sendMessage(Component.text("Использование: /ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень]", NamedTextColor.RED));
                  return true;
               } else {
                  CustomEnchant enchant = this.parseEnchant(args[1]);
                  if (enchant == null) {
                     player.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                     return true;
                  } else {
                     ItemStack hand = player.getInventory().getItemInMainHand();
                     if (hand.getType().isAir()) {
                        player.sendMessage(Component.text("Возьмите предмет в руку!", NamedTextColor.RED));
                        return true;
                     } else if (!this.isEnchantApplicable(enchant, hand.getType()) && hand.getType() != Material.ENCHANTED_BOOK) {
                        player.sendMessage(Component.text("Этот чар нельзя применить на данный предмет!", NamedTextColor.RED));
                        return true;
                     } else if (this.hasConflictingCustomEnchant(hand, enchant)) {
                        player.sendMessage(Component.text("Этот чар конфликтует с другим зачарованием на предмете!", NamedTextColor.RED));
                        return true;
                     } else {
                        int level = 1;
                        if (args.length >= 3) {
                           try {
                              level = Integer.parseInt(args[2]);
                           } catch (NumberFormatException var10) {
                           }
                        }

                        level = Math.max(1, Math.min(level, enchant.getMaxLevel()));
                        enchant.apply(hand, level);
                        String formatted = enchant.getMaxLevel() == 1 ? enchant.getDisplayName() : enchant.getDisplayName() + " " + FUCKenchantsFOKEND.CustomEnchant.romanOf(level);
                        player.sendMessage(Component.text("Предмет зачарован: " + formatted, NamedTextColor.GREEN));
                        return true;
                     }
                  }
               }
            } else {
               sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
               return true;
            }
         } else if (!args[0].equalsIgnoreCase("book")) {
            sender.sendMessage(Component.text("Неизвестная подкоманда. Используйте /ce help", NamedTextColor.RED));
            return true;
         } else if (!(sender instanceof Player)) {
            sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
            return true;
         } else {
            Player playerx = (Player)sender;
            if (args.length < 2) {
               playerx.sendMessage(Component.text("Использование: /ce book <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень]", NamedTextColor.RED));
               return true;
            } else {
               CustomEnchant enchant = this.parseEnchant(args[1]);
               if (enchant == null) {
                  playerx.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                  return true;
               } else {
                  int level = 1;
                  if (args.length >= 3) {
                     try {
                        level = Integer.parseInt(args[2]);
                     } catch (NumberFormatException var11) {
                     }
                  }

                  level = Math.max(1, Math.min(level, enchant.getMaxLevel()));
                  ItemStack book = createEnchantedBook(enchant, level);
                  Map<Integer, ItemStack> left = playerx.getInventory().addItem(new ItemStack[]{book});

                  for(ItemStack drop : left.values()) {
                     playerx.getWorld().dropItemNaturally(playerx.getLocation(), drop);
                  }

                  String formatted = enchant.getMaxLevel() == 1 ? enchant.getDisplayName() : enchant.getDisplayName() + " " + FUCKenchantsFOKEND.CustomEnchant.romanOf(level);
                  playerx.sendMessage(Component.text("Выдана книга: " + formatted, NamedTextColor.GREEN));
                  return true;
               }
            }
         }
      } else {
         sender.sendMessage(Component.text("--- Кастомные зачарования /ce ---", NamedTextColor.GOLD));
         sender.sendMessage(Component.text("/ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень] - зачаровать в руке", NamedTextColor.YELLOW));
         sender.sendMessage(Component.text("/ce book <drill|pull|jackal|ash|gravedigger|shadow_deal|adaptation|resilience> [уровень] - выдать книгу", NamedTextColor.YELLOW));
         sender.sendMessage(Component.text("/ce list - список чар", NamedTextColor.YELLOW));
         return true;
      }
   }

   public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
      return this.handleTabComplete(sender, args);
   }

   private List<String> handleTabComplete(@NotNull CommandSender sender, @NotNull String[] args) {
      if (args.length == 0) {
         return !sender.hasPermission("customenchants.admin") && !sender.isOp() ? List.of("list", "help") : List.of("enchant", "book", "list", "help");
      } else if (args.length == 1) {
         return !sender.hasPermission("customenchants.admin") && !sender.isOp() ? this.filter(List.of("list", "help"), args[0]) : this.filter(List.of("enchant", "book", "list", "help"), args[0]);
      } else if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
         return Collections.emptyList();
      } else if (args.length != 2 || !args[0].equalsIgnoreCase("enchant") && !args[0].equalsIgnoreCase("book")) {
         if (args.length == 3 && (args[0].equalsIgnoreCase("enchant") || args[0].equalsIgnoreCase("book"))) {
            CustomEnchant ce = this.parseEnchant(args[1]);
            if (ce != null) {
               List<String> lvls = new ArrayList();

               for(int i = 1; i <= ce.getMaxLevel(); ++i) {
                  lvls.add(String.valueOf(i));
               }

               return this.filter(lvls, args[2]);
            }
         }

         return Collections.emptyList();
      } else {
         return this.filter(Arrays.stream(FUCKenchantsFOKEND.CustomEnchant.values()).map((e) -> e.name().toLowerCase(Locale.ROOT)).toList(), args[1]);
      }
   }

   private List<String> filter(List<String> list, String prefix) {
      return list.stream().filter((s) -> s.toLowerCase(Locale.ROOT).startsWith(prefix.toLowerCase(Locale.ROOT))).toList();
   }

   private CustomEnchant parseEnchant(String name) {
      try {
         return FUCKenchantsFOKEND.CustomEnchant.valueOf(name.toUpperCase(Locale.ROOT));
      } catch (IllegalArgumentException var3) {
         return null;
      }
   }

   public static ItemStack createEnchantedBook(CustomEnchant enchant, int level) {
      ItemStack book = new ItemStack(Material.ENCHANTED_BOOK);
      enchant.apply(book, level);
      return book;
   }

   private boolean hasConflictingCustomEnchant(ItemStack item, CustomEnchant candidate) {
      if (item != null && !item.getType().isAir()) {
         for(CustomEnchant other : FUCKenchantsFOKEND.CustomEnchant.values()) {
            if (other != candidate && candidate.conflictsWith(other) && other.getLevel(item) > 0) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPlayerInteract(PlayerInteractEvent event) {
      Player player = event.getPlayer();
      if (this.isAshActive(player)) {
         event.setCancelled(true);
      } else {
         Long reviveTick = (Long)this.recentReviveClickTick.get(player.getUniqueId());
         if (reviveTick == null || (long)Bukkit.getCurrentTick() - reviveTick > 1L || event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getBlockFace() != null) {
               this.lastHitFace.put(player.getUniqueId(), event.getBlockFace());
            }
         } else {
            event.setCancelled(true);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBlockDamage(BlockDamageEvent event) {
      if (this.isAshActive(event.getPlayer())) {
         event.setCancelled(true);
      } else if (event.getBlockFace() != null) {
         this.lastHitFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
      }

   }

   private String blockKey(Block block) {
      String var10000 = String.valueOf(block.getWorld().getUID());
      return var10000 + ":" + block.getX() + ":" + block.getY() + ":" + block.getZ();
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBlockPlace(BlockPlaceEvent event) {
      if (this.isAshActive(event.getPlayer())) {
         event.setCancelled(true);
      } else {
         Block block = event.getBlockPlaced();
         if (block.getY() < 40 && this.isGravediggerBlock(block.getType())) {
            if (this.placedGravediggerBlocks.size() > 20000) {
               this.placedGravediggerBlocks.clear();
            }

            this.placedGravediggerBlocks.add(this.blockKey(block));
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravedigger(BlockBreakEvent event) {
      Block block = event.getBlock();
      if (!this.breakingSet.contains(block)) {
         Player player = event.getPlayer();
         if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR && !this.isAshActive(player)) {
            boolean wasPlacedByPlayer = this.placedGravediggerBlocks.remove(this.blockKey(block));
            if (!wasPlacedByPlayer) {
               ItemStack tool = player.getInventory().getItemInMainHand();
               if (FUCKenchantsFOKEND.CustomEnchant.DRILL.getLevel(tool) <= 0) {
                  int level = FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.getLevel(tool);
                  if (level > 0 && block.getY() < 40 && isGravediggerApplicable(tool.getType())) {
                     Material type = block.getType();
                     if (this.isGravediggerBlock(type)) {
                        double chance = 0.005;
                        if (!(ThreadLocalRandom.current().nextDouble() >= chance)) {
                           Location location = block.getLocation();
                           Bukkit.getScheduler().runTaskLater(this, () -> this.createGravediggerChest(location, player), 1L);
                        }
                     }
                  }
               }
            }
         }
      }

   }

   private boolean isGravediggerBlock(Material material) {
      boolean var10000;
      switch (material) {
         case DIRT:
         case GRASS_BLOCK:
         case COARSE_DIRT:
         case ROOTED_DIRT:
         case PODZOL:
         case MYCELIUM:
         case MUD:
         case DIRT_PATH:
         case FARMLAND:
         case CLAY:
         case SAND:
         case RED_SAND:
         case GRAVEL:
         case SOUL_SAND:
         case SOUL_SOIL:
         case SUSPICIOUS_SAND:
         case SUSPICIOUS_GRAVEL:
            var10000 = true;
            break;
         default:
            var10000 = false;
      }

      return var10000;
   }

   private void createGravediggerChest(Location location, Player player) {
      if (location.getWorld() != null && location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4) && location.getBlock().getType().isAir()) {
         Block block = location.getBlock();
         block.setType(Material.CHEST, false);
         BlockState var5 = block.getState();
         if (var5 instanceof Chest) {
            Chest chest = (Chest)var5;
            chest.getPersistentDataContainer().set(this.gravediggerChestKey, PersistentDataType.BYTE, (byte)1);
            chest.update(true, false);
            this.pendingGravediggerChests.add(this.blockKey(block));
            BlockState var6 = block.getState();
            if (var6 instanceof Chest) {
               Chest liveChest = (Chest)var6;
               ThreadLocalRandom var13 = ThreadLocalRandom.current();
               LootTable table = LootTables.DESERT_PYRAMID.getLootTable();
               Collection<ItemStack> loot = table.populateLoot(var13, (new LootContext.Builder(location)).build());
               liveChest.getBlockInventory().addItem((ItemStack[])loot.toArray(new ItemStack[0]));
               int extraRolls = var13.nextInt(2, 5);

               for(int i = 0; i < extraRolls; ++i) {
                  ItemStack bonus = this.rollValuableGravediggerLoot(var13);
                  if (bonus != null) {
                     liveChest.getBlockInventory().addItem(new ItemStack[]{bonus});
                  }
               }

               location.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, location.clone().add((double)0.5F, 0.7, (double)0.5F), 8, (double)0.25F, 0.2, (double)0.25F, 0.01);
               location.getWorld().playSound(location, Sound.BLOCK_CHEST_LOCKED, 0.8F, 1.2F);
               if (player.isOnline()) {
                  player.sendMessage(Component.text("Могильщик нашёл сундук с добычей! (45% шанс открыть без взрыва)", NamedTextColor.GOLD));
               }
            }
         }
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
         List<CustomEnchant> allowedLoot = java.util.Arrays.stream(FUCKenchantsFOKEND.CustomEnchant.values())
                 .filter(e -> e != CustomEnchant.ADAPTATION && e != CustomEnchant.GRAVEDIGGER && e != CustomEnchant.GRAVITY_LEAP)
                 .toList();
         CustomEnchant chosen = allowedLoot.get(rnd.nextInt(allowedLoot.size()));
         int chosenLvl = rnd.nextInt(1, chosen.getMaxLevel() + 1);
         return createEnchantedBook(chosen, chosenLvl);
      }
   }

   private boolean isPendingGravediggerChest(Block block) {
      if (block != null && block.getType() == Material.CHEST) {
         if (this.pendingGravediggerChests.contains(this.blockKey(block))) {
            return true;
         } else {
            BlockState var3 = block.getState();
            boolean var10000;
            if (var3 instanceof Chest) {
               Chest chest = (Chest)var3;
               var10000 = chest.getPersistentDataContainer().has(this.gravediggerChestKey, PersistentDataType.BYTE);
            } else {
               var10000 = false;
            }

            return var10000;
         }
      } else {
         return false;
      }
   }

   private List<Block> pendingGravediggerBlocks(InventoryHolder holder) {
      List<Block> out = new java.util.ArrayList<>(2);
      if (holder instanceof Chest chest) {
         if (this.isPendingGravediggerChest(chest.getBlock())) {
            out.add(chest.getBlock());
         }
      } else if (holder instanceof org.bukkit.block.DoubleChest dc) {
         for (InventoryHolder side : new InventoryHolder[]{dc.getLeftSide(false), dc.getRightSide(false)}) {
            if (side instanceof Chest chest && this.isPendingGravediggerChest(chest.getBlock())) {
               out.add(chest.getBlock());
            }
         }
      }
      return out;
   }

   private void clearPendingGravediggerFlag(Block block) {
      this.pendingGravediggerChests.remove(this.blockKey(block));
      BlockState var3 = block.getState();
      if (var3 instanceof Chest chest) {
         if (chest.getPersistentDataContainer().has(this.gravediggerChestKey, PersistentDataType.BYTE)) {
            chest.getSnapshotInventory().setContents(chest.getBlockInventory().getContents());
            chest.getPersistentDataContainer().remove(this.gravediggerChestKey);
            chest.update(true, false);
         }
      }

   }

   private void explodeGravediggerChest(Block block, Player player) {
      this.pendingGravediggerChests.remove(this.blockKey(block));
      BlockState var4 = block.getState();
      if (var4 instanceof Chest chest) {
         chest.getBlockInventory().clear();
         chest.getSnapshotInventory().clear();
         chest.getPersistentDataContainer().remove(this.gravediggerChestKey);
         chest.update(true, false);
      }

      block.setType(Material.AIR, false);
      Location center = block.getLocation().add((double)0.5F, (double)0.5F, (double)0.5F);
      block.getWorld().createExplosion(center, 3.0F, false, false);
      block.getWorld().spawnParticle(Particle.EXPLOSION_EMITTER, center, 1);
      block.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 1.0F, 1.0F);
      if (player != null && player.isOnline()) {
         player.sendMessage(Component.text("Не повезло! Сундук Могильщика взорвался!", NamedTextColor.RED));
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravediggerChestOpen(InventoryOpenEvent event) {
      HumanEntity var3 = event.getPlayer();
      if (var3 instanceof Player player) {
         // A gravedigger chest may have been merged into a double chest by placing a chest next to it:
         // then the holder is a DoubleChest, and both halves must be checked.
         for (Block var6 : this.pendingGravediggerBlocks(event.getInventory().getHolder())) {
            if (ThreadLocalRandom.current().nextDouble() < 0.45) {
               this.clearPendingGravediggerFlag(var6);
               player.playSound(var6.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
               player.sendMessage(Component.text("Повезло! Сундук Могильщика успешно открыт!", NamedTextColor.GREEN));
            } else {
               event.setCancelled(true);
               this.explodeGravediggerChest(var6, player);
               return;
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.LOWEST,
      ignoreCancelled = true
   )
   public void onGravediggerChestBreakAttempt(BlockBreakEvent event) {
      Block block = event.getBlock();
      if (this.isPendingGravediggerChest(block)) {
         Player player = event.getPlayer();
         if (ThreadLocalRandom.current().nextDouble() < 0.45) {
            this.clearPendingGravediggerFlag(block);
            player.playSound(block.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 0.7F, 1.4F);
            player.sendMessage(Component.text("Повезло! Сундук Могильщика не взорвался!", NamedTextColor.GREEN));
         } else {
            event.setCancelled(true);
            this.explodeGravediggerChest(block, player);
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravediggerChestHopper(InventoryMoveItemEvent event) {
      if (!this.pendingGravediggerBlocks(event.getSource().getHolder()).isEmpty()) {
         event.setCancelled(true);
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravediggerEntityExplode(EntityExplodeEvent event) {
      event.blockList().removeIf(this::isPendingGravediggerChest);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravediggerBlockExplode(BlockExplodeEvent event) {
      event.blockList().removeIf(this::isPendingGravediggerChest);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onShadowDealBow(EntityShootBowEvent event) {
      LivingEntity var3 = event.getEntity();
      if (var3 instanceof Player p) {
         if (this.isAshActive(p)) {
            event.setCancelled(true);
            return;
         }
      }

      if (event.getEntity() instanceof Player) {
         Entity var5 = event.getProjectile();
         if (var5 instanceof AbstractArrow) {
            AbstractArrow arrow = (AbstractArrow)var5;
            if (!(arrow instanceof Trident) && FUCKenchantsFOKEND.CustomEnchant.SHADOW_DEAL.getLevel(event.getBow()) > 0) {
               arrow.getPersistentDataContainer().set(this.shadowDealArrowKey, PersistentDataType.BYTE, (byte)1);
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onShadowDealSelfDamage(EntityDamageByEntityEvent event) {
      Entity var4 = event.getDamager();
      if (var4 instanceof AbstractArrow arrow) {
         if (arrow.getPersistentDataContainer().has(this.shadowDealArrowKey, PersistentDataType.BYTE)) {
            ProjectileSource var5 = arrow.getShooter();
            if (var5 instanceof Player) {
               Player shooter = (Player)var5;
               if (event.getEntity().equals(shooter)) {
                  event.setCancelled(true);
                  return;
               }
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = false
   )
   public void onShadowDealHit(ProjectileHitEvent event) {
      Projectile var4 = event.getEntity();
      if (var4 instanceof AbstractArrow arrow) {
         if (arrow.getPersistentDataContainer().has(this.shadowDealArrowKey, PersistentDataType.BYTE)) {
            ProjectileSource var17 = arrow.getShooter();
            if (var17 instanceof Player) {
               Player shooter = (Player)var17;
               if (shooter.equals(event.getHitEntity())) {
                  event.setCancelled(true);
                  if (this.isAshActive(shooter)) {
                     arrow.remove();
                     return;
                  }

                  long now = System.currentTimeMillis();
                  long readyAt = (Long)shooter.getPersistentDataContainer().getOrDefault(this.shadowDealCooldownKey, PersistentDataType.LONG, 0L);
                  if (readyAt > now) {
                     shooter.sendMessage(Component.text("Теневая Сделка перезаряжается: " + Math.max(1L, (readyAt - now + 999L) / 1000L) + " сек.", NamedTextColor.RED));
                     arrow.remove();
                     return;
                  }

                  shooter.getPersistentDataContainer().set(this.shadowDealCooldownKey, PersistentDataType.LONG, now + 40000L);
                  int stolen = 0;

                  for(Entity nearby : shooter.getNearbyEntities((double)10.0F, (double)10.0F, (double)10.0F)) {
                     if (nearby instanceof LivingEntity) {
                        LivingEntity enemy = (LivingEntity)nearby;
                        if (this.isShadowDealEnemy(shooter, enemy) && !(enemy.getLocation().distanceSquared(shooter.getLocation()) > (double)100.0F)) {
                           List<PotionEffect> beneficial = enemy.getActivePotionEffects().stream().filter((effectx) -> effectx.getType().getCategory() == PotionEffectTypeCategory.BENEFICIAL).toList();
                           if (!beneficial.isEmpty()) {
                              PotionEffect effect = (PotionEffect)beneficial.get(ThreadLocalRandom.current().nextInt(beneficial.size()));
                              enemy.removePotionEffect(effect.getType());
                              PotionEffect existing = shooter.getPotionEffect(effect.getType());
                              int newAmplifier = existing != null ? Math.max(existing.getAmplifier(), effect.getAmplifier()) : effect.getAmplifier();
                              int newDuration = existing != null && existing.getAmplifier() >= effect.getAmplifier() ? Math.max(existing.getDuration(), effect.getDuration()) : effect.getDuration();
                              shooter.addPotionEffect(new PotionEffect(effect.getType(), newDuration, newAmplifier, effect.isAmbient(), effect.hasParticles(), effect.hasIcon()));
                              ++stolen;
                           }
                        }
                     }
                  }

                  shooter.sendMessage(Component.text(stolen == 0 ? "Теневая Сделка не нашла положительных эффектов поблизости." : "Теневая Сделка украла эффектов: " + stolen, NamedTextColor.DARK_PURPLE));
                  arrow.remove();
                  return;
               }
            }
         }
      }

   }

   private boolean isShadowDealEnemy(Player shooter, LivingEntity entity) {
      if (entity.isValid() && !entity.isDead()) {
         if (entity instanceof Player) {
            Player other = (Player)entity;
            if (other.equals(shooter)) {
               return false;
            } else {
               return other.getGameMode() != GameMode.CREATIVE && other.getGameMode() != GameMode.SPECTATOR ? !this.isAshActive(other) : false;
            }
         } else {
            return entity instanceof Enemy;
         }
      } else {
         return false;
      }
   }

   private BlockFace resolveBreakFace(Player player) {
      RayTraceResult ray = player.rayTraceBlocks((double)6.0F);
      if (ray != null && ray.getHitBlockFace() != null) {
         return ray.getHitBlockFace();
      } else {
         BlockFace cached = (BlockFace)this.lastHitFace.get(player.getUniqueId());
         if (cached != null) {
            return cached;
         } else {
            float pitch = player.getLocation().getPitch();
            if (pitch > 45.0F) {
               return BlockFace.UP;
            } else {
               return pitch < -45.0F ? BlockFace.DOWN : player.getFacing().getOppositeFace();
            }
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBlockBreak(BlockBreakEvent event) {
      Block origin = event.getBlock();
      if (!this.breakingSet.contains(origin)) {
         Player player = event.getPlayer();
         if (this.isAshActive(player)) {
            event.setCancelled(true);
         } else if (player.getGameMode() != GameMode.CREATIVE && player.getGameMode() != GameMode.SPECTATOR) {
            ItemStack tool = player.getInventory().getItemInMainHand();
            if (FUCKenchantsFOKEND.CustomEnchant.DRILL.getLevel(tool) > 0 && isDrillApplicable(tool.getType())) {
               Material originType = origin.getType();
               float originHardness = originType.getHardness();
               if (!(originHardness <= 0.0F) && origin.isPreferredTool(tool)) {
                  BlockFace face = (BlockFace)this.lastHitFace.getOrDefault(player.getUniqueId(), this.resolveBreakFace(player));
                  int minX = 0;
                  int maxX = 0;
                  int minY = 0;
                  int maxY = 0;
                  int minZ = 0;
                  int maxZ = 0;
                  if (face != BlockFace.UP && face != BlockFace.DOWN) {
                     if (face != BlockFace.NORTH && face != BlockFace.SOUTH) {
                        if (face == BlockFace.EAST || face == BlockFace.WEST) {
                           minZ = -1;
                           maxZ = 1;
                           minY = -1;
                           maxY = 1;
                        }
                     } else {
                        minX = -1;
                        maxX = 1;
                        minY = -1;
                        maxY = 1;
                     }
                  } else {
                     minX = -1;
                     maxX = 1;
                     minZ = -1;
                     maxZ = 1;
                  }

                  for(int x = minX; x <= maxX; ++x) {
                     for(int y = minY; y <= maxY; ++y) {
                        for(int z = minZ; z <= maxZ; ++z) {
                           if (x != 0 || y != 0 || z != 0) {
                              ItemStack currentTool = player.getInventory().getItemInMainHand();
                              if (currentTool.getType().isAir() || FUCKenchantsFOKEND.CustomEnchant.DRILL.getLevel(currentTool) <= 0) {
                                 return;
                              }

                              Block target = origin.getRelative(x, y, z);
                              Material targetType = target.getType();
                              if (!targetType.isAir() && !target.isLiquid() && !UNBREAKABLE.contains(targetType)) {
                                 float targetHardness = targetType.getHardness();
                                 if (!(targetHardness < 0.0F) && (!(targetHardness > originHardness * 3.5F) || !(targetHardness > originHardness + 6.0F)) && target.isPreferredTool(currentTool)) {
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
                     }
                  }
               }
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onTridentLaunch(ProjectileLaunchEvent event) {
      Projectile var3 = event.getEntity();
      if (var3 instanceof Trident trident) {
         ProjectileSource var4 = trident.getShooter();
         if (var4 instanceof Player shooter) {
            if (this.isAshActive(shooter)) {
               event.setCancelled(true);
               return;
            }
         }

         ItemStack tridentItem = trident.getItemStack();
         if (tridentItem != null && tridentItem.getType() == Material.TRIDENT) {
            int pullLvl = FUCKenchantsFOKEND.CustomEnchant.PULL.getLevel(tridentItem);
            if (pullLvl > 0) {
               trident.getPersistentDataContainer().set(this.tridentPullKey, PersistentDataType.INTEGER, pullLvl);
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
      Entity var3 = event.getDamager();
      if (var3 instanceof Player attacker) {
         if (this.isAshActive(attacker)) {
            event.setCancelled(true);
            return;
         }
      }

      var3 = event.getEntity();
      if (var3 instanceof LivingEntity victim) {
         if (victim instanceof Player p) {
            if (this.isAshActive(p)) {
               return;
            }
         }

         Entity var4 = event.getDamager();
         if (var4 instanceof Player attacker) {
            if (event.getCause() == DamageCause.ENTITY_ATTACK || event.getCause() == DamageCause.ENTITY_SWEEP_ATTACK) {
               ItemStack weapon = attacker.getInventory().getItemInMainHand();
               int pullLvl = FUCKenchantsFOKEND.CustomEnchant.PULL.getLevel(weapon);
               if (pullLvl > 0 && victim.getLocation().distanceSquared(attacker.getLocation()) >= 0.64) {
                  this.pullEntity(victim, attacker, pullLvl);
               }

               return;
            }
         }

         Entity damager = event.getDamager();
         if (damager instanceof Trident trident) {
            ProjectileSource shooterSrc = trident.getShooter();
            if (shooterSrc instanceof Player shooter) {
               if (!victim.equals(shooter)) {
                  Integer tPull = (Integer)trident.getPersistentDataContainer().get(this.tridentPullKey, PersistentDataType.INTEGER);
                  if (tPull != null && tPull > 0) {
                     this.pullEntity(victim, shooter, tPull);
                  }
               }
            }
         }
      }

   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onChestplateCustomEnchantsDamage(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player defender) {
         if (!this.isAshActive(defender)) {
            if (!this.isUnpreventableDeathCause(event.getCause())) {
               UUID id = defender.getUniqueId();
               if (!this.applyingDelayedDamage.contains(id)) {
                  ItemStack chest = defender.getInventory().getChestplate();
                  if (chest != null && !chest.getType().isAir()) {
                     EntityDamageEvent.DamageCause cause = event.getCause();
                     long now = System.currentTimeMillis();
                     int adaptLvl = FUCKenchantsFOKEND.CustomEnchant.ADAPTATION.getLevel(chest);
                     if (adaptLvl > 0) {
                        Map<EntityDamageEvent.DamageCause, Long> immunities = (Map)this.adaptationImmunities.get(id);
                        if (immunities != null) {
                           Long expiresAt = (Long)immunities.get(cause);
                           if (expiresAt != null) {
                              if (now < expiresAt) {
                                 event.setCancelled(true);
                                 defender.playSound(defender.getLocation(), Sound.ITEM_SHIELD_BLOCK, 0.9F, 1.5F);
                                 defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add((double)0.0F, 1.1, (double)0.0F), 8, (double)0.25F, 0.3, (double)0.25F, 0.05);
                                 long remainingSec = (expiresAt - now + 999L) / 1000L;
                                 defender.sendActionBar(Component.text("✦ Адаптация: Заблокирован урон [" + this.formatCause(cause) + "] (" + remainingSec + " сек.)", NamedTextColor.AQUA));
                                 return;
                              }

                              immunities.remove(cause);
                           }
                        }
                     }

                     if (adaptLvl > 0 && event.getDamage() > (double)0.0F) {
                        Long cdUntil = (Long)this.adaptationCooldowns.get(id);
                        if (cdUntil != null) {
                           if (now < cdUntil) {
                              long remCd = (cdUntil - now + 999L) / 1000L;
                              defender.sendActionBar(Component.text("⏳ Адаптация на перезарядке: " + remCd + " сек.", NamedTextColor.RED));
                           } else {
                              this.adaptationCooldowns.remove(id);
                           }
                        }

                        if (!this.adaptationCooldowns.containsKey(id)) {
                           Map<EntityDamageEvent.DamageCause, AdaptationCauseTracker> playerTrackers = (Map)this.adaptationHitTrackers.computeIfAbsent(id, (k) -> new HashMap());
                           AdaptationCauseTracker tracker = (AdaptationCauseTracker)playerTrackers.computeIfAbsent(cause, (k) -> new AdaptationCauseTracker());
                           if (now - tracker.lastHitMillis > 20000L) {
                              tracker.hits = 1;
                           } else {
                              ++tracker.hits;
                           }

                           tracker.lastHitMillis = now;
                           int neededHits = adaptLvl >= 2 ? 8 : 12;
                           long immunityDuration = adaptLvl >= 2 ? 30000L : 15000L;
                           if (tracker.hits >= neededHits) {
                              tracker.hits = 0;
                              playerTrackers.clear();
                              ((Map)this.adaptationImmunities.computeIfAbsent(id, (k) -> new HashMap())).put(cause, now + immunityDuration);
                              this.adaptationCooldowns.put(id, now + immunityDuration + 30000L);
                              int sec = (int)(immunityDuration / 1000L);
                              defender.sendMessage(Component.text("✦ Адаптация: Получен иммунитет к типу урона [" + this.formatCause(cause) + "] на " + sec + " сек.! (Перезарядка: 30 сек.)", NamedTextColor.GOLD));
                              defender.playSound(defender.getLocation(), Sound.ITEM_ARMOR_EQUIP_NETHERITE, 1.0F, 1.2F);
                              defender.playSound(defender.getLocation(), Sound.BLOCK_BEACON_ACTIVATE, 0.8F, 1.6F);
                              defender.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, defender.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 20, 0.3, (double)0.5F, 0.3, 0.1);
                           } else {
                              defender.sendActionBar(Component.text("✦ Адаптация [" + this.formatCause(cause) + "]: " + tracker.hits + "/" + neededHits + " ударов", NamedTextColor.YELLOW));
                           }
                        }
                     }

                     int resLvl = FUCKenchantsFOKEND.CustomEnchant.RESILIENCE.getLevel(chest);
                     if (resLvl > 0 && event.getDamage() > (double)0.0F) {
                        double delayFraction = resLvl >= 2 ? 0.35 : 0.2;
                        double delayedAmount = event.getDamage() * delayFraction;
                        event.setDamage(event.getDamage() * ((double)1.0F - delayFraction));
                        this.addResilienceDamage(defender, delayedAmount);
                        defender.getWorld().spawnParticle(Particle.ENCHANTED_HIT, defender.getLocation().add((double)0.0F, 1.2, (double)0.0F), 4, 0.2, 0.2, 0.2, 0.02);
                     }
                  }
               }
            }

            return;
         }
      }

   }

   @EventHandler(
      priority = EventPriority.MONITOR,
      ignoreCancelled = true
   )
   public void onResilienceGoldenAppleConsume(PlayerItemConsumeEvent event) {
      Material type = event.getItem().getType();
      if (type == Material.GOLDEN_APPLE || type == Material.ENCHANTED_GOLDEN_APPLE) {
         this.clearResilienceDamage(event.getPlayer(), true);
      }

   }

   private void addResilienceDamage(Player player, double delayedAmount) {
      if (!(delayedAmount <= 0.001)) {
         final UUID id = player.getUniqueId();
         List<DelayedDamageInstance> instances = (List)this.playerDelayedDamages.computeIfAbsent(id, (k) -> new ArrayList());
         instances.add(new DelayedDamageInstance(delayedAmount, 6));
         if (!this.resilienceTasks.containsKey(id)) {
            BukkitTask task = (new BukkitRunnable() {
               public void run() {
                  FUCKenchantsFOKEND.this.processResilienceTick(id);
               }
            }).runTaskTimer(this, 10L, 10L);
            this.resilienceTasks.put(id, task);
         }
      }

   }

   private void processResilienceTick(UUID id) {
      Player player = Bukkit.getPlayer(id);
      if (player != null && player.isOnline() && !player.isDead()) {
         List<DelayedDamageInstance> instances = (List)this.playerDelayedDamages.get(id);
         if (instances != null && !instances.isEmpty()) {
            double tickDamage = (double)0.0F;
            Iterator<DelayedDamageInstance> it = instances.iterator();

            while(it.hasNext()) {
               DelayedDamageInstance inst = (DelayedDamageInstance)it.next();
               tickDamage += inst.damagePerInterval;
               --inst.intervalsLeft;
               if (inst.intervalsLeft <= 0) {
                  it.remove();
               }
            }

            if (instances.isEmpty()) {
               this.clearResilienceDamageDirect(id);
            }

            if (tickDamage > 1.0E-4 && player.isOnline() && !player.isDead()) {
               this.applyingDelayedDamage.add(id);

               try {
                  player.setNoDamageTicks(0);
                  player.damage(tickDamage);
                  player.getWorld().spawnParticle(Particle.DAMAGE_INDICATOR, player.getLocation().add((double)0.0F, (double)1.0F, (double)0.0F), 2, 0.2, 0.2, 0.2, 0.02);
               } finally {
                  this.applyingDelayedDamage.remove(id);
               }
            }
         } else {
            this.clearResilienceDamageDirect(id);
         }
      } else {
         this.clearResilienceDamageDirect(id);
      }

   }

   private void clearResilienceDamage(Player player, boolean sendFeedback) {
      if (player != null) {
         UUID id = player.getUniqueId();
         boolean hadDamage = this.playerDelayedDamages.containsKey(id) && !((List)this.playerDelayedDamages.get(id)).isEmpty();
         this.clearResilienceDamageDirect(id);
         if (hadDamage && sendFeedback && player.isOnline()) {
            player.sendMessage(Component.text("✦ Стойкость: отложенный урон сброшен золотым яблоком!", NamedTextColor.GREEN));
            player.playSound(player.getLocation(), Sound.ITEM_ARMOR_EQUIP_GOLD, 1.0F, 1.4F);
            player.getWorld().spawnParticle(Particle.HEART, player.getLocation().add((double)0.0F, 1.2, (double)0.0F), 6, 0.3, 0.3, 0.3, 0.05);
         }
      }

   }

   private void clearResilienceDamageDirect(UUID id) {
      BukkitTask task = (BukkitTask)this.resilienceTasks.remove(id);
      if (task != null) {
         task.cancel();
      }

      this.playerDelayedDamages.remove(id);
   }

   private String formatCause(EntityDamageEvent.DamageCause cause) {
      if (cause == null) {
         return "Неизвестный";
      } else {
         String var10000;
         switch (cause) {
            case ENTITY_ATTACK:
            case ENTITY_SWEEP_ATTACK:
               var10000 = "Ближний бой";
               break;
            case PROJECTILE:
               var10000 = "Снаряды";
               break;
            case FIRE:
            case FIRE_TICK:
               var10000 = "Огонь";
               break;
            case LAVA:
               var10000 = "Лава";
               break;
            case FALL:
               var10000 = "Падение";
               break;
            case BLOCK_EXPLOSION:
            case ENTITY_EXPLOSION:
               var10000 = "Взрывы";
               break;
            case MAGIC:
               var10000 = "Магия";
               break;
            case WITHER:
               var10000 = "Иссушение";
               break;
            case POISON:
               var10000 = "Яд";
               break;
            case THORNS:
               var10000 = "Шипы";
               break;
            case DRAGON_BREATH:
               var10000 = "Дыхание дракона";
               break;
            case FREEZE:
               var10000 = "Замерзание";
               break;
            case LIGHTNING:
               var10000 = "Молния";
               break;
            case FALLING_BLOCK:
               var10000 = "Падающие блоки";
               break;
            case FLY_INTO_WALL:
               var10000 = "Удар о стену";
               break;
            case HOT_FLOOR:
               var10000 = "Магма";
               break;
            case CAMPFIRE:
               var10000 = "Костёр";
               break;
            case CRAMMING:
               var10000 = "Сдавливание";
               break;
            case DROWNING:
               var10000 = "Утопление";
               break;
            case STARVATION:
               var10000 = "Голод";
               break;
            case SONIC_BOOM:
               var10000 = "Звуковой удар";
               break;
            case CONTACT:
               var10000 = "Кактус";
               break;
            case SUFFOCATION:
               var10000 = "Удушение";
               break;
            default:
               var10000 = cause.name();
         }

         return var10000;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onJackalDamage(EntityDamageEvent event) {
      Entity var3 = event.getEntity();
      if (var3 instanceof Player defender) {
         if (!this.isAshActive(defender)) {
            if (!this.isUnpreventableDeathCause(event.getCause()) && !this.applyingDelayedDamage.contains(defender.getUniqueId())) {
               ItemStack[] armor = defender.getInventory().getArmorContents();
               if (armor.length >= 4) {
                  int minLevel = Integer.MAX_VALUE;

                  for(ItemStack piece : armor) {
                     if (piece == null || piece.getType().isAir()) {
                        return;
                     }

                     int lvl = FUCKenchantsFOKEND.CustomEnchant.JACKAL.getLevel(piece);
                     if (lvl <= 0) {
                        return;
                     }

                     minLevel = Math.min(minLevel, lvl);
                  }

                  AttributeInstance maxHpAttr = defender.getAttribute(Attribute.MAX_HEALTH);
                  double maxHealth = maxHpAttr != null ? maxHpAttr.getValue() : (double)20.0F;
                  if (!(event.getFinalDamage() < maxHealth * 0.3)) {
                     double var10000;
                     switch (minLevel) {
                        case 1 -> var10000 = 0.1;
                        case 2 -> var10000 = 0.15;
                        case 3 -> var10000 = 0.3;
                        case 4 -> var10000 = 0.6;
                        case 5 -> var10000 = 0.85;
                        default -> var10000 = (double)0.0F;
                     }

                     double reduction = var10000;
                     if (!(reduction <= (double)0.0F)) {
                        event.setDamage(event.getDamage() * ((double)1.0F - reduction));
                        this.damageArmorByFraction(defender, 0.17);
                     }
                  }
               }
            }

            return;
         }
      }

   }

   private void damageArmorByFraction(Player player, double fraction) {
      ItemStack[] armor = player.getInventory().getArmorContents();

      for(int i = 0; i < armor.length; ++i) {
         ItemStack piece = armor[i];
         if (piece != null && !piece.getType().isAir()) {
            ItemMeta meta = piece.getItemMeta();
            if (meta != null && !meta.isUnbreakable() && meta instanceof Damageable) {
               Damageable dmg = (Damageable)meta;
               int max = piece.getType().getMaxDurability();
               if (max > 0) {
                  int current = dmg.getDamage();
                  int remaining = max - current;
                  if (remaining <= 0) {
                     armor[i] = null;
                  } else {
                     int unbreaking = piece.getEnchantmentLevel(Enchantment.UNBREAKING);
                     double chanceToDamage = 0.6 + 0.4 / ((double)unbreaking + (double)1.0F);
                     int rawLoss = Math.max(1, (int)Math.ceil((double)max * fraction));
                     int actualLoss = 0;

                     for(int d = 0; d < rawLoss; ++d) {
                        if (ThreadLocalRandom.current().nextDouble() < chanceToDamage) {
                           ++actualLoss;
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
               }
            }
         }
      }

      player.getInventory().setArmorContents(armor);
   }

   private void pullEntity(LivingEntity victim, Player attacker, int level) {
      Bukkit.getScheduler().runTaskLater(this, () -> {
         if (victim.isValid() && attacker.isOnline() && victim.getWorld().equals(attacker.getWorld())) {
            Vector dir = attacker.getLocation().toVector().subtract(victim.getLocation().toVector());
            if (!(dir.lengthSquared() < 1.0E-4)) {
               double mult = level >= 2 ? (double)1.5F : 0.85;
               Vector vel = dir.normalize().multiply(mult);
               vel.setY(Math.max(0.35, Math.min(1.2, vel.getY() + (double)0.25F)));
               victim.setVelocity(vel);
            }
         }

      }, 1L);
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onEnchant(EnchantItemEvent event) {
      if (this.isAshActive(event.getEnchanter())) {
         event.setCancelled(true);
      } else {
         ItemStack item = event.getItem();
         if (!item.getType().isAir()) {
            Map<Enchantment, Integer> toAdd = event.getEnchantsToAdd();
            Enchantment drillEnch = FUCKenchantsFOKEND.CustomEnchant.DRILL.getEnchantment();
            Enchantment gravediggerEnch = FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.getEnchantment();
            if (drillEnch != null && gravediggerEnch != null && toAdd.containsKey(drillEnch) && toAdd.containsKey(gravediggerEnch)) {
               toAdd.remove(gravediggerEnch);
            }

            for(CustomEnchant ce : FUCKenchantsFOKEND.CustomEnchant.values()) {
               Enchantment ench = ce.getEnchantment();
               if (ench != null && toAdd.containsKey(ench)) {
                  return;
               }
            }

            int cost = event.getExpLevelCost();
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            boolean isBook = item.getType() == Material.BOOK;

            record Candidate(CustomEnchant enchant, int level) {
            }

            List<Candidate> rolled = new ArrayList();
            if ((isDrillApplicable(item.getType()) || isBook) && rnd.nextDouble() < (double)cost / (double)100.0F) {
               rolled.add(new Candidate(FUCKenchantsFOKEND.CustomEnchant.DRILL, 1));
            }

            if ((isPullApplicable(item.getType()) || isBook) && rnd.nextDouble() < (double)cost / (double)90.0F) {
               int lvl = cost >= 25 && rnd.nextDouble() < 0.35 ? 2 : 1;
               rolled.add(new Candidate(FUCKenchantsFOKEND.CustomEnchant.PULL, lvl));
            }

            if ((isJackalApplicable(item.getType()) || isBook) && rnd.nextDouble() < (double)cost / (double)80.0F) {
               int lvl;
               if (cost >= 30 && rnd.nextDouble() < (double)0.25F) {
                  lvl = 3;
               } else if (cost >= 20 && rnd.nextDouble() < 0.45) {
                  lvl = 2;
               } else {
                  lvl = 1;
               }

               rolled.add(new Candidate(FUCKenchantsFOKEND.CustomEnchant.JACKAL, lvl));
            }

            if ((isAshApplicable(item.getType()) || isBook) && rnd.nextDouble() < (double)cost / (double)150.0F) {
               rolled.add(new Candidate(FUCKenchantsFOKEND.CustomEnchant.ASH, 1));
            }

            if ((isShadowDealApplicable(item.getType()) || isBook) && rnd.nextDouble() < (double)cost / (double)140.0F) {
               rolled.add(new Candidate(FUCKenchantsFOKEND.CustomEnchant.SHADOW_DEAL, 1));
            }

            if (!rolled.isEmpty()) {
               Candidate chosen = (Candidate)rolled.get(rnd.nextInt(rolled.size()));
               Enchantment chosenBukkit = chosen.enchant().getEnchantment();
               if (chosenBukkit != null) {
                  for(Enchantment existing : toAdd.keySet()) {
                     if (chosenBukkit.conflictsWith(existing)) {
                        return;
                     }
                  }

                  toAdd.put(chosenBukkit, chosen.level());
               } else {
                  chosen.enchant().apply(item, chosen.level());
               }
            }
         }
      }

   }

   private boolean hasConflictingVanillaEnchant(ItemMeta targetMeta, Enchantment candidate) {
      Map var10000;
      if (targetMeta instanceof EnchantmentStorageMeta esm) {
         var10000 = esm.getStoredEnchants();
      } else {
         var10000 = targetMeta.getEnchants();
      }

      Map<Enchantment, Integer> existing = var10000;

      for(Enchantment ench : existing.keySet()) {
         if (!ench.equals(candidate) && candidate.conflictsWith(ench)) {
            return true;
         }
      }

      return false;
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPrepareAnvil(PrepareAnvilEvent event) {
      AnvilInventory inv = event.getInventory();
      ItemStack first = inv.getItem(0);
      ItemStack second = inv.getItem(1);
      if (first != null && !first.getType().isAir() && first.getAmount() <= 1 && second != null && !second.getType().isAir()) {
         this.migrateLegacyItem(first);
         this.migrateLegacyItem(second);
         boolean leftBook = first.getType() == Material.ENCHANTED_BOOK;
         boolean rightBook = second.getType() == Material.ENCHANTED_BOOK;
         boolean sameItems = !leftBook && !rightBook && first.getType() == second.getType();
         if ((!leftBook || rightBook) && (rightBook || sameItems)) {
            ItemMeta firstMeta = first.getItemMeta();
            ItemMeta secondMeta = second.getItemMeta();
            if (firstMeta != null && secondMeta != null) {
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
                     String currentPlain = resultMeta.hasDisplayName() && resultMeta.displayName() != null ? PlainTextComponentSerializer.plainText().serialize(resultMeta.displayName()) : "";
                     if (!renameText.equals(currentPlain)) {
                        resultMeta.displayName(Component.text(renameText));
                        ++fallbackCost;
                     }
                  }

                  Map<Enchantment, Integer> sourceVanilla = new HashMap();
                  if (secondMeta instanceof EnchantmentStorageMeta) {
                     EnchantmentStorageMeta esm = (EnchantmentStorageMeta)secondMeta;
                     sourceVanilla.putAll(esm.getStoredEnchants());
                  } else {
                     sourceVanilla.putAll(secondMeta.getEnchants());
                  }

                  for(Map.Entry<Enchantment, Integer> e : sourceVanilla.entrySet()) {
                     Enchantment ench = (Enchantment)e.getKey();
                     if ((leftBook || ench.canEnchantItem(result)) && !this.hasConflictingVanillaEnchant(resultMeta, ench)) {
                        int var10000;
                        if (resultMeta instanceof EnchantmentStorageMeta) {
                           EnchantmentStorageMeta resEsm = (EnchantmentStorageMeta)resultMeta;
                           var10000 = resEsm.getStoredEnchantLevel(ench);
                        } else {
                           var10000 = resultMeta.getEnchantLevel(ench);
                        }

                        int baseLvl = var10000;
                        int srcLvl = (Integer)e.getValue();
                        int newLvl = baseLvl > 0 && baseLvl == srcLvl ? Math.min(baseLvl + 1, ench.getMaxLevel()) : Math.max(baseLvl, srcLvl);
                        if (resultMeta instanceof EnchantmentStorageMeta) {
                           EnchantmentStorageMeta resEsmx = (EnchantmentStorageMeta)resultMeta;
                           resEsmx.addStoredEnchant(ench, newLvl, true);
                        } else {
                           resultMeta.addEnchant(ench, newLvl, true);
                        }

                        if (newLvl > baseLvl) {
                           fallbackCost += Math.max(1, newLvl);
                        }
                     }
                  }

                  result.setItemMeta(resultMeta);
               }

               boolean customAppliedToResult = false;
               boolean secondContributedCustom = false;
               int customCostAdded = 0;

               for(CustomEnchant enchant : FUCKenchantsFOKEND.CustomEnchant.values()) {
                  int lvl1 = enchant.getLevel(first);
                  int lvl2 = enchant.getLevel(second);
                  if ((lvl1 != 0 || lvl2 != 0) && (leftBook || this.isEnchantApplicable(enchant, first.getType()))) {
                     if (lvl1 == 0 && this.hasConflictingCustomEnchant(first, enchant)) {
                        ItemMeta cleanMeta = result.getItemMeta();
                        if (cleanMeta != null && enchant.remove(cleanMeta)) {
                           result.setItemMeta(cleanMeta);
                        }
                     } else if (lvl1 != 0 || !this.hasConflictingCustomEnchant(result, enchant)) {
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
                  }
               }

               if (FUCKenchantsFOKEND.CustomEnchant.DRILL.getLevel(result) > 0 && FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.getLevel(result) > 0) {
                  ItemMeta meta = result.getItemMeta();
                  if (meta != null) {
                     if (FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.getLevel(first) > 0 && FUCKenchantsFOKEND.CustomEnchant.DRILL.getLevel(first) == 0) {
                        FUCKenchantsFOKEND.CustomEnchant.DRILL.remove(meta);
                     } else {
                        FUCKenchantsFOKEND.CustomEnchant.GRAVEDIGGER.remove(meta);
                     }

                     result.setItemMeta(meta);
                  }
               }

               if (this.sameMaterialsAndEnchantments(first, result) && this.sameDisplayName(first, result) && !this.isDamagedRepair(first, second, result)) {
                  event.setResult((ItemStack)null);
               } else if ((hasVanillaResult || secondContributedCustom) && customAppliedToResult) {
                  event.setResult(result);
                  int baseCost = hasVanillaResult ? Math.max(0, event.getView().getRepairCost()) : fallbackCost;
                  int finalCost = Math.max(1, baseCost + customCostAdded);
                  event.getView().setRepairCost(finalCost);
               }
            }
         }
      }

   }

   private boolean sameMaterialsAndEnchantments(ItemStack a, ItemStack b) {
      if (a.getType() != b.getType()) {
         return false;
      } else {
         ItemMeta ma = a.getItemMeta();
         ItemMeta mb = b.getItemMeta();
         if (ma != null && mb != null) {
            label38: {
               if (ma instanceof EnchantmentStorageMeta) {
                  EnchantmentStorageMeta ea = (EnchantmentStorageMeta)ma;
                  if (mb instanceof EnchantmentStorageMeta) {
                     EnchantmentStorageMeta eb = (EnchantmentStorageMeta)mb;
                     if (!ea.getStoredEnchants().equals(eb.getStoredEnchants())) {
                        return false;
                     }
                     break label38;
                  }
               }

               if (!ma.getEnchants().equals(mb.getEnchants())) {
                  return false;
               }
            }

            for(CustomEnchant ce : FUCKenchantsFOKEND.CustomEnchant.values()) {
               if (ce.getLevel(a) != ce.getLevel(b)) {
                  return false;
               }
            }

            return true;
         } else {
            return ma == mb;
         }
      }
   }

   private boolean sameDisplayName(ItemStack a, ItemStack b) {
      ItemMeta ma = a.getItemMeta();
      ItemMeta mb = b.getItemMeta();
      if (ma != null && mb != null) {
         Component da = ma.hasDisplayName() ? ma.displayName() : null;
         Component db = mb.hasDisplayName() ? mb.displayName() : null;
         return Objects.equals(da, db);
      } else {
         return ma == mb;
      }
   }

   private boolean isDamagedRepair(ItemStack first, ItemStack second, ItemStack result) {
      if (first.getType() != second.getType()) {
         return false;
      } else {
         ItemMeta var6 = first.getItemMeta();
         if (var6 instanceof Damageable) {
            Damageable d1 = (Damageable)var6;
            var6 = result.getItemMeta();
            if (var6 instanceof Damageable) {
               Damageable dr = (Damageable)var6;
               return dr.getDamage() < d1.getDamage();
            }
         }

         return false;
      }
   }

   private boolean hasAnyLegacyCustomEnchant(ItemStack item) {
      if (item != null && !item.getType().isAir() && item.hasItemMeta()) {
         ItemMeta meta = item.getItemMeta();
         if (meta == null) {
            return false;
         } else {
            PersistentDataContainer pdc = meta.getPersistentDataContainer();

            for(CustomEnchant ce : FUCKenchantsFOKEND.CustomEnchant.values()) {
               if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
                  return true;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH
   )
   public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
      GrindstoneInventory inv = event.getInventory();
      ItemStack result = event.getResult();
      if (result != null && !result.getType().isAir()) {
         if (!this.hasAnyLegacyCustomEnchant(inv.getUpperItem()) && !this.hasAnyLegacyCustomEnchant(inv.getLowerItem())) {
            return;
         }

         result = result.clone();
      } else {
         ItemStack top = inv.getUpperItem();
         ItemStack bottom = inv.getLowerItem();
         ItemStack single = top == null || top.getType().isAir() || bottom != null && !bottom.getType().isAir() ? (bottom != null && !bottom.getType().isAir() && (top == null || top.getType().isAir()) ? bottom : null) : top;
         if (single == null || !this.hasAnyLegacyCustomEnchant(single)) {
            return;
         }

         result = single.clone();
      }

      ItemMeta meta = result.getItemMeta();
      if (meta != null) {
         boolean changed = false;

         for(CustomEnchant enchant : FUCKenchantsFOKEND.CustomEnchant.values()) {
            if (enchant.remove(meta)) {
               changed = true;
            }
         }

         if (changed) {
            if (meta instanceof Repairable) {
               Repairable repairable = (Repairable)meta;
               repairable.setRepairCost(0);
            }

            boolean var10000;
            label71: {
               label70: {
                  if (meta.getEnchants().isEmpty()) {
                     if (!(meta instanceof EnchantmentStorageMeta)) {
                        break label70;
                     }

                     EnchantmentStorageMeta esm = (EnchantmentStorageMeta)meta;
                     if (esm.getStoredEnchants().isEmpty()) {
                        break label70;
                     }
                  }

                  var10000 = true;
                  break label71;
               }

               var10000 = false;
            }

            if (!var10000) {
               meta.setEnchantmentGlintOverride((Boolean)null);
            }

            result.setItemMeta(meta);
            if (result.getType() == Material.ENCHANTED_BOOK && !var10000) {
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

   }

   private static boolean isDrillApplicable(Material m) {
      String name = m.name();
      return name.endsWith("_PICKAXE") || name.endsWith("_SHOVEL");
   }

   private static boolean isPullApplicable(Material m) {
      if (m.name().equals("MACE")) {
         return false;
      } else {
         String name = m.name();
         return name.endsWith("_SWORD") || name.endsWith("_AXE") || m == Material.TRIDENT;
      }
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

   private static boolean isHeadhunterApplicable(Material m) {
      return m == Material.BOW || m.name().endsWith("_BOW");
   }

   private static boolean isDuelistApplicable(Material m) {
      return m.name().endsWith("_SWORD");
   }

   private static boolean isBracingApplicable(Material m) {
      return m.name().endsWith("_LEGGINGS");
   }

   private static boolean isGravityLeapApplicable(Material m) {
      return m.name().endsWith("_BOOTS");
   }

   private static boolean isEffectScannerApplicable(Material m) {
      return m.name().endsWith("_HELMET");
   }

   private boolean isEnchantApplicable(CustomEnchant enchant, Material m) {
      boolean var10000;
      switch (enchant.ordinal()) {
         case 0:
            var10000 = isDrillApplicable(m);
            break;
         case 1:
            var10000 = isPullApplicable(m);
            break;
         case 2:
            var10000 = isJackalApplicable(m);
            break;
         case 3:
         case 6:
         case 7:
            var10000 = isAshApplicable(m);
            break;
         case 4:
            var10000 = isGravediggerApplicable(m);
            break;
         case 5:
            var10000 = isShadowDealApplicable(m);
            break;
         case 8:
            var10000 = isHeadhunterApplicable(m);
            break;
         case 9:
            var10000 = isDuelistApplicable(m);
            break;
         case 10:
            var10000 = isBracingApplicable(m);
            break;
         case 11:
            var10000 = isGravityLeapApplicable(m);
            break;
         case 12:
            var10000 = isEffectScannerApplicable(m);
            break;
         default:
            throw new MatchException((String)null, (Throwable)null);
      }

      return var10000;
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravityLeapJump(PlayerJumpEvent event) {
      Player player = event.getPlayer();
      ItemStack boots = player.getInventory().getBoots();
      int lvl = FUCKenchantsFOKEND.CustomEnchant.GRAVITY_LEAP.getLevel(boots);
      if (lvl > 0) {
         this.tryGravityLeap(player);
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onGravityLeapSneak(PlayerToggleSneakEvent event) {
      if (!event.isSneaking()) return;
      Player player = event.getPlayer();
      if (player.isOnGround()) return;
      ItemStack boots = player.getInventory().getBoots();
      int lvl = FUCKenchantsFOKEND.CustomEnchant.GRAVITY_LEAP.getLevel(boots);
      if (lvl > 0) {
         this.tryGravityLeap(player);
      }
   }

   private void tryGravityLeap(Player player) {
      long now = System.currentTimeMillis();
      Long last = (Long)this.gravityLeapCooldowns.get(player.getUniqueId());
      if (last != null && now - last < 10000L) {
         long remainingSec = (10000L - (now - last) + 999L) / 1000L;
         player.sendActionBar(Component.text("Гравитационный прыжок на кулдауне: " + remainingSec + " сек.", NamedTextColor.RED));
         return;
      }

      this.gravityLeapCooldowns.put(player.getUniqueId(), now);
      this.gravityLeapFallImmunity.put(player.getUniqueId(), now + 5000L);

      Bukkit.getScheduler().runTask(this, () -> {
         if (!player.isOnline()) return;
         Vector dir = player.getLocation().getDirection().setY(0.0D);
         if (dir.lengthSquared() < 1.0E-4D) {
            dir = new Vector(0, 0, 1);
         } else {
            dir.normalize();
         }

         Vector leap = dir.multiply(1.4D).setY(0.72D);
         player.setVelocity(leap);
         player.setFallDistance(0.0F);

         Location loc = player.getLocation();
         loc.getWorld().playSound(loc, Sound.ENTITY_BREEZE_WIND_BURST, 1.0F, 1.2F);
         loc.getWorld().playSound(loc, Sound.ENTITY_FIREWORK_ROCKET_LAUNCH, 0.7F, 1.0F);
         loc.getWorld().spawnParticle(Particle.CLOUD, loc.clone().add(0.0D, 0.1D, 0.0D), 12, 0.25D, 0.1D, 0.25D, 0.05D);
         loc.getWorld().spawnParticle(Particle.GUST, loc.clone().add(0.0D, 0.2D, 0.0D), 4, 0.1D, 0.1D, 0.1D, 0.02D);
         player.sendActionBar(Component.text("Гравитационный прыжок активирован! [Перезарядка 10 сек]", NamedTextColor.AQUA));
      });
   }

   @EventHandler(
      priority = EventPriority.HIGHEST,
      ignoreCancelled = true
   )
   public void onGravityLeapFallDamage(EntityDamageEvent event) {
      if (event.getCause() == DamageCause.FALL && event.getEntity() instanceof Player player) {
         Long imm = (Long)this.gravityLeapFallImmunity.get(player.getUniqueId());
         if (imm != null && System.currentTimeMillis() < imm) {
            event.setCancelled(true);
         }
      }
   }

   @EventHandler(
      priority = EventPriority.HIGH,
      ignoreCancelled = true
   )
   public void onBracingKnockback(EntityKnockbackEvent event) {
      if (event.getEntity() instanceof Player player) {
         ItemStack leggings = player.getInventory().getLeggings();
         int bracingLvl = FUCKenchantsFOKEND.CustomEnchant.BRACING.getLevel(leggings);
         if (bracingLvl > 0) {
            if (bracingLvl >= 2 || player.isSneaking()) {
               event.setCancelled(true);
            } else {
               event.getKnockback().multiply(0.5D);
            }
            player.playSound(player.getLocation(), Sound.BLOCK_CHAIN_HIT, 0.6F, 1.1F);
            player.getWorld().spawnParticle(Particle.DUST_PLUME, player.getLocation().add(0.0D, 0.2D, 0.0D), 3, 0.15D, 0.1D, 0.15D, 0.02D);
         }
      }
   }

   private void onCustomEnchantsTick() {
      long now = System.currentTimeMillis();
      if (++this.customTickCounter % 600 == 0) {
         this.gravityLeapCooldowns.values().removeIf((last) -> now - last >= 10000L);
         this.gravityLeapFallImmunity.values().removeIf((until) -> now >= until);
         this.duelistCombatUntil.values().removeIf((until) -> now >= until);
      }

      for(Player player : Bukkit.getOnlinePlayers()) {
         if (player.isValid() && !player.isDead() && !this.isAshActive(player)) {
            ItemStack leggings = player.getInventory().getLeggings();
            int bracingLvl = FUCKenchantsFOKEND.CustomEnchant.BRACING.getLevel(leggings);
            if (bracingLvl > 0) {
               this.applyBracingModifiers(player, bracingLvl);
               if (player.isSneaking()) {
                  if (player.getTicksLived() % 10 == 0) {
                     player.getWorld().spawnParticle(Particle.DUST_PLUME, player.getLocation().add(0.0D, 0.1D, 0.0D), 2, 0.15D, 0.05D, 0.15D, 0.01D);
                  }
               }
            } else {
               this.removeBracingModifiers(player);
            }

            ItemStack mainHand = player.getInventory().getItemInMainHand();
            int duelistLvl = FUCKenchantsFOKEND.CustomEnchant.DUELIST.getLevel(mainHand);
            if (duelistLvl > 0) {
               boolean inDuel = this.isPlayerInDuelArea(player);
               Long combatUntil = (Long)this.duelistCombatUntil.get(player.getUniqueId());
               boolean recentCombat = combatUntil != null && now < combatUntil;
               if (!inDuel && !recentCombat) {
                  this.removeDuelistSpeedModifier(player);
               } else {
                  this.applyDuelistSpeedModifier(player, duelistLvl);
               }
            } else {
               this.removeDuelistSpeedModifier(player);
            }

            ItemStack helmet = player.getInventory().getHelmet();
            int scannerLvl = FUCKenchantsFOKEND.CustomEnchant.EFFECT_SCANNER.getLevel(helmet);
            if (scannerLvl > 0) {
               this.tickEffectScanner(player);
            } else {
               this.clearScannerDisplaysForPlayer(player.getUniqueId());
            }
         } else {
            this.clearPlayerTemporaryBuffs(player);
         }
      }

   }

   private boolean isPlayerInDuelArea(Player player) {
      Location loc = player.getLocation();
      int count = 0;

      for(Entity e : loc.getWorld().getNearbyEntities(loc, (double)10.0F, (double)10.0F, (double)10.0F)) {
         if (!e.equals(player) && !e.isDead() && e.isValid() && !(e.getLocation().distanceSquared(loc) > (double)100.0F) && (e instanceof Player || e instanceof Mob)) {
            ++count;
            if (count > 1) {
               return false;
            }
         }
      }

      return count == 1;
   }

   private boolean isDuelCondition(Player attacker, Entity victim) {
      Location loc = attacker.getLocation();

      for(Entity e : loc.getWorld().getNearbyEntities(loc, (double)10.0F, (double)10.0F, (double)10.0F)) {
         if (!e.equals(attacker) && !e.equals(victim) && !e.isDead() && e.isValid() && !(e.getLocation().distanceSquared(loc) > (double)100.0F) && (e instanceof Player || e instanceof Mob)) {
            return false;
         }
      }

      return true;
   }

   private void applyDuelistSpeedModifier(Player player, int lvl) {
      AttributeInstance attr = player.getAttribute(Attribute.ATTACK_SPEED);
      if (attr != null) {
         double bonus = lvl == 1 ? 0.05 : 0.1;
         AttributeModifier existing = attr.getModifier(this.duelistSpeedKey);
         if (existing == null || Math.abs(existing.getAmount() - bonus) > 0.001) {
            if (existing != null) {
               attr.removeModifier(this.duelistSpeedKey);
            }

            attr.addModifier(new AttributeModifier(this.duelistSpeedKey, bonus, Operation.ADD_SCALAR, EquipmentSlotGroup.MAINHAND));
         }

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
      if (kbAttr != null) {
         double targetKb = lvl == 1 ? 0.5D : 1.0D;
         AttributeModifier existingKb = kbAttr.getModifier(this.bracingKbKey);
         if (existingKb == null || Math.abs(existingKb.getAmount() - targetKb) > 0.001D) {
            if (existingKb != null) {
               kbAttr.removeModifier(this.bracingKbKey);
            }
            kbAttr.addModifier(new AttributeModifier(this.bracingKbKey, targetKb, Operation.ADD_NUMBER, EquipmentSlotGroup.ANY));
         }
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

   private void clearPlayerTemporaryBuffs(Player player) {
      this.removeDuelistSpeedModifier(player);
      this.removeBracingModifiers(player);
   }

   private void tickEffectScanner(Player scanner) {
      UUID scannerId = scanner.getUniqueId();
      Map<UUID, TextDisplay> currentDisplays = (Map)this.scannerDisplays.computeIfAbsent(scannerId, (k) -> new HashMap());
      Set<UUID> seenTargets = new HashSet();
      Location loc = scanner.getLocation();

      for(Entity e : scanner.getWorld().getNearbyEntities(loc, (double)10.0F, (double)10.0F, (double)10.0F)) {
         if (e instanceof LivingEntity target) {
            if (!e.equals(scanner) && !e.isDead() && e.isValid() && !(e.getLocation().distanceSquared(loc) > (double)100.0F)) {
               Collection<PotionEffect> effects = target.getActivePotionEffects();
               if (!effects.isEmpty()) {
                  seenTargets.add(target.getUniqueId());
                  Component text = formatPotionEffects(effects);
                  Location displayLoc = target.getLocation().add((double)0.0F, target.getHeight() + 0.35, (double)0.0F);
                  TextDisplay display = (TextDisplay)currentDisplays.get(target.getUniqueId());
                  if (display != null && display.isValid() && !display.isDead()) {
                     display.teleport(displayLoc);
                     display.text(text);
                  } else {
                     if (display != null) {
                        display.remove();
                     }

                     TextDisplay spawned = (TextDisplay)target.getWorld().spawn(displayLoc, TextDisplay.class, (dx) -> {
                        dx.setVisibleByDefault(false);
                        dx.setPersistent(false);
                        dx.setBillboard(Billboard.CENTER);
                        dx.setDefaultBackground(false);
                        dx.setBackgroundColor(Color.fromARGB(150, 20, 20, 25));
                        dx.text(text);
                     });
                     scanner.showEntity(this, spawned);
                     currentDisplays.put(target.getUniqueId(), spawned);
                  }
               }
            }
         }
      }

      Iterator<Map.Entry<UUID, TextDisplay>> it = currentDisplays.entrySet().iterator();

      while(it.hasNext()) {
         Map.Entry<UUID, TextDisplay> entry = (Map.Entry)it.next();
         if (!seenTargets.contains(entry.getKey())) {
            TextDisplay d = (TextDisplay)entry.getValue();
            if (d != null) {
               d.remove();
            }

            it.remove();
         }
      }

   }

   private void clearScannerDisplaysForPlayer(UUID playerId) {
      Map<UUID, TextDisplay> map = (Map)this.scannerDisplays.remove(playerId);
      if (map != null) {
         for(TextDisplay td : map.values()) {
            if (td != null && td.isValid()) {
               td.remove();
            }
         }

         map.clear();
      }

   }

   private static Component formatPotionEffects(Collection<PotionEffect> effects) {
      TextComponent.Builder builder = Component.text();
      boolean first = true;

      for(PotionEffect effect : effects) {
         if (!first) {
            builder.append(Component.text("  "));
         }

         first = false;
         String iconAndName = getEffectLabel(effect.getType());
         String roman = FUCKenchantsFOKEND.CustomEnchant.romanOf(effect.getAmplifier() + 1);
         NamedTextColor color = getEffectColor(effect.getType());
         builder.append(Component.text(iconAndName + " " + roman, color));
      }

      return builder.build();
   }

   private static String getEffectLabel(PotionEffectType type) {
      String var10000;
      switch (type.getKey().getKey().toLowerCase(Locale.ROOT)) {
         case "speed" -> var10000 = "⚡ Скорость";
         case "slowness" -> var10000 = "❄ Замедление";
         case "haste" -> var10000 = "⛏ Спешка";
         case "mining_fatigue" -> var10000 = "⛓ Усталость";
         case "strength" -> var10000 = "\ud83d\udde1 Сила";
         case "instant_health" -> var10000 = "❤ Лечение";
         case "instant_damage" -> var10000 = "\ud83d\udc94 Урон";
         case "jump_boost" -> var10000 = "\ud83e\udd98 Прыгучесть";
         case "nausea" -> var10000 = "\ud83c\udf00 Тошнота";
         case "regeneration" -> var10000 = "\ud83d\udc96 Регенерация";
         case "resistance" -> var10000 = "\ud83d\udee1 Сопротивление";
         case "fire_resistance" -> var10000 = "\ud83d\udd25 Огнестойкость";
         case "water_breathing" -> var10000 = "\ud83e\udee7 Дыхание";
         case "invisibility" -> var10000 = "\ud83d\udc41 Невидимость";
         case "blindness" -> var10000 = "\ud83c\udf11 Слепота";
         case "night_vision" -> var10000 = "\ud83c\udf19 Ночное зрение";
         case "hunger" -> var10000 = "\ud83c\udf56 Голод";
         case "weakness" -> var10000 = "\ud83d\udc94 Слабость";
         case "poison" -> var10000 = "☣ Отравление";
         case "wither" -> var10000 = "\ud83d\udc80 Иссушение";
         case "health_boost" -> var10000 = "\ud83d\udc97 Доп. здоровье";
         case "absorption" -> var10000 = "\ud83d\udc9b Поглощение";
         case "saturation" -> var10000 = "\ud83c\udf5e Насыщение";
         case "glowing" -> var10000 = "✨ Свечение";
         case "levitation" -> var10000 = "\ud83e\udeb6 Левитация";
         case "luck" -> var10000 = "\ud83c\udf40 Удача";
         case "unluck" -> var10000 = "\ud83c\udf42 Неудача";
         case "slow_falling" -> var10000 = "\ud83e\ude82 Плавное падение";
         case "conduit_power" -> var10000 = "\ud83d\udd31 Морская сила";
         case "dolphins_grace" -> var10000 = "\ud83d\udc2c Грация дельфина";
         case "bad_omen" -> var10000 = "☠ Дурное знамение";
         case "hero_of_the_village" -> var10000 = "\ud83c\udfc6 Герой деревни";
         case "darkness" -> var10000 = "⬛ Тьма";
         case "wind_charged" -> var10000 = "\ud83d\udca8 Заряд ветра";
         case "weaving" -> var10000 = "\ud83d\udd78 Плетение";
         case "oozing" -> var10000 = "\ud83d\udfe2 Слизь";
         case "infested" -> var10000 = "\ud83d\udc1b Заражение";
         case "raid_omen" -> var10000 = "\ud83d\udea9 Рейдовое знамение";
         default -> var10000 = "✦ " + formatDefaultEffectName(type.getKey().getKey());
      }

      return var10000;
   }

   private static String formatDefaultEffectName(String key) {
      String[] parts = key.split("_");
      StringBuilder sb = new StringBuilder();

      for(String p : parts) {
         if (!p.isEmpty()) {
            if (sb.length() > 0) {
               sb.append(" ");
            }

            sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
         }
      }

      return sb.toString();
   }

   private static NamedTextColor getEffectColor(PotionEffectType type) {
      NamedTextColor var10000;
      switch (type.getKey().getKey().toLowerCase(Locale.ROOT)) {
         case "speed":
            var10000 = NamedTextColor.AQUA;
            break;
         case "slowness":
         case "weakness":
            var10000 = NamedTextColor.GRAY;
            break;
         case "haste":
            var10000 = NamedTextColor.YELLOW;
            break;
         case "mining_fatigue":
         case "darkness":
         case "blindness":
            var10000 = NamedTextColor.DARK_GRAY;
            break;
         case "strength":
         case "instant_health":
            var10000 = NamedTextColor.RED;
            break;
         case "instant_damage":
         case "wither":
         case "bad_omen":
         case "raid_omen":
            var10000 = NamedTextColor.DARK_RED;
            break;
         case "jump_boost":
         case "hero_of_the_village":
         case "oozing":
            var10000 = NamedTextColor.GREEN;
            break;
         case "nausea":
         case "poison":
         case "infested":
            var10000 = NamedTextColor.DARK_GREEN;
            break;
         case "regeneration":
            var10000 = NamedTextColor.LIGHT_PURPLE;
            break;
         case "resistance":
            var10000 = NamedTextColor.GRAY;
            break;
         case "fire_resistance":
         case "health_boost":
         case "absorption":
         case "saturation":
            var10000 = NamedTextColor.GOLD;
            break;
         case "water_breathing":
         case "night_vision":
            var10000 = NamedTextColor.BLUE;
            break;
         case "invisibility":
         case "glowing":
         case "levitation":
         case "slow_falling":
         case "wind_charged":
            var10000 = NamedTextColor.WHITE;
            break;
         case "conduit_power":
         case "dolphins_grace":
            var10000 = NamedTextColor.AQUA;
            break;
         default:
            var10000 = NamedTextColor.WHITE;
      }

      return var10000;
   }

   static {
      UNBREAKABLE = Set.of(Material.BEDROCK, Material.BARRIER, Material.REINFORCED_DEEPSLATE, Material.COMMAND_BLOCK, Material.CHAIN_COMMAND_BLOCK, Material.REPEATING_COMMAND_BLOCK, Material.END_PORTAL_FRAME, Material.END_PORTAL, Material.NETHER_PORTAL, Material.END_GATEWAY, Material.STRUCTURE_BLOCK, Material.JIGSAW, Material.LIGHT);
   }

   private static final class AdaptationCauseTracker {
      int hits;
      long lastHitMillis;
   }

   public static enum CustomEnchant {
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

      private CustomEnchant(String displayName, int maxLevel) {
         this.displayName = displayName;
         this.maxLevel = maxLevel;
      }

      public NamespacedKey key() {
         return new NamespacedKey("fuckenchantsfokend", this.name().toLowerCase(Locale.ROOT));
      }

      public Enchantment getEnchantment() {
         return (Enchantment)RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(this.key());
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
         } else {
            return this == other ? true : this == DRILL && other == GRAVEDIGGER || this == GRAVEDIGGER && other == DRILL;
         }
      }

      public int getLevel(ItemStack item) {
         if (item != null && !item.getType().isAir()) {
            Enchantment ench = this.getEnchantment();
            if (ench != null) {
               int direct = item.getEnchantmentLevel(ench);
               if (direct > 0) {
                  return Math.min(this.maxLevel, direct);
               }

               if (item.getType() == Material.ENCHANTED_BOOK && item.hasItemMeta()) {
                  ItemMeta var5 = item.getItemMeta();
                  if (var5 instanceof EnchantmentStorageMeta) {
                     EnchantmentStorageMeta esm = (EnchantmentStorageMeta)var5;
                     int stored = esm.getStoredEnchantLevel(ench);
                     if (stored > 0) {
                        return Math.min(this.maxLevel, stored);
                     }
                  }
               }
            }

            if (!item.hasItemMeta()) {
               return 0;
            } else {
               ItemMeta meta = item.getItemMeta();
               if (meta == null) {
                  return 0;
               } else {
                  Integer lvl = (Integer)meta.getPersistentDataContainer().get(this.key(), PersistentDataType.INTEGER);
                  return lvl != null && lvl > 0 ? Math.min(this.maxLevel, lvl) : 0;
               }
            }
         } else {
            return 0;
         }
      }

      public void apply(ItemStack item, int level) {
         if (item != null && !item.getType().isAir() && level > 0) {
            ItemMeta meta = item.getItemMeta();
            if (meta != null) {
               level = Math.min(level, this.maxLevel);
               Enchantment ench = this.getEnchantment();
               meta.getPersistentDataContainer().remove(this.key());
               this.removeLegacyLore(meta);
               if (ench != null) {
                  if (meta instanceof EnchantmentStorageMeta) {
                     EnchantmentStorageMeta esm = (EnchantmentStorageMeta)meta;
                     esm.addStoredEnchant(ench, level, true);
                  } else {
                     meta.addEnchant(ench, level, true);
                  }

                  if (meta.hasEnchantmentGlintOverride() && !hasAnyLegacyPdc(meta)) {
                     meta.setEnchantmentGlintOverride((Boolean)null);
                  }
               } else {
                  meta.getPersistentDataContainer().set(this.key(), PersistentDataType.INTEGER, level);
                  meta.setEnchantmentGlintOverride(true);
                  List<Component> lore = meta.hasLore() && meta.lore() != null ? new ArrayList(meta.lore()) : new ArrayList();
                  String label = this.maxLevel == 1 ? this.displayName : this.displayName + " " + romanOf(level);
                  Component enchantLine = ((TextComponent)Component.text(label).color(NamedTextColor.GRAY)).decoration(TextDecoration.ITALIC, false);
                  lore.add(0, enchantLine);
                  meta.lore(lore);
               }

               item.setItemMeta(meta);
            }
         }

      }

      public boolean remove(ItemMeta meta) {
         if (meta == null) {
            return false;
         } else {
            boolean changed = false;
            Enchantment ench = this.getEnchantment();
            if (ench != null) {
               if (meta instanceof EnchantmentStorageMeta) {
                  EnchantmentStorageMeta esm = (EnchantmentStorageMeta)meta;
                  if (esm.hasStoredEnchant(ench) && esm.removeStoredEnchant(ench)) {
                     changed = true;
                  }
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
      }

      private boolean removeLegacyLore(ItemMeta meta) {
         if (meta.hasLore() && meta.lore() != null) {
            List<Component> lore = new ArrayList(meta.lore());
            Pattern pattern = Pattern.compile("^" + Pattern.quote(this.displayName) + "(?:\\s+[IVX]+)?$");
            boolean removed = lore.removeIf((line) -> pattern.matcher(PlainTextComponentSerializer.plainText().serialize(line).trim()).matches());
            if (removed) {
               meta.lore(lore.isEmpty() ? null : lore);
            }

            return removed;
         } else {
            return false;
         }
      }

      private static boolean hasAnyLegacyPdc(ItemMeta meta) {
         PersistentDataContainer pdc = meta.getPersistentDataContainer();

         for(CustomEnchant ce : values()) {
            if (pdc.has(ce.key(), PersistentDataType.INTEGER)) {
               return true;
            }
         }

         return false;
      }

      static String romanOf(int level) {
         String var10000;
         switch (level) {
            case 1 -> var10000 = "I";
            case 2 -> var10000 = "II";
            case 3 -> var10000 = "III";
            case 4 -> var10000 = "IV";
            case 5 -> var10000 = "V";
            default -> var10000 = String.valueOf(level);
         }

         return var10000;
      }

      // $FF: synthetic method
      private static CustomEnchant[] $values() {
         return new CustomEnchant[]{DRILL, PULL, JACKAL, ASH, GRAVEDIGGER, SHADOW_DEAL, ADAPTATION, RESILIENCE, HEADHUNTER, DUELIST, BRACING, GRAVITY_LEAP, EFFECT_SCANNER};
      }
   }

   private static final class DelayedDamageInstance {
      final double totalAmount;
      final double damagePerInterval;
      int intervalsLeft;

      DelayedDamageInstance(double totalAmount, int intervals) {
         this.totalAmount = totalAmount;
         this.intervalsLeft = intervals;
         this.damagePerInterval = totalAmount / (double)intervals;
      }
   }
}

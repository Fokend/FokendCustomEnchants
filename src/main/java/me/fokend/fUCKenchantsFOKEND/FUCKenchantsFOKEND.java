package me.fokend.fUCKenchantsFOKEND;

import java.util.ArrayList;
import java.util.Arrays;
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
import org.bukkit.Sound;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.Chest;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Enemy;
import org.bukkit.entity.Player;
import org.bukkit.entity.Trident;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.enchantment.EnchantItemEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.entity.ProjectileLaunchEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.loot.LootContext;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.LootTables;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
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
    private final Map<UUID, BlockFace> lastHitFace = new HashMap<>();
    private final Map<UUID, BukkitTask> ashTasks = new HashMap<>();
    private final Set<Block> breakingSet = new HashSet<>();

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

        getServer().getPluginManager().registerEvents(this, this);

        PluginCommand cmd = getCommand("ce");
        if (cmd != null) {
            cmd.setExecutor(this);
            cmd.setTabCompleter(this);
        }

        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!isAshActive(player)) continue;
            long expires = player.getPersistentDataContainer()
                    .getOrDefault(ashExpiresKey, PersistentDataType.LONG, 0L);
            if (expires <= System.currentTimeMillis()) endAshByDeath(player);
            else scheduleAshTask(player);
        }

        getLogger().info("fUCKenchantsFOKEND успешно запущен!");
    }

    public static FUCKenchantsFOKEND getInstance() {
        return instance;
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        lastHitFace.remove(event.getPlayer().getUniqueId());
        cancelAshTask(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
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

    private boolean isAshActive(Player player) {
        return player.getPersistentDataContainer().has(ashActiveKey, PersistentDataType.BYTE);
    }

    private void beginAsh(Player player, long expiresAt) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(ashActiveKey, PersistentDataType.BYTE, (byte) 1);
        data.set(ashExpiresKey, PersistentDataType.LONG, expiresAt);
        if (player.getHealth() > 1.0D) player.setHealth(1.0D);
        player.setVelocity(new Vector());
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
            if (!isAshActive(player)) {
                cancelAshTask(id);
                return;
            }
            long expiresAt = player.getPersistentDataContainer()
                    .getOrDefault(ashExpiresKey, PersistentDataType.LONG, 0L);
            if (System.currentTimeMillis() >= expiresAt) {
                endAshByDeath(player);
                return;
            }
            player.setVelocity(new Vector());
            player.getWorld().spawnParticle(org.bukkit.Particle.ASH,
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
        clearAsh(player);
        player.setHealth(0.0D);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshLethalDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player) || isAshActive(player)) return;
        ItemStack chestplate = player.getInventory().getChestplate();
        if (CustomEnchant.ASH.getLevel(chestplate) <= 0) return;
        long cooldownUntil = player.getPersistentDataContainer()
                .getOrDefault(ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil > System.currentTimeMillis()) return;
        if (event.getFinalDamage() < player.getHealth()) return;

        event.setCancelled(true);
        player.getPersistentDataContainer().set(ashCooldownKey, PersistentDataType.LONG,
                System.currentTimeMillis() + ASH_COOLDOWN_MILLIS);
        beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS);
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onAshDeathFallback(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (isAshActive(player) || CustomEnchant.ASH.getLevel(player.getInventory().getChestplate()) <= 0) return;
        long now = System.currentTimeMillis();
        long cooldownUntil = player.getPersistentDataContainer()
                .getOrDefault(ashCooldownKey, PersistentDataType.LONG, 0L);
        if (cooldownUntil > now) return;

        player.getPersistentDataContainer().set(ashCooldownKey, PersistentDataType.LONG, now + ASH_COOLDOWN_MILLIS);
        player.getPersistentDataContainer().set(ashPendingKey, PersistentDataType.BYTE, (byte) 1);
        event.setKeepInventory(true);
        event.setKeepLevel(true);
        event.getDrops().clear();
    }

    @EventHandler
    public void onAshRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!player.getPersistentDataContainer().has(ashPendingKey, PersistentDataType.BYTE)) return;
        player.getPersistentDataContainer().remove(ashPendingKey);
        Bukkit.getScheduler().runTask(this, () -> beginAsh(player, System.currentTimeMillis() + ASH_DURATION_MILLIS));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onAshDamageWhileFrozen(EntityDamageEvent event) {
        if (event.getEntity() instanceof Player player && isAshActive(player)) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onAshMove(PlayerMoveEvent event) {
        if (isAshActive(event.getPlayer()) && event.getTo() != null
                && (!event.getFrom().getWorld().equals(event.getTo().getWorld())
                || event.getFrom().distanceSquared(event.getTo()) > 0.0001D)) {
            event.setCancelled(true);
            event.getPlayer().setVelocity(new Vector());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onAshRevive(PlayerInteractEntityEvent event) {
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }
        if (!(event.getRightClicked() instanceof Player target) || !isAshActive(target)) return;
        ItemStack held = event.getHand() == org.bukkit.inventory.EquipmentSlot.HAND
                ? event.getPlayer().getInventory().getItemInMainHand()
                : event.getPlayer().getInventory().getItemInOffHand();
        if (held.getType() != Material.GOLDEN_APPLE && held.getType() != Material.ENCHANTED_GOLDEN_APPLE) return;

        event.setCancelled(true);
        if (event.getPlayer().getGameMode() != GameMode.CREATIVE) {
            if (held.getAmount() <= 1) {
                if (event.getHand() == org.bukkit.inventory.EquipmentSlot.HAND) {
                    event.getPlayer().getInventory().setItemInMainHand(null);
                } else {
                    event.getPlayer().getInventory().setItemInOffHand(null);
                }
            } else {
                held.setAmount(held.getAmount() - 1);
            }
        }
        clearAsh(target);
        AttributeInstance maxHealth = target.getAttribute(Attribute.MAX_HEALTH);
        double health = maxHealth == null ? 10.0D : Math.max(1.0D, maxHealth.getValue() / 2.0D);
        target.setHealth(Math.min(health, maxHealth == null ? 20.0D : maxHealth.getValue()));
        target.getWorld().spawnParticle(org.bukkit.Particle.TOTEM_OF_UNDYING, target.getLocation().add(0, 1, 0), 30, .4, .6, .4);
        target.playSound(target.getLocation(), Sound.ITEM_TOTEM_USE, 1.0F, 1.0F);
        target.sendMessage(Component.text("Вас возродили золотым яблоком!", NamedTextColor.GOLD));
        event.getPlayer().sendMessage(Component.text("Вы вернули игрока к жизни.", NamedTextColor.GREEN));
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(Component.text("--- Кастомные зачарования /ce ---", NamedTextColor.GOLD));
            sender.sendMessage(Component.text("/ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal> [уровень] - зачаровать в руке", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("/ce book <drill|pull|jackal|ash|gravedigger|shadow_deal> [уровень] - выдать книгу", NamedTextColor.YELLOW));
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
                player.sendMessage(Component.text("Использование: /ce enchant <drill|pull|jackal|ash|gravedigger|shadow_deal> [уровень]", NamedTextColor.RED));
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
            if (!isEnchantApplicable(enchant, hand.getType())) {
                player.sendMessage(Component.text("Этот чар нельзя применить на данный предмет!", NamedTextColor.RED));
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
            player.sendMessage(Component.text("Предмет зачарован: " + enchant.getDisplayName() + " " + level, NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("book")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(Component.text("Использование: /ce book <drill|pull|jackal|ash|gravedigger|shadow_deal> [уровень]", NamedTextColor.RED));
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
            player.sendMessage(Component.text("Выдана книга: " + enchant.getDisplayName() + " " + level, NamedTextColor.GREEN));
            return true;
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            if (!sender.hasPermission("customenchants.admin") && !sender.isOp()) {
                return filter(List.of("list", "help"), args[0]);
            }
            return filter(List.of("enchant", "book", "list"), args[0]);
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

    public enum CustomEnchant {
        DRILL("Бур", 1),
        PULL("Притяжение", 2),
        JACKAL("Шакал", 5),
        ASH("Пепел", 1),
        GRAVEDIGGER("Могильщик", 2),
        SHADOW_DEAL("Теневая Сделка", 1);

        private final String displayName;
        private final int maxLevel;

        CustomEnchant(String displayName, int maxLevel) {
            this.displayName = displayName;
            this.maxLevel = maxLevel;
        }

        public NamespacedKey key() {
            FUCKenchantsFOKEND plugin = FUCKenchantsFOKEND.getInstance();
            if (plugin == null) {
                throw new IllegalStateException("Плагин не инициализирован");
            }
            return new NamespacedKey(plugin, name().toLowerCase(Locale.ROOT));
        }

        public String getDisplayName() {
            return displayName;
        }

        public int getMaxLevel() {
            return maxLevel;
        }

        public int getLevel(ItemStack item) {
            if (item == null || !item.hasItemMeta()) return 0;
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return 0;
            Integer lvl = meta.getPersistentDataContainer().get(key(), PersistentDataType.INTEGER);
            return lvl != null ? lvl : 0;
        }

        public void apply(ItemStack item, int level) {
            if (item == null || item.getType().isAir() || level <= 0) return;
            ItemMeta meta = item.getItemMeta();
            if (meta == null) return;

            level = Math.min(level, maxLevel);
            meta.getPersistentDataContainer().set(key(), PersistentDataType.INTEGER, level);
            meta.setEnchantmentGlintOverride(true);

            List<Component> lore = (meta.hasLore() && meta.lore() != null)
                    ? new ArrayList<>(meta.lore())
                    : new ArrayList<>();

            Pattern pattern = Pattern.compile("^" + Pattern.quote(displayName) + "(?:\\s+[IVX]+)?$");
            lore.removeIf(line -> pattern.matcher(PlainTextComponentSerializer.plainText().serialize(line).trim()).matches());

            String roman = romanOf(level);
            Component enchantLine = Component.text(displayName + " " + roman)
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, false);
            lore.add(0, enchantLine);

            meta.lore(lore);
            item.setItemMeta(meta);
        }

        public boolean remove(ItemMeta meta) {
            if (meta == null) return false;
            boolean changed = false;

            PersistentDataContainer pdc = meta.getPersistentDataContainer();
            if (pdc.has(key(), PersistentDataType.INTEGER)) {
                pdc.remove(key());
                changed = true;
            }

            if (meta.hasLore() && meta.lore() != null) {
                List<Component> lore = new ArrayList<>(meta.lore());
                Pattern pattern = Pattern.compile("^" + Pattern.quote(displayName) + "(?:\\s+[IVX]+)?$");
                boolean removed = lore.removeIf(line -> pattern.matcher(PlainTextComponentSerializer.plainText().serialize(line).trim()).matches());
                if (removed) {
                    meta.lore(lore.isEmpty() ? null : lore);
                    changed = true;
                }
            }

            return changed;
        }

        private static String romanOf(int level) {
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
        if (isAshActive(event.getPlayer())) {
            event.setCancelled(true);
            return;
        }
        if (event.getAction() == Action.LEFT_CLICK_BLOCK && event.getBlockFace() != null) {
            lastHitFace.put(event.getPlayer().getUniqueId(), event.getBlockFace());
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onGravedigger(BlockBreakEvent event) {
        Player player = event.getPlayer();
        if (player.getGameMode() == GameMode.CREATIVE || isAshActive(player)) return;
        ItemStack tool = player.getInventory().getItemInMainHand();
        int level = CustomEnchant.GRAVEDIGGER.getLevel(tool);
        Block block = event.getBlock();
        if (level <= 0 || block.getY() >= 40 || !tool.getType().name().endsWith("_SHOVEL")) return;
        Material type = block.getType();
        if (!isGravediggerBlock(type)) return;

        double chance = level >= 2 ? 0.20D : 0.10D;
        if (ThreadLocalRandom.current().nextDouble() >= chance) return;
        Location location = block.getLocation();
        Bukkit.getScheduler().runTaskLater(this, () -> createGravediggerChest(location, level, player), 1L);
    }

    private boolean isGravediggerBlock(Material material) {
        return switch (material) {
            case DIRT, GRASS_BLOCK, COARSE_DIRT, ROOTED_DIRT, PODZOL, MYCELIUM, MUD,
                    SAND, RED_SAND, GRAVEL -> true;
            default -> false;
        };
    }

    private void createGravediggerChest(Location location, int level, Player player) {
        if (!location.getWorld().isChunkLoaded(location.getBlockX() >> 4, location.getBlockZ() >> 4)
                || !location.getBlock().getType().isAir()) return;
        Block block = location.getBlock();
        block.setType(Material.CHEST, false);
        if (!(block.getState() instanceof Chest chest)) return;

        LootTable table = LootTables.DESERT_PYRAMID.getLootTable();
        var loot = table.populateLoot(ThreadLocalRandom.current(), new LootContext.Builder(location).build());
        Map<Integer, ItemStack> leftover = chest.getBlockInventory().addItem(loot.toArray(ItemStack[]::new));
        for (ItemStack item : leftover.values()) {
            location.getWorld().dropItemNaturally(location, item);
        }
        if (level >= 2) {
            Material[] bonusLoot = {Material.DIAMOND, Material.EMERALD, Material.GOLDEN_APPLE,
                    Material.GOLD_INGOT, Material.IRON_INGOT, Material.ENCHANTED_BOOK};
            Material bonus = bonusLoot[ThreadLocalRandom.current().nextInt(bonusLoot.length)];
            Map<Integer, ItemStack> extra = chest.getBlockInventory().addItem(new ItemStack(bonus));
            for (ItemStack item : extra.values()) location.getWorld().dropItemNaturally(location, item);
        }
        chest.update(true, false);
        location.getWorld().spawnParticle(org.bukkit.Particle.HAPPY_VILLAGER,
                location.clone().add(.5D, .7D, .5D), 8, .25D, .2D, .25D, .01D);
        location.getWorld().playSound(location, Sound.BLOCK_CHEST_LOCKED, .8F, 1.2F);
        player.sendMessage(Component.text("Могильщик нашёл сундук с добычей!", NamedTextColor.GOLD));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onShadowDealBow(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player) || !(event.getProjectile() instanceof Arrow arrow)) return;
        if (CustomEnchant.SHADOW_DEAL.getLevel(event.getBow()) <= 0) return;
        arrow.getPersistentDataContainer().set(shadowDealArrowKey, PersistentDataType.BYTE, (byte) 1);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onShadowDealSelfDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Arrow arrow)
                || !arrow.getPersistentDataContainer().has(shadowDealArrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player shooter)
                || !event.getEntity().equals(shooter)) return;
        event.setCancelled(true);
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onShadowDealHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Arrow arrow)
                || !arrow.getPersistentDataContainer().has(shadowDealArrowKey, PersistentDataType.BYTE)
                || !(arrow.getShooter() instanceof Player shooter)
                || !shooter.equals(event.getHitEntity())) return;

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
            shooter.addPotionEffect(new PotionEffect(effect.getType(), effect.getDuration(), effect.getAmplifier(),
                    effect.isAmbient(), effect.hasParticles(), effect.hasIcon()), true);
            stolen++;
        }
        shooter.sendMessage(Component.text(stolen == 0
                ? "Теневая Сделка не нашла положительных эффектов поблизости."
                : "Теневая Сделка украла эффектов: " + stolen, NamedTextColor.DARK_PURPLE));
        arrow.remove();
    }

    private boolean isShadowDealEnemy(Player shooter, LivingEntity entity) {
        return entity instanceof Enemy || (entity instanceof Player other && !other.equals(shooter));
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

        BlockFace face = lastHitFace.getOrDefault(player.getUniqueId(), BlockFace.UP);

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
                    if (tool.getType().isAir()) return;

                    Block target = origin.getRelative(x, y, z);
                    Material targetType = target.getType();
                    if (targetType.isAir() || target.isLiquid() || UNBREAKABLE.contains(targetType)) continue;
                    if (targetType.getHardness() < 0.0F) continue;
                    if (!target.isPreferredTool(tool)) continue;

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

        ItemStack tridentItem = trident.getItemStack();
        if (tridentItem == null || tridentItem.getType() != Material.TRIDENT) return;

        int pullLvl = CustomEnchant.PULL.getLevel(tridentItem);
        if (pullLvl > 0) {
            trident.getPersistentDataContainer().set(tridentPullKey, PersistentDataType.INTEGER, pullLvl);
        }
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onTridentHit(ProjectileHitEvent event) {
        if (!(event.getEntity() instanceof Trident trident)) return;
        if (!(event.getHitEntity() instanceof LivingEntity victim)) return;

        Integer pullLvl = trident.getPersistentDataContainer().get(tridentPullKey, PersistentDataType.INTEGER);
        if (pullLvl == null || pullLvl <= 0) return;
        if (!(trident.getShooter() instanceof Player shooter)) return;
        if (victim.equals(shooter)) return;

        pullEntity(victim, shooter, pullLvl);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player attacker && isAshActive(attacker)) {
            event.setCancelled(true);
            return;
        }
        if (event.getDamager() instanceof Player attacker && event.getEntity() instanceof LivingEntity victim) {
            ItemStack weapon = attacker.getInventory().getItemInMainHand();
            int pullLvl = CustomEnchant.PULL.getLevel(weapon);
            if (pullLvl > 0 && victim.getLocation().distanceSquared(attacker.getLocation()) >= 0.64D) {
                pullEntity(victim, attacker, pullLvl);
            }
        }

        if (event.getEntity() instanceof Player defender) {
            ItemStack[] armor = defender.getInventory().getArmorContents();
            if (armor.length < 4) return;

            int minLevel = Integer.MAX_VALUE;
            for (ItemStack piece : armor) {
                if (piece == null || piece.getType().isAir()) return;
                int lvl = CustomEnchant.JACKAL.getLevel(piece);
                if (lvl <= 0) return;
                if (lvl < minLevel) {
                    minLevel = lvl;
                }
            }
            if (minLevel == Integer.MAX_VALUE) return;

            AttributeInstance maxHealthAttr = defender.getAttribute(Attribute.MAX_HEALTH);
            double maxHp = maxHealthAttr != null ? maxHealthAttr.getValue() : 20.0D;

            // Проверяем финальный урон (после щита/брони), чтобы удар в щит не сжигал 17% брони
            if (event.getFinalDamage() < maxHp * HEAVY_DAMAGE_RATIO) return;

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
            int attemptedDamage = Math.max(1, (int) Math.round(remaining * fraction));
            int lost = 0;
            for (int point = 0; point < attemptedDamage; point++) {
                if (unbreaking <= 0 || ThreadLocalRandom.current().nextInt(unbreaking + 1) == 0) {
                    lost++;
                }
            }
            if (lost <= 0) continue;

            if (lost >= remaining) {
                armor[i] = null;
                player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
            } else {
                dmg.setDamage(current + lost);
                piece.setItemMeta(meta);
                armor[i] = piece;
            }
        }
        player.getInventory().setArmorContents(armor);
        player.updateInventory();
    }

    private void pullEntity(LivingEntity victim, Player destination, int level) {
        Bukkit.getScheduler().runTaskLater(this, () -> {
            if (!victim.isValid() || victim.isDead()) return;
            if (!destination.isValid() || !destination.getWorld().equals(victim.getWorld())) return;

            Vector dir = destination.getLocation().toVector().subtract(victim.getLocation().toVector());
            if (dir.lengthSquared() < 0.25D) return;

            double mult = (level >= 2) ? 1.5D : 0.85D;
            Vector vel = dir.normalize().multiply(mult);
            vel.setY(Math.max(0.35D, Math.min(1.2D, vel.getY() + 0.25D)));
            victim.setVelocity(vel);
        }, 1L);
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEnchant(EnchantItemEvent event) {
        ItemStack item = event.getItem();
        if (item.getType().isAir()) return;

        int cost = event.getExpLevelCost();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        boolean isBook = item.getType() == Material.BOOK;

        CustomEnchant chosenEnchant = null;
        int chosenLevel = 1;

        if (isDrillApplicable(item.getType()) || isBook) {
            if (rnd.nextDouble() < (cost / 100.0D)) {
                chosenEnchant = CustomEnchant.DRILL;
                chosenLevel = 1;
            }
        }

        if (chosenEnchant == null && (isPullApplicable(item.getType()) || isBook)) {
            if (rnd.nextDouble() < (cost / 90.0D)) {
                chosenEnchant = CustomEnchant.PULL;
                chosenLevel = (cost >= 25 && rnd.nextDouble() < 0.35D) ? 2 : 1;
            }
        }

        if (chosenEnchant == null && (isJackalApplicable(item.getType()) || isBook)) {
            if (rnd.nextDouble() < (cost / 80.0D)) {
                chosenEnchant = CustomEnchant.JACKAL;
                if (cost >= 30 && rnd.nextDouble() < 0.25D) {
                    chosenLevel = 3;
                } else if (cost >= 20 && rnd.nextDouble() < 0.45D) {
                    chosenLevel = 2;
                } else {
                    chosenLevel = 1;
                }
            }
        }

        if (chosenEnchant == null && (isAshApplicable(item.getType()) || isBook)
                && rnd.nextDouble() < (cost / 150.0D)) {
            chosenEnchant = CustomEnchant.ASH;
        }

        if (chosenEnchant == null && (isGravediggerApplicable(item.getType()) || isBook)
                && rnd.nextDouble() < (cost / 100.0D)) {
            chosenEnchant = CustomEnchant.GRAVEDIGGER;
            chosenLevel = cost >= 25 && rnd.nextDouble() < 0.4D ? 2 : 1;
        }

        if (chosenEnchant == null && (isShadowDealApplicable(item.getType()) || isBook)
                && rnd.nextDouble() < (cost / 140.0D)) {
            chosenEnchant = CustomEnchant.SHADOW_DEAL;
        }

        if (chosenEnchant == null) return;

        final CustomEnchant ench = chosenEnchant;
        final int lvl = chosenLevel;

        // Apply to the item associated with the enchant event. Replacing slot 0 a tick
        // later can overwrite the player's next item or interfere with the table output.
        ench.apply(item, lvl);
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        AnvilInventory inv = event.getInventory();
        ItemStack first = inv.getItem(0);
        ItemStack second = inv.getItem(1);

        if (first == null || first.getType().isAir()) return;
        if (second == null || second.getType().isAir()) return;

        boolean leftBook = first.getType() == Material.ENCHANTED_BOOK;
        boolean rightBook = second.getType() == Material.ENCHANTED_BOOK;
        boolean sameItems = !leftBook && !rightBook && first.getType() == second.getType();

        // Нельзя прикладывать предмет справа к книге слева (если только оба не книги)
        if (leftBook && !rightBook) return;
        if (!rightBook && !sameItems) return;

        ItemMeta firstMeta = first.getItemMeta();
        ItemMeta secondMeta = second.getItemMeta();
        if (firstMeta == null || secondMeta == null) return;

        // Если ванильная наковальня уже подготовила результат (с ремонтом прочности, переименованием и ванильными чарами), берём его за основу
        ItemStack vanillaResult = event.getResult();
        ItemStack result = (vanillaResult != null && !vanillaResult.getType().isAir())
                ? vanillaResult.clone()
                : first.clone();

        if (vanillaResult == null || vanillaResult.getType().isAir()) {
            ItemMeta resultMeta = result.getItemMeta();
            if (resultMeta == null) return;

            String renameText = inv.getRenameText();
            if (renameText != null && !renameText.isBlank()) {
                resultMeta.displayName(Component.text(renameText));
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
            }
            result.setItemMeta(resultMeta);
        }

        boolean modified = false;
        int customCostAdded = 0;

        for (CustomEnchant enchant : CustomEnchant.values()) {
            int lvl1 = enchant.getLevel(first);
            int lvl2 = enchant.getLevel(second);
            if (lvl1 == 0 && lvl2 == 0) continue;

            if (!leftBook && !isEnchantApplicable(enchant, first.getType())) continue;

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
            if (lvl2 > 0) {
                customCostAdded += Math.max(1, finalLevel * 2);
            }
            modified = true;
        }

        if (modified) {
            event.setResult(result);
            int currentCost = inv.getRepairCost();
            if (currentCost <= 0) {
                inv.setRepairCost(Math.max(1, customCostAdded));
            } else if (customCostAdded > 0 && (vanillaResult == null || vanillaResult.getType().isAir())) {
                inv.setRepairCost(currentCost + customCostAdded);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onPrepareGrindstone(PrepareGrindstoneEvent event) {
        GrindstoneInventory inv = event.getInventory();
        ItemStack result = event.getResult();

        // Если на предмете были только кастомные чары, ванильное точило могло не создать результат
        if (result == null || result.getType().isAir()) {
            ItemStack top = inv.getUpperItem();
            ItemStack bottom = inv.getLowerItem();
            ItemStack single = (top != null && !top.getType().isAir() && (bottom == null || bottom.getType().isAir())) ? top
                    : ((bottom != null && !bottom.getType().isAir() && (top == null || top.getType().isAir())) ? bottom : null);
            if (single == null) return;
            boolean hasCustom = false;
            for (CustomEnchant ce : CustomEnchant.values()) {
                if (ce.getLevel(single) > 0) {
                    hasCustom = true;
                    break;
                }
            }
            if (!hasCustom) return;
            result = single.clone();
        } else {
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
        return m.name().endsWith("_BOW");
    }

    private boolean isEnchantApplicable(CustomEnchant enchant, Material m) {
        return switch (enchant) {
            case DRILL -> isDrillApplicable(m);
            case PULL -> isPullApplicable(m);
            case JACKAL -> isJackalApplicable(m);
            case ASH -> isAshApplicable(m);
            case GRAVEDIGGER -> isGravediggerApplicable(m);
            case SHADOW_DEAL -> isShadowDealApplicable(m);
        };
    }
}

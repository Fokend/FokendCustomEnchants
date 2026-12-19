package me.fokend.customenchants;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

/** Handles `/ce` (`help`, `list`, `enchant`, `book`) for both Brigadier and Bukkit command dispatch. */
final class CustomEnchantsCommand implements BasicCommand, CommandExecutor, TabCompleter {

    private static final List<String> ALL_ENCHANT_IDS = Arrays.stream(CustomEnchant.values())
            .map(e -> e.name().toLowerCase(Locale.ROOT))
            .toList();

    @Override
    public void execute(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        handleCommand(stack.getSender(), args);
    }

    @Override
    public @NotNull Collection<String> suggest(@NotNull CommandSourceStack stack, @NotNull String[] args) {
        return handleTabComplete(stack.getSender(), args);
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        return handleCommand(sender, args);
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        return handleTabComplete(sender, args);
    }

    private boolean handleCommand(CommandSender sender, String[] args) {
        if (args.length == 0 || args[0].equalsIgnoreCase("help")) {
            sender.sendMessage(Component.text("--- Кастомные зачарования /ce ---", NamedTextColor.GOLD));
            sender.sendMessage(Component.text("/ce enchant <id> [уровень] - зачаровать предмет в руке", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("/ce book <id> [уровень] - выдать зачарованную книгу", NamedTextColor.YELLOW));
            sender.sendMessage(Component.text("/ce list - список всех чар", NamedTextColor.YELLOW));
            return true;
        }

        if (args[0].equalsIgnoreCase("list")) {
            sender.sendMessage(Component.text("Доступные чары:", NamedTextColor.GOLD));
            for (CustomEnchant ce : CustomEnchant.values()) {
                String id = ce.name().toLowerCase(Locale.ROOT);
                sender.sendMessage(Component.text(
                        "• " + id + " (" + ce.getDisplayName() + ") [макс. ур. " + ce.getMaxLevel() + "]",
                        NamedTextColor.AQUA));
            }
            return true;
        }

        if (!isAdmin(sender)) {
            sender.sendMessage(Component.text("У вас нет прав для выполнения этой команды!", NamedTextColor.RED));
            return true;
        }

        if (args[0].equalsIgnoreCase("enchant")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(Component.text("Использование: /ce enchant <id> [уровень] (см. /ce list)", NamedTextColor.RED));
                return true;
            }
            CustomEnchant enchant = CustomEnchant.parse(args[1]);
            if (enchant == null) {
                player.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                return true;
            }
            ItemStack hand = player.getInventory().getItemInMainHand();
            if (hand.getType().isAir()) {
                player.sendMessage(Component.text("Возьмите предмет в руку!", NamedTextColor.RED));
                return true;
            }
            if (!enchant.isApplicable(hand.getType()) && hand.getType() != Material.ENCHANTED_BOOK) {
                player.sendMessage(Component.text("Этот чар нельзя применить на данный предмет!", NamedTextColor.RED));
                return true;
            }
            if (CustomEnchant.hasConflicting(hand, enchant)) {
                player.sendMessage(Component.text("Этот чар конфликтует с другим зачарованием на предмете!", NamedTextColor.RED));
                return true;
            }
            int level = parseLevel(args, enchant.getMaxLevel());
            enchant.apply(hand, level);
            String formatted = formatName(enchant, level);
            player.sendMessage(Component.text("Предмет зачарован: " + formatted, NamedTextColor.GREEN));
            return true;
        }

        if (args[0].equalsIgnoreCase("book")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(Component.text("Команда только для игроков!", NamedTextColor.RED));
                return true;
            }
            if (args.length < 2) {
                player.sendMessage(Component.text("Использование: /ce book <id> [уровень] (см. /ce list)", NamedTextColor.RED));
                return true;
            }
            CustomEnchant enchant = CustomEnchant.parse(args[1]);
            if (enchant == null) {
                player.sendMessage(Component.text("Неизвестный чар: " + args[1], NamedTextColor.RED));
                return true;
            }
            int level = parseLevel(args, enchant.getMaxLevel());
            ItemStack book = CustomEnchant.createEnchantedBook(enchant, level);
            Map<Integer, ItemStack> overflow = player.getInventory().addItem(book);
            for (ItemStack drop : overflow.values()) {
                player.getWorld().dropItemNaturally(player.getLocation(), drop);
            }
            player.sendMessage(Component.text("Выдана книга: " + formatName(enchant, level), NamedTextColor.GREEN));
            return true;
        }

        sender.sendMessage(Component.text("Неизвестная подкоманда. Используйте /ce help", NamedTextColor.RED));
        return true;
    }

    private List<String> handleTabComplete(CommandSender sender, String[] args) {
        boolean admin = isAdmin(sender);
        if (args.length == 0) {
            return admin ? List.of("enchant", "book", "list", "help") : List.of("list", "help");
        }
        if (args.length == 1) {
            return filter(admin ? List.of("enchant", "book", "list", "help") : List.of("list", "help"), args[0]);
        }
        if (!admin) {
            return Collections.emptyList();
        }
        boolean isItemCmd = args[0].equalsIgnoreCase("enchant") || args[0].equalsIgnoreCase("book");
        if (args.length == 2 && isItemCmd) {
            return filter(ALL_ENCHANT_IDS, args[1]);
        }
        if (args.length == 3 && isItemCmd) {
            CustomEnchant ce = CustomEnchant.parse(args[1]);
            if (ce != null) {
                List<String> levels = new ArrayList<>(ce.getMaxLevel());
                for (int i = 1; i <= ce.getMaxLevel(); i++) {
                    levels.add(String.valueOf(i));
                }
                return filter(levels, args[2]);
            }
        }
        return Collections.emptyList();
    }

    private static boolean isAdmin(CommandSender sender) {
        return sender.hasPermission("customenchants.admin") || sender.isOp();
    }

    private static int parseLevel(String[] args, int maxLevel) {
        int level = 1;
        if (args.length >= 3) {
            try {
                level = Integer.parseInt(args[2]);
            } catch (NumberFormatException ignored) {
            }
        }
        return Math.max(1, Math.min(level, maxLevel));
    }

    private static String formatName(CustomEnchant enchant, int level) {
        return enchant.getMaxLevel() == 1
                ? enchant.getDisplayName()
                : enchant.getDisplayName() + " " + CustomEnchant.romanOf(level);
    }

    private static List<String> filter(List<String> list, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return list.stream().filter(s -> s.toLowerCase(Locale.ROOT).startsWith(lower)).toList();
    }
}

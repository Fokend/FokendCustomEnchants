package me.fokend.customenchants;

import java.util.Collection;
import java.util.Locale;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

/** Localized Russian display labels and colors for damage causes and potion effects. */
final class EffectFormatting {

    private EffectFormatting() {
    }

    static String formatCause(DamageCause cause) {
        if (cause == null) {
            return "Неизвестный";
        }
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

    static Component formatPotionEffects(Collection<PotionEffect> effects) {
        TextComponent.Builder builder = Component.text();
        boolean first = true;
        for (PotionEffect effect : effects) {
            if (!first) {
                builder.append(Component.text("  "));
            }
            first = false;
            String iconAndName = getEffectLabel(effect.getType());
            String roman = CustomEnchant.romanOf(effect.getAmplifier() + 1);
            NamedTextColor color = getEffectColor(effect.getType());
            builder.append(Component.text(iconAndName + " " + roman, color));
        }
        return builder.build();
    }

    private static String getEffectLabel(PotionEffectType type) {
        return switch (type.getKey().getKey().toLowerCase(Locale.ROOT)) {
            case "speed" -> "⚡ Скорость";
            case "slowness" -> "❄ Замедление";
            case "haste" -> "⛏ Спешка";
            case "mining_fatigue" -> "⛓ Усталость";
            case "strength" -> "🗡 Сила";
            case "instant_health" -> "❤ Лечение";
            case "instant_damage" -> "💔 Урон";
            case "jump_boost" -> "🦘 Прыгучесть";
            case "nausea" -> "🌀 Тошнота";
            case "regeneration" -> "💖 Регенерация";
            case "resistance" -> "🛡 Сопротивление";
            case "fire_resistance" -> "🔥 Огнестойкость";
            case "water_breathing" -> "🫧 Дыхание";
            case "invisibility" -> "👁 Невидимость";
            case "blindness" -> "🌑 Слепота";
            case "night_vision" -> "🌙 Ночное зрение";
            case "hunger" -> "🍖 Голод";
            case "weakness" -> "💔 Слабость";
            case "poison" -> "☣ Отравление";
            case "wither" -> "💀 Иссушение";
            case "health_boost" -> "💗 Доп. здоровье";
            case "absorption" -> "💛 Поглощение";
            case "saturation" -> "🍞 Насыщение";
            case "glowing" -> "✨ Свечение";
            case "levitation" -> "🪶 Левитация";
            case "luck" -> "🍀 Удача";
            case "unluck" -> "🍂 Неудача";
            case "slow_falling" -> "🪂 Плавное падение";
            case "conduit_power" -> "🔱 Морская сила";
            case "dolphins_grace" -> "🐬 Грация дельфина";
            case "bad_omen" -> "☠ Дурное знамение";
            case "hero_of_the_village" -> "🏆 Герой деревни";
            case "darkness" -> "⬛ Тьма";
            case "wind_charged" -> "💨 Заряд ветра";
            case "weaving" -> "🕸 Плетение";
            case "oozing" -> "🟢 Слизь";
            case "infested" -> "🐛 Заражение";
            case "raid_omen" -> "🚩 Рейдовое знамение";
            default -> "✦ " + formatDefaultEffectName(type.getKey().getKey());
        };
    }

    private static String formatDefaultEffectName(String key) {
        String[] parts = key.split("_");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (!part.isEmpty()) {
                if (!sb.isEmpty()) {
                    sb.append(' ');
                }
                sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return sb.toString();
    }

    private static NamedTextColor getEffectColor(PotionEffectType type) {
        return switch (type.getKey().getKey().toLowerCase(Locale.ROOT)) {
            case "speed", "conduit_power", "dolphins_grace" -> NamedTextColor.AQUA;
            case "slowness", "weakness", "resistance" -> NamedTextColor.GRAY;
            case "haste" -> NamedTextColor.YELLOW;
            case "mining_fatigue", "darkness", "blindness" -> NamedTextColor.DARK_GRAY;
            case "strength", "instant_health" -> NamedTextColor.RED;
            case "instant_damage", "wither", "bad_omen", "raid_omen" -> NamedTextColor.DARK_RED;
            case "jump_boost", "hero_of_the_village", "oozing" -> NamedTextColor.GREEN;
            case "nausea", "poison", "infested" -> NamedTextColor.DARK_GREEN;
            case "regeneration" -> NamedTextColor.LIGHT_PURPLE;
            case "fire_resistance", "health_boost", "absorption", "saturation" -> NamedTextColor.GOLD;
            case "water_breathing", "night_vision" -> NamedTextColor.BLUE;
            default -> NamedTextColor.WHITE;
        };
    }
}

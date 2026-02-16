package io.smcode.abilityPlugin;

import lombok.Getter;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class AbilityPlugin extends JavaPlugin implements CommandExecutor {

    private String prepend = "§x§B§A§4§7§F§FA§x§B§A§5§9§E§7b§x§B§B§6§B§D§0i§x§B§B§7§E§B§8l§x§B§B§9§0§A§0i§x§B§C§A§2§8§9t§x§B§C§B§4§7§1y ";
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Objects.requireNonNull(getCommand("ability")).setExecutor(this);
    }

    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String @NotNull [] args) {
        if(!(sender instanceof Player player)) {
            sender.sendMessage(prepend + "§cOnly players  can use abilities.");
            return true;
        }

        if(!player.hasPermission("abilities.use")) {
            player.sendMessage(prepend + "§cYou don't have enough permissions.");
            return true;
        }

        if(args.length < 1) {
            player.sendMessage(prepend + "§eUsage: §7/§eability §blightning");
            return true;
        }

        String ability = args[0].toLowerCase();
        if(ability.equals("lightning")) {
            int radius = getConfig().getInt("lightning.radius", 5);
            int cooldownSeconds = getConfig().getInt("lightning.cooldownSeconds", 90);
            if (!isOffCooldown(player.getUniqueId(), "lightning")) {
                long remaining = getRemainingSeconds(player.getUniqueId(), "lightning");
                player.sendMessage(prepend + "§6Cooldown§8: §6" + remaining + "s");
                return true;
            }

            LivingEntity target = getTargetLivingEntity(player, radius);
            if(target == null) {
                player.sendMessage(prepend + "§cNo entiy in sight within " + radius + " blocks");
                return true;
            }

            Location loc = target.getLocation();
            loc.getWorld().strikeLightning(loc);

            setCooldown(player.getUniqueId(), "lightning", cooldownSeconds);
            player.sendMessage(prepend + "§aLightning ability used!");
            return true;
        }

        player.sendMessage(prepend + "§cUnknown ability: " + ability);
        return true;
    }

    private void setCooldown(UUID uuid, String ability, int cooldownSeconds) {
        long nextAllowed = System.currentTimeMillis() + (cooldownSeconds * 1000L);
        cooldowns.computeIfAbsent(uuid, k -> new ConcurrentHashMap<>()).put(ability, nextAllowed);
    }

    private boolean isOffCooldown(UUID uuid, String ability) {
        long now = System.currentTimeMillis();
        long next = cooldowns
                .getOrDefault(uuid, Map.of())
                .getOrDefault(ability, 0L);
        return now >= next;
    }

    private long getRemainingSeconds(UUID uuid, String ability) {
        long now = System.currentTimeMillis();
        long next = cooldowns
                .getOrDefault(uuid, Map.of())
                .getOrDefault(ability, 0L);
        long remainingMs = Math.max(0L, next - now);
        return (long) Math.ceil(remainingMs / 1000.0);
    }

    private LivingEntity getTargetLivingEntity(Player player, int radius) {
        Entity target = player.getTargetEntity(radius);
        if(target instanceof LivingEntity living) return living;
        return null;
    }
}

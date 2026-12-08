package pl.gazikfr.plugin;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class GazikFrAlchemik extends JavaPlugin implements CommandExecutor, Listener {

    private final Map<UUID, Long> cooldowns = new HashMap<>();
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        if (getCommand("alchemik") != null) {
            getCommand("alchemik").setExecutor(this);
        }
        getLogger().info("GazikFrAlchemik zostal pomyslnie uruchomiony!");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Ta komenda jest dostepna tylko dla gracza.");
            return true;
        }
        long now = System.currentTimeMillis();
        long until = cooldowns.getOrDefault(player.getUniqueId(), 0L);
        if (now < until) {
            long left = Math.max(1L, (until - now) / 1000L);
            player.sendMessage(color("&#a855f7&lGAZIKFR &8» &7Odczekaj jeszcze &d" + left + "s&7!"));
            return true;
        }
        cooldowns.put(player.getUniqueId(), now + 15000L);
        int roll = ThreadLocalRandom.current().nextInt(100) + 1;
        if (roll <= 50) {
            for (Entity entity : player.getNearbyEntities(6, 6, 6)) {
                if (entity instanceof LivingEntity target && !entity.equals(player)) {
                    target.addPotionEffect(new PotionEffect(PotionEffectType.POISON, 100, 1));
                    target.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, 80, 1));
                }
            }
            player.playSound(player.getLocation(), Sound.ENTITY_SPLASH_POTION_BREAK, 1.0f, 1.0f);
            player.sendMessage(color("&#a855f7&lALCHEMIK &8» &aRzucasz toksyczną miksturę na wrogów!"));
        } else {
            player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 120, 1));
            player.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, 100, 1));
            player.playSound(player.getLocation(), Sound.ENTITY_PLAYER_LEVELUP, 1.0f, 1.2f);
            player.sendMessage(color("&#a855f7&lALCHEMIK &8» &dWypiłeś szalony eliksir ochronny!"));
        }
        return true;
    }

    private String color(String msg) {
        Matcher matcher = HEX_PATTERN.matcher(msg);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            String hex = matcher.group(1);
            StringBuilder replacement = new StringBuilder("§x");
            for (char c : hex.toCharArray()) {
                replacement.append('§').append(c);
            }
            matcher.appendReplacement(buffer, replacement.toString());
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
}
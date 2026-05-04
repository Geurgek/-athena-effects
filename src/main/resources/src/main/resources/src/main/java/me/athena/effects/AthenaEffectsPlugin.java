package me.athena.effects;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.*;

public class AthenaEffectsPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, Set<PotionEffectType>> positives = new HashMap<>();
    private final Map<UUID, Set<PotionEffectType>> negatives = new HashMap<>();
    private final Random random = new Random();

    private final List<PotionEffectType> POSITIVE = Arrays.asList(
            PotionEffectType.SPEED,
            PotionEffectType.STRENGTH,
            PotionEffectType.JUMP_BOOST,
            PotionEffectType.REGENERATION,
            PotionEffectType.RESISTANCE
    );

    private final List<PotionEffectType> NEGATIVE = Arrays.asList(
            PotionEffectType.SLOWNESS,
            PotionEffectType.WEAKNESS,
            PotionEffectType.POISON,
            PotionEffectType.BLINDNESS,
            PotionEffectType.HUNGER
    );

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player p = e.getEntity();

        Set<PotionEffectType> pos = positives.getOrDefault(p.getUniqueId(), new HashSet<>());

        if (!pos.isEmpty()) {
            removePositive(p);
        } else {
            giveNegative(p);
        }
    }

    @EventHandler
    public void onKill(EntityDamageByEntityEvent e) {
        if (!(e.getEntity() instanceof Player victim)) return;
        if (!(e.getDamager() instanceof Player killer)) return;

        if (victim.getHealth() - e.getFinalDamage() > 0) return;

        Bukkit.getScheduler().runTask(this, () -> handleKill(killer));
    }

    private void handleKill(Player p) {

        Set<PotionEffectType> pos = positives.computeIfAbsent(p.getUniqueId(), k -> new HashSet<>());
        Set<PotionEffectType> neg = negatives.computeIfAbsent(p.getUniqueId(), k -> new HashSet<>());

        if (!pos.isEmpty()) {
            givePositive(p);
            return;
        }

        if (!neg.isEmpty()) {
            removeNegative(p);
            return;
        }

        givePositive(p);
    }

    private void givePositive(Player p) {
        PotionEffectType type = randomFrom(POSITIVE);

        p.addPotionEffect(new PotionEffect(type, Integer.MAX_VALUE, 0));
        positives.computeIfAbsent(p.getUniqueId(), k -> new HashSet<>()).add(type);

        p.sendMessage(ChatColor.GREEN + "Blessing: " + type.getName());
    }

    private void removePositive(Player p) {
        Set<PotionEffectType> set = positives.get(p.getUniqueId());
        if (set == null || set.isEmpty()) return;

        PotionEffectType type = randomFrom(set);

        p.removePotionEffect(type);
        set.remove(type);

        p.sendMessage(ChatColor.RED + "Lost blessing: " + type.getName());
    }

    private void giveNegative(Player p) {
        PotionEffectType type = randomFrom(NEGATIVE);

        p.addPotionEffect(new PotionEffect(type, Integer.MAX_VALUE, 0));
        negatives.computeIfAbsent(p.getUniqueId(), k -> new HashSet<>()).add(type);

        p.sendMessage(ChatColor.RED + "Curse: " + type.getName());
    }

    private void removeNegative(Player p) {
        Set<PotionEffectType> set = negatives.get(p.getUniqueId());
        if (set == null || set.isEmpty()) return;

        PotionEffectType type = randomFrom(set);

        p.removePotionEffect(type);
        set.remove(type);

        p.sendMessage(ChatColor.YELLOW + "Curse removed: " + type.getName());
    }

    private PotionEffectType randomFrom(Collection<PotionEffectType> set) {
        return new ArrayList<>(set).get(random.nextInt(set.size()));
    }
}

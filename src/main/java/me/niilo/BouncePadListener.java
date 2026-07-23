package me.niilo.bouncepads;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BouncePadListener implements Listener {

    private final BouncePads plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public BouncePadListener(BouncePads plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (event.getTo() == null) {
            return;
        }

        if (event.getFrom().getBlockX() == event.getTo().getBlockX()
                && event.getFrom().getBlockY() == event.getTo().getBlockY()
                && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();

        Material blockBelow = player.getLocation()
                .subtract(0, 1, 0)
                .getBlock()
                .getType();

        if (blockBelow != Material.SLIME_BLOCK) {
            return;
        }

        long currentTime = System.currentTimeMillis();
        long cooldownMilliseconds =
                plugin.getConfig().getLong("cooldown-milliseconds", 1000);

        long lastLaunch = cooldowns.getOrDefault(player.getUniqueId(), 0L);

        if (currentTime - lastLaunch < cooldownMilliseconds) {
            return;
        }

        cooldowns.put(player.getUniqueId(), currentTime);

        double verticalPower =
                plugin.getConfig().getDouble("vertical-power", 1.5);

        double forwardPower =
                plugin.getConfig().getDouble("forward-power", 0.4);

        Vector launchVelocity = player.getLocation()
                .getDirection()
                .multiply(forwardPower);

        launchVelocity.setY(verticalPower);
        player.setVelocity(launchVelocity);

        if (plugin.getConfig().getBoolean("particles.enabled", true)) {
            player.getWorld().spawnParticle(
                    Particle.CLOUD,
                    player.getLocation(),
                    plugin.getConfig().getInt("particles.amount", 20),
                    0.4,
                    0.1,
                    0.4,
                    0.05
            );
        }

        if (plugin.getConfig().getBoolean("sound.enabled", true)) {
            player.getWorld().playSound(
                    player.getLocation(),
                    Sound.ENTITY_SLIME_JUMP,
                    1.0f,
                    1.0f
            );
        }
    }
}
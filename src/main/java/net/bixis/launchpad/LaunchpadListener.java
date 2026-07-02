package net.bixis.launchpad;

import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class LaunchpadListener implements Listener {

    private final BixisLaunchpadPlugin plugin;
    private final LaunchpadManager manager;
    private final Set<UUID> launched = new HashSet<>();

    public LaunchpadListener(BixisLaunchpadPlugin plugin, LaunchpadManager manager) {
        this.plugin = plugin;
        this.manager = manager;
    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        if (!event.hasChangedBlock()) return;

        Player player = event.getPlayer();
        Block standingOn = event.getTo().getBlock().getRelative(0, -1, 0);

        Launchpad lp = manager.getAt(standingOn);
        if (lp == null) return;

        double yaw = Math.toRadians(player.getLocation().getYaw());
        Vector velocity = new Vector(
                -Math.sin(yaw) * lp.getHorizontal(),
                lp.getVertical(),
                Math.cos(yaw) * lp.getHorizontal()
        );
        player.setVelocity(velocity);
        player.playSound(player.getLocation(), Sound.ENTITY_WITHER_SHOOT, 1.0f, 1.0f);

        UUID uid = player.getUniqueId();
        launched.add(uid);
        new BukkitRunnable() {
            @Override
            public void run() {
                launched.remove(uid);
            }
        }.runTaskLater(plugin, 60L); // 3 seconds
    }

    @EventHandler
    public void onFallDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        if (!(event.getEntity() instanceof Player player)) return;
        if (launched.contains(player.getUniqueId())) {
            event.setCancelled(true);
        }
    }
}

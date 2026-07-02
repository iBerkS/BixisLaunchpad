package net.bixis.launchpad;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LaunchpadCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBCOMMANDS = Arrays.asList("set", "remove", "list", "tp");
    private static final String PERM = "bixislaunchpad.admin";

    private final LaunchpadManager manager;

    public LaunchpadCommand(LaunchpadManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(PERM)) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cThis command can only be used by players.");
            return true;
        }
        if (args.length == 0) {
            sendUsage(sender);
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "set" -> handleSet(player, args);
            case "remove" -> handleRemove(player);
            case "list" -> handleList(player);
            case "tp" -> handleTp(player, args);
            default -> { sendUsage(sender); yield true; }
        };
    }

    private boolean handleSet(Player player, String[] args) {
        if (args.length < 3) {
            player.sendMessage("§eUsage: /launchpad set <horizontal> <vertical>");
            return true;
        }
        double horizontal, vertical;
        try {
            horizontal = Double.parseDouble(args[1]);
            vertical = Double.parseDouble(args[2]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid number. Use decimal values like 1.5");
            return true;
        }

        Block target = getTargetBlock(player);
        if (target == null) {
            player.sendMessage("§cNo block in sight (max 5 blocks).");
            return true;
        }

        boolean added = manager.register(target, horizontal, vertical);
        if (added) {
            player.sendMessage(String.format("§aLaunchpad registered at §e%s §a[%d, %d, %d] §awith H=§e%.2f §aV=§e%.2f",
                    target.getWorld().getName(), target.getX(), target.getY(), target.getZ(),
                    horizontal, vertical));
        } else {
            player.sendMessage("§cThere is already a launchpad at that block.");
        }
        return true;
    }

    private boolean handleRemove(Player player) {
        Block target = getTargetBlock(player);
        if (target == null) {
            player.sendMessage("§cNo block in sight (max 5 blocks).");
            return true;
        }
        boolean removed = manager.remove(target);
        if (removed) {
            player.sendMessage(String.format("§aLaunchpad removed at §e%s §a[%d, %d, %d].",
                    target.getWorld().getName(), target.getX(), target.getY(), target.getZ()));
        } else {
            player.sendMessage("§cNo launchpad found at that block.");
        }
        return true;
    }

    private boolean handleList(Player player) {
        List<Launchpad> all = manager.getAll();
        if (all.isEmpty()) {
            player.sendMessage("§eNo launchpads registered.");
            return true;
        }
        player.sendMessage("§6--- Launchpads (" + all.size() + ") ---");
        for (Launchpad lp : all) {
            player.sendMessage(String.format("§e#%d §7%s [%d, %d, %d] §aH=§e%.2f §aV=§e%.2f",
                    lp.getId(), lp.getWorld(), lp.getX(), lp.getY(), lp.getZ(),
                    lp.getHorizontal(), lp.getVertical()));
        }
        return true;
    }

    private boolean handleTp(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage("§eUsage: /launchpad tp <id>");
            return true;
        }
        int id;
        try {
            id = Integer.parseInt(args[1]);
        } catch (NumberFormatException e) {
            player.sendMessage("§cInvalid id. Must be an integer.");
            return true;
        }

        Launchpad lp = manager.getById(id);
        if (lp == null) {
            player.sendMessage("§cNo launchpad with id §e" + id + "§c.");
            return true;
        }

        World world = player.getServer().getWorld(lp.getWorld());
        if (world == null) {
            player.sendMessage("§cWorld §e" + lp.getWorld() + "§c is not loaded.");
            return true;
        }

        Location dest = new Location(world, lp.getX() + 0.5, lp.getY() + 1, lp.getZ() + 0.5);
        player.teleport(dest);
        player.sendMessage(String.format("§aTeleported to launchpad §e#%d §aat §e%s [%d, %d, %d].",
                lp.getId(), lp.getWorld(), lp.getX(), lp.getY(), lp.getZ()));
        return true;
    }

    private Block getTargetBlock(Player player) {
        RayTraceResult result = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(), player.getEyeLocation().getDirection(), 5.0);
        if (result == null || result.getHitBlock() == null) return null;
        return result.getHitBlock();
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage("§6/launchpad set <horizontal> <vertical> §7— register target block");
        sender.sendMessage("§6/launchpad remove §7— remove launchpad at target block");
        sender.sendMessage("§6/launchpad list §7— list all launchpads");
        sender.sendMessage("§6/launchpad tp <id> §7— teleport to launchpad");
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission(PERM)) return List.of();

        if (args.length == 1) {
            return filterStartsWith(SUBCOMMANDS, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("tp")) {
            List<String> ids = new ArrayList<>();
            for (Launchpad lp : manager.getAll()) {
                ids.add(String.valueOf(lp.getId()));
            }
            return filterStartsWith(ids, args[1]);
        }

        if (args[0].equalsIgnoreCase("set")) {
            if (args.length == 2) return List.of("<horizontal>");
            if (args.length == 3) return List.of("<vertical>");
        }

        return List.of();
    }

    private static List<String> filterStartsWith(List<String> options, String prefix) {
        List<String> result = new ArrayList<>();
        for (String opt : options) {
            if (opt.toLowerCase().startsWith(prefix.toLowerCase())) result.add(opt);
        }
        return result;
    }
}

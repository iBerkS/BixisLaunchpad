package net.bixis.launchpad;

import org.bukkit.plugin.java.JavaPlugin;

public class BixisLaunchpadPlugin extends JavaPlugin {

    private LaunchpadManager manager;

    @Override
    public void onEnable() {
        getDataFolder().mkdirs();

        manager = new LaunchpadManager(this);

        LaunchpadCommand handler = new LaunchpadCommand(manager);
        getCommand("launchpad").setExecutor(handler);
        getCommand("launchpad").setTabCompleter(handler);

        getServer().getPluginManager().registerEvents(new LaunchpadListener(this, manager), this);

        getLogger().info("BixisLaunchpad enabled. " + manager.getAll().size() + " launchpad(s) loaded.");
    }

    @Override
    public void onDisable() {
        getLogger().info("BixisLaunchpad disabled.");
    }
}

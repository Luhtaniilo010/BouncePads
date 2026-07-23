package me.niilo.bouncepads;

import org.bukkit.plugin.java.JavaPlugin;

public final class BouncePads extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        getServer().getPluginManager().registerEvents(
                new BouncePadListener(this),
                this
        );

        getLogger().info("BouncePads has been enabled!");
    }

    @Override
    public void onDisable() {
        getLogger().info("BouncePads has been disabled!");
    }
}
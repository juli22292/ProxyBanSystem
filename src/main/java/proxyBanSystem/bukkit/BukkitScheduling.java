package proxyBanSystem.bukkit;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.function.Consumer;

/**
 * Runs player-bound tasks on the correct thread for Bukkit, Spigot, Paper, Purpur, Leaf and Folia.
 * Folia's entity scheduler is accessed reflectively so the plugin still compiles against the plain Spigot API.
 */
final class BukkitScheduling {

    private static final boolean FOLIA = classExists("io.papermc.paper.threadedregions.RegionizedServer");

    private static Plugin plugin;

    private BukkitScheduling() {
    }

    static void init(Plugin owningPlugin) {
        plugin = owningPlugin;
    }

    static void runForPlayer(Player player, Runnable task) {
        if (plugin == null || !plugin.isEnabled()) {
            task.run();
            return;
        }

        if (FOLIA) {
            if (runOnEntityScheduler(player, task)) {
                return;
            }
            task.run();
            return;
        }

        if (Bukkit.isPrimaryThread()) {
            task.run();
        } else {
            Bukkit.getScheduler().runTask(plugin, task);
        }
    }

    private static boolean runOnEntityScheduler(Player player, Runnable task) {
        try {
            // Resolve through the public API interfaces; the server implementation classes may not be public.
            Method getScheduler = org.bukkit.entity.Entity.class.getMethod("getScheduler");
            Object scheduler = getScheduler.invoke(player);
            Class<?> entityScheduler = Class.forName("io.papermc.paper.threadedregions.scheduler.EntityScheduler");
            Method run = entityScheduler.getMethod("run", Plugin.class, Consumer.class, Runnable.class);
            Consumer<Object> consumer = ignored -> task.run();
            run.invoke(scheduler, plugin, consumer, null);
            return true;
        } catch (ReflectiveOperationException | RuntimeException e) {
            plugin.getLogger().warning("Could not schedule task on the Folia entity scheduler: " + e.getMessage());
            return false;
        }
    }

    private static boolean classExists(String name) {
        try {
            Class.forName(name);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }
}

package com.example.customsurvival;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLevelChangeEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

/** 플레이어 이름표(머리 위/탭 목록) 앞에 [Lv.N] 을 표시합니다. */
public final class LevelTagListener implements Listener {
    private final JavaPlugin plugin;

    public LevelTagListener(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    private static String teamName(Player player) {
        return "lv" + player.getUniqueId().toString().replace("-", "").substring(0, 14);
    }

    public void update(Player player, int level) {
        Scoreboard board = Bukkit.getScoreboardManager().getMainScoreboard();
        String name = teamName(player);
        Team team = board.getTeam(name);
        if (team == null) {
            team = board.registerNewTeam(name);
        }
        team.prefix(Component.text("[Lv." + level + "] ", NamedTextColor.GREEN));
        if (!team.hasEntry(player.getName())) {
            team.addEntry(player.getName());
        }
    }

    public void remove(Player player) {
        Team team = Bukkit.getScoreboardManager().getMainScoreboard().getTeam(teamName(player));
        if (team != null) {
            team.unregister();
        }
    }

    public void updateAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            update(player, player.getLevel());
        }
    }

    public void removeAll() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            remove(player);
        }
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        update(e.getPlayer(), e.getPlayer().getLevel());
    }

    @EventHandler
    public void onLevelChange(PlayerLevelChangeEvent e) {
        update(e.getPlayer(), e.getNewLevel());
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent e) {
        Player player = e.getPlayer();
        Bukkit.getScheduler().runTask(plugin, () -> update(player, player.getLevel()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        remove(e.getPlayer());
    }
}

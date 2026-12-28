package pl.twojanazwa.macelevels;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import pl.twojanazwa.macelevels.listener.*;
import pl.twojanazwa.macelevels.manager.MaceManager;
public class MaceLevelsPL extends JavaPlugin {
    private MaceManager maceManager;
    @Override
    public void onEnable() {
        saveDefaultConfig();
        this.maceManager = new MaceManager(this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(this, maceManager), this);
        getServer().getPluginManager().registerEvents(new PlayerKillListener(this, maceManager), this);
        getServer().getPluginManager().registerEvents(new MaceProtectionListener(this, maceManager), this);
        Bukkit.getScheduler().runTaskTimer(this, () -> {
            for (Player p : Bukkit.getOnlinePlayers()) {
                if (maceManager.isGodMace(p.getInventory().getItemInMainHand())) {
                    p.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, 45, 1, true, false));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45, 1, true, false));
                    p.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, 45, 0, true, false));
                }
            }
        }, 20L, 20L);
    }
    @Override
    public void onDisable() {
        if (maceManager != null) maceManager.saveData();
    }
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("mace")) return false;
        if (args.length == 0 || args[0].equalsIgnoreCase("info")) {
            if (sender instanceof Player p) {
                p.sendMessage(ChatColor.GOLD + "Twoj aktualny poziom Mace: " + ChatColor.RED + maceManager.getLevel(p.getUniqueId()) + "/10");
            }
            return true;
        }
        if (args[0].equalsIgnoreCase("reload") && sender.hasPermission("macelevels.admin")) {
            reloadConfig();
            sender.sendMessage(ChatColor.GREEN + "Przeladowano konfiguracje MaceLevelsPL!");
            return true;
        }
        if (args[0].equalsIgnoreCase("ustaw") && args.length == 3 && sender.hasPermission("macelevels.admin")) {
            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) { sender.sendMessage(ChatColor.RED + "Nie znaleziono gracza!"); return true; }
            int lvl = Math.max(1, Math.min(10, Integer.parseInt(args[2])));
            maceManager.setLevel(target.getUniqueId(), lvl);
            maceManager.giveOrUpdateMace(target, lvl);
            sender.sendMessage(ChatColor.GREEN + "Ustawiono poziom " + lvl + " dla gracza " + target.getName());
            return true;
        }
        return true;
    }
}

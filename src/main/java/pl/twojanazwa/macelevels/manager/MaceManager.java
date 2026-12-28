package pl.twojanazwa.macelevels.manager;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import pl.twojanazwa.macelevels.MaceLevelsPL;
import java.io.File;
import java.io.IOException;
import java.util.*;
public class MaceManager {
    private final MaceLevelsPL plugin;
    private final NamespacedKey levelKey;
    private final Map<UUID, Integer> levels = new HashMap<>();
    private final File dataFile;
    private FileConfiguration dataConfig;
    public MaceManager(MaceLevelsPL plugin) {
        this.plugin = plugin;
        this.levelKey = new NamespacedKey(plugin, "mace_poziom");
        this.dataFile = new File(plugin.getDataFolder(), "gracze.yml");
        loadData();
    }
    public int getLevel(UUID uuid) { return levels.getOrDefault(uuid, 1); }
    public void setLevel(UUID uuid, int lvl) { levels.put(uuid, Math.max(1, Math.min(10, lvl))); saveData(); }
    public boolean hasPlayer(UUID uuid) { return levels.containsKey(uuid); }
    public void giveOrUpdateMace(Player player, int level) {
        for (int i = 0; i < player.getInventory().getSize(); i++) {
            if (isCustomMace(player.getInventory().getItem(i))) player.getInventory().setItem(i, null);
        }
        player.getInventory().addItem(createMace(level));
    }
    public ItemStack createMace(int level) {
        ItemStack item = new ItemStack(Material.MACE);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.setUnbreakable(true);
        meta.setCustomModelData(level);
        meta.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);
        List<String> lore = new ArrayList<>();
        if (level == 10) {
            meta.setDisplayName(ChatColor.DARK_RED + "" + ChatColor.BOLD + "★ GOD MACE ★ " + ChatColor.GOLD + "[Poziom 10]");
            lore.add(ChatColor.RED + "Najpotezniejsza bron na serwerze!");
            lore.add(ChatColor.YELLOW + "Pasywne moce: Sila II, Szybkosc II, Odpornosc na ogien");
            meta.addEnchant(Enchantment.DENSITY, 5, true);
            meta.addEnchant(Enchantment.WIND_BURST, 3, true);
            meta.addEnchant(Enchantment.BREACH, 4, true);
            meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
            meta.addEnchant(Enchantment.KNOCKBACK, 2, true);
            meta.addEnchant(Enchantment.UNBREAKING, 10, true);
        } else {
            meta.setDisplayName(ChatColor.GOLD + "" + ChatColor.BOLD + "Mace " + ChatColor.YELLOW + "[Poziom " + level + "/10]");
            lore.add(ChatColor.GRAY + "Zabijaj graczy, aby ulepszyc do GOD MACE!");
            if (level >= 2) meta.addEnchant(Enchantment.DENSITY, Math.min(level - 1, 5), true);
            if (level >= 4) meta.addEnchant(Enchantment.WIND_BURST, Math.min((level - 2) / 2, 3), true);
            if (level >= 6) meta.addEnchant(Enchantment.BREACH, Math.min(level - 5, 4), true);
            if (level >= 8) meta.addEnchant(Enchantment.FIRE_ASPECT, 2, true);
        }
        meta.setLore(lore);
        meta.addItemFlags(ItemFlag.HIDE_UNBREAKABLE);
        item.setItemMeta(meta);
        return item;
    }
    public boolean isCustomMace(ItemStack item) {
        if (item == null || item.getType() != Material.MACE || !item.hasItemMeta()) return false;
        return item.getItemMeta().getPersistentDataContainer().has(levelKey, PersistentDataType.INTEGER);
    }
    public boolean isGodMace(ItemStack item) {
        if (!isCustomMace(item)) return false;
        Integer lvl = item.getItemMeta().getPersistentDataContainer().get(levelKey, PersistentDataType.INTEGER);
        return lvl != null && lvl == 10;
    }
    private void loadData() {
        if (!dataFile.exists()) return;
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
        for (String key : dataConfig.getKeys(false)) levels.put(UUID.fromString(key), dataConfig.getInt(key));
    }
    public void saveData() {
        dataConfig = new YamlConfiguration();
        for (Map.Entry<UUID, Integer> e : levels.entrySet()) dataConfig.set(e.getKey().toString(), e.getValue());
        try { dataConfig.save(dataFile); } catch (IOException ignored) {}
    }
}

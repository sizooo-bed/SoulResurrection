package fr.sizooo.soulresurrection.items;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import fr.sizooo.soulresurrection.Main;
import java.util.Arrays;

public class SoulItem {
    
    private static NamespacedKey SOUL_KEY;
    
    public static void initialize(Main plugin) {
        SOUL_KEY = new NamespacedKey(plugin, "soul_item");
    }
    
    public static ItemStack createSoul(String mobType) {
        ItemStack soul = new ItemStack(Material.BONE);
        ItemMeta meta = soul.getItemMeta();
        
        meta.setDisplayName("§fÂme de " + mobType);
        meta.setLore(Arrays.asList(
            "§7L'âme flottante d'une créature",
            "§8Clic droit pour ressusciter"
        ));
        
        // CustomModelData pour un modèle unique
        meta.setCustomModelData(1000);
        
        // Donnée persistante
        if (SOUL_KEY != null) {
            meta.getPersistentDataContainer().set(
                SOUL_KEY, 
                PersistentDataType.STRING, 
                mobType
            );
        }
        
        soul.setItemMeta(meta);
        return soul;
    }
    
    public static boolean isSoulItem(ItemStack item) {
        if (item == null || item.getType() != Material.BONE || !item.hasItemMeta()) {
            return false;
        }
        
        ItemMeta meta = item.getItemMeta();
        return meta.hasCustomModelData() && meta.getCustomModelData() == 1000;
    }
    
    public static String getSoulType(ItemStack soul) {
        if (!isSoulItem(soul)) return null;
        
        ItemMeta meta = soul.getItemMeta();
        if (SOUL_KEY != null) {
            return meta.getPersistentDataContainer().get(SOUL_KEY, PersistentDataType.STRING);
        }
        return null;
    }
}
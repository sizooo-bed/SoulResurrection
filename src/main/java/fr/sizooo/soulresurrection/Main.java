package fr.sizooo.soulresurrection;

import fr.sizooo.soulresurrection.items.SoulItem;
import fr.sizooo.soulresurrection.listeners.MobDeathListener;
import fr.sizooo.soulresurrection.listeners.SoulClickListener;
import org.bukkit.plugin.java.JavaPlugin;

public class Main extends JavaPlugin {
    
    @Override
    public void onEnable() {
        getLogger().info("§a✅ SoulResurrection activé !");
        
        // Initialiser les items
        SoulItem.initialize(this);
        
        // Enregistrer les listeners
        getServer().getPluginManager().registerEvents(new MobDeathListener(this), this);
        getServer().getPluginManager().registerEvents(new SoulClickListener(this), this);
        
        getLogger().info("§aPrêt à ressusciter des cochons !");
    }
    
    @Override
    public void onDisable() {
        getLogger().info("§cSoulResurrection désactivé");
    }
}
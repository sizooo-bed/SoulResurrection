package fr.sizooo.soulresurrection.listeners;

import fr.sizooo.soulresurrection.Main;
import fr.sizooo.soulresurrection.items.SoulItem;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;

public class MobDeathListener implements Listener {
    
    private final Main plugin;
    
    public MobDeathListener(Main plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onEntityDeath(EntityDeathEvent event) {
        // Pour commencer, seulement les cochons
        if (event.getEntityType() != EntityType.PIG) {
            return;
        }
        
        Location deathLocation = event.getEntity().getLocation();
        
        // Créer l'âme
        ItemStack soul = SoulItem.createSoul("Cochon");
        
        // Faire apparaître l'âme à l'endroit de la mort
        deathLocation.getWorld().dropItemNaturally(deathLocation, soul);
        
        // Feedback au joueur
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            killer.sendMessage("§e✨ Une âme s'échappe du cochon...");
            killer.sendMessage("§7Ramasse-la et fais un clic droit pour ressusciter !");
        }
    }
}
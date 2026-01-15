package fr.sizooo.soulresurrection.listeners;

import fr.sizooo.soulresurrection.Main;
import fr.sizooo.soulresurrection.items.SoulItem;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.inventory.EntityEquipment;

public class SoulClickListener implements Listener {
    
    private final Main plugin;
    
    public SoulClickListener(Main plugin) {
        this.plugin = plugin;
    }
    
    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        // Vérifier que c'est un clic droit
        if (event.getAction() != Action.RIGHT_CLICK_AIR && 
            event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        
        // Vérifier si c'est une âme
        if (!SoulItem.isSoulItem(item)) {
            return;
        }
        
        event.setCancelled(true);
        
        // Vérifier où le joueur regarde
        Location spawnLocation;
        
        // Si le joueur regarde un bloc
        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            spawnLocation = event.getClickedBlock().getLocation().add(0.5, 1, 0.5);
        } else {
            // Clique droit dans l'air
            org.bukkit.util.RayTraceResult rayTrace = player.rayTraceBlocks(10);
            
            if (rayTrace != null && rayTrace.getHitBlock() != null) {
                spawnLocation = rayTrace.getHitBlock().getLocation().add(0.5, 1, 0.5);
            } else {
                // Le joueur regarde dans le vide
                spawnLocation = player.getEyeLocation().add(
                    player.getLocation().getDirection().multiply(3)
                );
                
                // Ajuster pour être au sol
                Location groundLocation = findGroundLocation(spawnLocation);
                if (groundLocation != null) {
                    spawnLocation = groundLocation;
                }
                
                player.sendMessage("§e💡 Le cochon apparaîtra devant vous !");
            }
        }
        
        // Vérifier que l'emplacement est sûr
        if (spawnLocation.getBlock().getType().isSolid() || 
            spawnLocation.add(0, 1, 0).getBlock().getType().isSolid()) {
            player.sendMessage("§c❌ L'emplacement n'est pas sûr pour la résurrection !");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }
        
        // Animation de résurrection avec zombified_piglin
        animateZombifiedPiglinResurrection(spawnLocation, player);
        
        // Consommer l'âme
        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }
        
        player.sendMessage("§a§l✨ RÉSURRECTION ! §7Un cochon zombifié revient à la vie...");
    }
    
    /**
     * Trouve un emplacement sûr au sol
     */
    private Location findGroundLocation(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        
        // Chercher vers le bas jusqu'à trouver un bloc solide
        for (int i = y; i > world.getMinHeight(); i--) {
            Material blockType = world.getBlockAt(x, i, z).getType();
            Material aboveType = world.getBlockAt(x, i + 1, z).getType();
            
            if (blockType.isSolid() && !aboveType.isSolid()) {
                return new Location(world, x + 0.5, i + 1, z + 0.5);
            }
        }
        return null;
    }
    
    private void animateZombifiedPiglinResurrection(Location location, Player targetPlayer) {
        World world = location.getWorld();
        
        // Étape 1 : Effets initiaux
        world.playSound(location, Sound.BLOCK_BELL_USE, 1.0f, 0.5f);
        world.playSound(location, Sound.ENTITY_ZOMBIFIED_PIGLIN_AMBIENT, 0.7f, 1.0f);
        
        // Particules de l'âme
        for (int i = 0; i < 10; i++) {
            world.spawnParticle(Particle.SOUL, 
                location.getX(), 
                location.getY() + 0.5, 
                location.getZ(), 
                3, 0.2, 0.3, 0.2, 0.1);
        }
        
        // Particules de portail du Nether (pour l'effet zombifié)
        for (int i = 0; i < 5; i++) {
            world.spawnParticle(Particle.PORTAL, 
                location.getX(), 
                location.getY() + 0.5, 
                location.getZ(), 
                2, 0.2, 0.3, 0.2, 0);
        }
        
        // Étape 2 : Apparition après un délai
        new BukkitRunnable() {
            @Override
            public void run() {
                // Effet de flash et de transformation
                world.playSound(location, Sound.ENTITY_ZOMBIFIED_PIGLIN_ANGRY, 1.0f, 0.8f);
                world.playSound(location, Sound.ENTITY_ZOMBIE_VILLAGER_CURE, 0.8f, 1.5f);
                
                // Créer le zombified_piglin
                ZombifiedPiglin zombifiedPig = (ZombifiedPiglin) world.spawnEntity(location, EntityType.ZOMBIFIED_PIGLIN);
                
                // Modifications d'apparence et de comportement
                zombifiedPig.setCustomName("§cCochon Zombifié");
                zombifiedPig.setCustomNameVisible(true);
                zombifiedPig.setGlowing(false); // On peut l'activer si on veut
                zombifiedPig.setAdult();
                
                // Désactiver l'agressivité (très important !)
                zombifiedPig.setAngry(false);
                zombifiedPig.setShouldBurnInDay(false); // Ne brûle pas au soleil
                
                // Retirer l'arme par défaut (épée en or)
                EntityEquipment equipment = zombifiedPig.getEquipment();
                if (equipment != null) {
                    equipment.clear(); // Enlève tout l'équipement
                    equipment.setItemInMainHand(null);
                }
                
                // Désactiver certaines parties de l'IA pour qu'il soit pacifique
                zombifiedPig.setAI(true); // On garde l'IA pour le déplacement
                
                // Ajouter un effet visuel permanent
                zombifiedPig.addPotionEffect(new PotionEffect(
                    PotionEffectType.GLOWING, 
                    Integer.MAX_VALUE, // Durée infinie
                    0, 
                    false, 
                    false
                ));
                
                // Effet de résistance (pour qu'il survive mieux)
                zombifiedPig.addPotionEffect(new PotionEffect(
                    PotionEffectType.DAMAGE_RESISTANCE, 
                    6000, // 5 minutes
                    0, 
                    false, 
                    false
                ));
                
                // Faire suivre le joueur
                startFollowingZombifiedPiglin(zombifiedPig, targetPlayer);
                
                // Particules permanentes
                startZombifiedPiglinParticles(zombifiedPig);
                
                // Message final
                targetPlayer.sendMessage("§aLe cochon zombifié vous suit !");
                targetPlayer.sendMessage("§7§o*Grognements zombifiés*");
            }
        }.runTaskLater(plugin, 20L); // 1 seconde
    }
    
    /**
     * Fait suivre le joueur par le zombified_piglin
     */
    private void startFollowingZombifiedPiglin(ZombifiedPiglin zombifiedPig, Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!zombifiedPig.isValid() || zombifiedPig.isDead() || !player.isOnline()) {
                    this.cancel();
                    return;
                }
                
                Location pigLoc = zombifiedPig.getLocation();
                Location playerLoc = player.getLocation();
                double distance = pigLoc.distance(playerLoc);
                
                // Téléportation si trop loin (évite qu'il se perde)
                if (distance > 25) {
                    Location safeLocation = findSafeLocationNearPlayer(player);
                    if (safeLocation != null) {
                        zombifiedPig.teleport(safeLocation);
                        player.playSound(playerLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.0f);
                        player.sendMessage("§eVotre cochon zombifié vous a retrouvé !");
                    }
                }
                // Déplacement normal vers le joueur
                else if (distance > 4) {
                    // Utiliser le pathfinder pour un déplacement naturel
                    zombifiedPig.getPathfinder().moveTo(playerLoc, 1.0); // Vitesse normale
                }
                // Si proche, s'arrêter et regarder le joueur
                else {
                    zombifiedPig.lookAt(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L); // Toutes les secondes
    }
    
    /**
     * Trouve un emplacement sûr près du joueur pour téléporter le mob
     */
    private Location findSafeLocationNearPlayer(Player player) {
        Location playerLoc = player.getLocation();
        World world = player.getWorld();
        
        // Chercher autour du joueur
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 2; y++) {
                    Location checkLoc = playerLoc.clone().add(x, y, z);
                    
                    // Vérifier si l'emplacement est sûr (pas solide et pas vide)
                    if (!checkLoc.getBlock().getType().isSolid() && 
                        !checkLoc.clone().add(0, 1, 0).getBlock().getType().isSolid() &&
                        checkLoc.getBlock().getType() != Material.AIR &&
                        checkLoc.clone().add(0, -1, 0).getBlock().getType().isSolid()) {
                        
                        return checkLoc.add(0.5, 0, 0.5);
                    }
                }
            }
        }
        return null;
    }
    
    /**
     * Particules permanentes autour du zombified_piglin
     */
    private void startZombifiedPiglinParticles(ZombifiedPiglin zombifiedPig) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (!zombifiedPig.isValid() || zombifiedPig.isDead()) {
                    this.cancel();
                    return;
                }
                
                Location pigLoc = zombifiedPig.getLocation();
                World world = pigLoc.getWorld();
                
                // Particules de fumée (effet zombifié)
                world.spawnParticle(Particle.SMOKE_NORMAL, 
                    pigLoc.add(0, 1, 0), 
                    1, 0.2, 0.2, 0.2, 0.01);
                
                // Occasionnellement, des particules d'âme
                if (Math.random() < 0.3) {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME, 
                        pigLoc, 1, 0.1, 0.1, 0.1, 0);
                }
                
                // Son occasionnel
                if (Math.random() < 0.05) {
                    world.playSound(pigLoc, Sound.ENTITY_ZOMBIFIED_PIGLIN_AMBIENT, 
                        0.5f, 0.8f + (float)Math.random() * 0.4f);
                }
            }
        }.runTaskTimer(plugin, 0L, 15L); // Toutes les 0.75 secondes
    }
}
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
        if (event.getAction() != Action.RIGHT_CLICK_AIR &&
                event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (!SoulItem.isSoulItem(item)) {
            return;
        }

        event.setCancelled(true);

        Location spawnLocation;

        if (event.getAction() == Action.RIGHT_CLICK_BLOCK) {
            spawnLocation = event.getClickedBlock().getLocation().add(0.5, 1, 0.5);
        } else {
            org.bukkit.util.RayTraceResult rayTrace = player.rayTraceBlocks(10);

            if (rayTrace != null && rayTrace.getHitBlock() != null) {
                spawnLocation = rayTrace.getHitBlock().getLocation().add(0.5, 1, 0.5);
            } else {
                spawnLocation = player.getEyeLocation().add(
                        player.getLocation().getDirection().multiply(3)
                );

                Location groundLocation = findGroundLocation(spawnLocation);
                if (groundLocation != null) {
                    spawnLocation = groundLocation;
                }

                player.sendMessage("§e💡 Le cochon apparaîtra devant vous !");
            }
        }

        // Vérifier que l'emplacement est sûr
        Location checkLoc = spawnLocation.clone();
        if (checkLoc.getBlock().getType().isSolid() ||
                checkLoc.add(0, 1, 0).getBlock().getType().isSolid()) {
            player.sendMessage("§c❌ L'emplacement n'est pas sûr pour la résurrection !");
            player.playSound(player.getLocation(), Sound.BLOCK_NOTE_BLOCK_BASS, 1.0f, 0.5f);
            return;
        }

        animateZombifiedResurrection(spawnLocation, player);

        if (item.getAmount() > 1) {
            item.setAmount(item.getAmount() - 1);
        } else {
            player.getInventory().setItemInMainHand(null);
        }

        player.sendMessage("§a§l✨ RÉSURRECTION ! §7Un cochon zombifié revient à la vie...");
    }

    private Location findGroundLocation(Location location) {
        World world = location.getWorld();
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();

        for (int i = y; i > world.getMinHeight(); i--) {
            Material blockType = world.getBlockAt(x, i, z).getType();
            Material aboveType = world.getBlockAt(x, i + 1, z).getType();

            if (blockType.isSolid() && !aboveType.isSolid()) {
                return new Location(world, x + 0.5, i + 1, z + 0.5);
            }
        }
        return null;
    }

    private void animateZombifiedResurrection(Location location, Player targetPlayer) {
        World world = location.getWorld();

        world.playSound(location, Sound.BLOCK_BELL_USE, 1.0f, 0.5f);
        world.playSound(location, Sound.ENTITY_ZOMBIFIED_PIGLIN_AMBIENT, 0.7f, 1.0f);

        for (int i = 0; i < 10; i++) {
            world.spawnParticle(Particle.SOUL,
                    location.getX(),
                    location.getY() + 0.5,
                    location.getZ(),
                    3, 0.2, 0.3, 0.2, 0.1);
        }

        for (int i = 0; i < 5; i++) {
            world.spawnParticle(Particle.PORTAL,
                    location.getX(),
                    location.getY() + 0.5,
                    location.getZ(),
                    2, 0.2, 0.3, 0.2, 0);
        }

        new BukkitRunnable() {
            @Override
            public void run() {
                // Effets sonores
                world.playSound(location, Sound.ENTITY_ZOMBIFIED_PIGLIN_ANGRY, 1.0f, 0.8f);
                world.playSound(location, Sound.ENTITY_ZOMBIE_VILLAGER_CURE, 0.8f, 1.5f);

                Entity undeadPig;

                try {
                    undeadPig = world.spawnEntity(location, EntityType.ZOMBIFIED_PIGLIN);
                } catch (IllegalArgumentException e) {
                    undeadPig = world.spawnEntity(location, EntityType.ZOMBIFIED_PIGLIN);
                }

                if (undeadPig instanceof Zombie) {
                    Zombie zombiePig = (Zombie) undeadPig;

                    zombiePig.setCustomName("§cCochon Zombifié");
                    zombiePig.setCustomNameVisible(true);
                    zombiePig.setGlowing(false);

                    zombiePig.setBaby(false);

                    try {
                        if (zombiePig instanceof PigZombie) {
                            PigZombie pigZombie = (PigZombie) zombiePig;
                            pigZombie.setAngry(false);
                        }
                    } catch (Exception e) {
                    }

                    EntityEquipment equipment = zombiePig.getEquipment();
                    if (equipment != null) {
                        equipment.clear();
                        equipment.setItemInMainHand(null);
                    }

                    zombiePig.setAI(true);

                    zombiePig.addPotionEffect(new PotionEffect(
                            PotionEffectType.GLOWING,
                            Integer.MAX_VALUE,
                            0,
                            false,
                            false
                    ));

                    startFollowingZombie(zombiePig, targetPlayer);

                    startZombieParticles(zombiePig);

                    targetPlayer.sendMessage("§aLe cochon zombifié vous suit !");
                    targetPlayer.sendMessage("§7§o*Grognements zombifiés*");
                } else {
                    undeadPig.setCustomName("§cCochon Zombifié");
                    undeadPig.setCustomNameVisible(true);

                    targetPlayer.sendMessage("§aLe cochon ressuscité vous suit !");
                }
            }
        }.runTaskLater(plugin, 20L);
    }

    private void startFollowingZombie(Zombie zombie, Player player) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (zombie == null || zombie.isDead() || !zombie.isValid() || !player.isOnline()) {
                    this.cancel();
                    return;
                }

                Location zombieLoc = zombie.getLocation();
                Location playerLoc = player.getLocation();
                double distance = zombieLoc.distance(playerLoc);

                if (distance > 25) {
                    Location safeLocation = findSafeLocationNearPlayer(player);
                    if (safeLocation != null) {
                        zombie.teleport(safeLocation);
                        player.playSound(playerLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 0.5f, 1.0f);
                        player.sendMessage("§eVotre cochon zombifié vous a retrouvé !");
                    }
                }
                else if (distance > 4) {
                    zombie.getPathfinder().moveTo(playerLoc, 1.0);
                }
                else {
                    zombie.lookAt(player);
                }
            }
        }.runTaskTimer(plugin, 0L, 20L);
    }

    private Location findSafeLocationNearPlayer(Player player) {
        Location playerLoc = player.getLocation();
        World world = player.getWorld();

        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 2; y++) {
                    Location checkLoc = playerLoc.clone().add(x, y, z);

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

    private void startZombieParticles(Zombie zombie) {
        new BukkitRunnable() {
            @Override
            public void run() {
                if (zombie == null || zombie.isDead() || !zombie.isValid()) {
                    this.cancel();
                    return;
                }

                Location zombieLoc = zombie.getLocation();
                World world = zombieLoc.getWorld();

                world.spawnParticle(Particle.SMOKE,
                        zombieLoc.add(0, 1, 0),
                        1, 0.2, 0.2, 0.2, 0.01);

                if (Math.random() < 0.3) {
                    world.spawnParticle(Particle.SOUL_FIRE_FLAME,
                            zombieLoc, 1, 0.1, 0.1, 0.1, 0);
                }

                if (Math.random() < 0.05) {
                    try {
                        world.playSound(zombieLoc, Sound.ENTITY_ZOMBIFIED_PIGLIN_AMBIENT,
                                0.5f, 0.8f + (float)Math.random() * 0.4f);
                    } catch (Exception e) {
                        world.playSound(zombieLoc, Sound.ENTITY_ZOMBIE_AMBIENT,
                                0.5f, 0.8f);
                    }
                }
            }
        }.runTaskTimer(plugin, 0L, 15L);
    }
}
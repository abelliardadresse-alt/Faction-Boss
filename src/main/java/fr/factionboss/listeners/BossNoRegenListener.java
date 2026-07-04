package fr.factionboss.listeners;

import fr.factionboss.managers.BossManager;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.Set;

/**
 * Empêche les boss de régénérer leur vie de QUELQUE manière que ce soit :
 *  - Régénération naturelle (faim, saturation)
 *  - Effets de potion (Regeneration, Absorption, Instant Health…)
 *  - Toute autre source (beacon, golden apple…)
 */
public class BossNoRegenListener implements Listener {

    /** Tous les effets qui accordent ou amplifient des soins */
    private static final Set<PotionEffectType> HEALING_EFFECTS = Set.of(
            PotionEffectType.REGENERATION,
            PotionEffectType.ABSORPTION,
            PotionEffectType.INSTANT_HEALTH,
            PotionEffectType.SATURATION,
            PotionEffectType.HEALTH_BOOST
    );

    private final BossManager bossManager;

    public BossNoRegenListener(BossManager bossManager) {
        this.bossManager = bossManager;
    }

    /**
     * Bloque tout gain de vie (naturel, potion splash, beacon, golden apple…)
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onRegainHealth(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!bossManager.isBoss(entity)) return;

        event.setCancelled(true);
    }

    /**
     * Bloque l'application d'effets de potion qui soignent ou boostent la vie.
     * Les effets offensifs (speed, force…) définis au spawn sont autorisés.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPotionEffect(EntityPotionEffectEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        if (!bossManager.isBoss(entity)) return;

        // On ne bloque que les effets liés aux soins
        if (event.getNewEffect() == null) return;
        if (!HEALING_EFFECTS.contains(event.getNewEffect().getType())) return;

        event.setCancelled(true);
    }
}

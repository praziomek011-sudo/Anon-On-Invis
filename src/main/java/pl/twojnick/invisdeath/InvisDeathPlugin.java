package pl.twojnick.invisdeath;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;

public class InvisDeathPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        // Rejestrujemy nasłuchiwacz zdarzeń
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("InvisDeath włączony!");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        // Sprawdzamy, kto ma aktywny efekt niewidzialności
        boolean victimIsInvisible = victim.hasPotionEffect(PotionEffectType.INVISIBILITY);
        boolean killerIsInvisible = killer != null && killer.hasPotionEffect(PotionEffectType.INVISIBILITY);

        // Jeśli nikt nie jest niewidzialny, nic nie zmieniamy
        if (!victimIsInvisible && !killerIsInvisible) {
            return;
        }

        // Pobieramy oryginalną wiadomość o śmierci jako czysty tekst
        Component originalComponent = event.deathMessage();
        if (originalComponent == null) {
            return;
        }
        String message = PlainTextComponentSerializer.plainText().serialize(originalComponent);

        // Podmieniamy nazwy w zależności od tego, kto był niewidzialny
        if (victimIsInvisible) {
            message = message.replace(victim.getName(), "???");
        }
        if (killerIsInvisible) {
            message = message.replace(killer.getName(), "???");
        }

        // Ustawiamy zmodyfikowaną wiadomość
        event.deathMessage(Component.text(message));
    }
}

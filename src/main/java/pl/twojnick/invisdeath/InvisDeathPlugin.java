package pl.twojnick.invisdeath;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class InvisDeathPlugin extends JavaPlugin implements Listener {

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("InvisDeath włączony! Efekt obfuskacji aktywny.");
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        boolean victimIsInvisible = victim.hasPotionEffect(PotionEffectType.INVISIBILITY);
        boolean killerIsInvisible = killer != null && killer.hasPotionEffect(PotionEffectType.INVISIBILITY);

        if (!victimIsInvisible && !killerIsInvisible) {
            return;
        }

        Component originalComponent = event.deathMessage();
        if (originalComponent == null) {
            return;
        }

        // Zachowujemy oryginalny styl (kolor, pogrubienie itp.)
        Style originalStyle = originalComponent.style();

        // Pobieramy czysty tekst wiadomości
        String message = PlainTextComponentSerializer.plainText().serialize(originalComponent);

        // Lista nazw do ukrycia
        List<String> namesToHide = new ArrayList<>();
        if (victimIsInvisible) {
            namesToHide.add(victim.getName());
        }
        if (killerIsInvisible) {
            namesToHide.add(killer.getName());
        }

        // Budujemy nową wiadomość z obfuskacyjnymi znaczkami
        Component newMessage = createObfuscatedMessage(message, namesToHide, originalStyle);
        event.deathMessage(newMessage);
    }

    /**
     * Zamienia podane nazwy na obfuskacyjne komponenty (migające znaczki).
     */
    private Component createObfuscatedMessage(String message, List<String> namesToHide, Style originalStyle) {
        String token = "%%INVIS%%";
        for (String name : namesToHide) {
            message = message.replace(name, token);
        }

        String[] parts = message.split(Pattern.quote(token), -1);
        Component result = Component.empty();

        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                // Wstawiamy obfuskacyjny placeholder – to daje efekt ciągle zmieniających się znaków
                result = result.append(
                        Component.text("???")
                                .decorate(TextDecoration.OBFUSCATED)
                                .style(originalStyle)
                );
            }
            if (!parts[i].isEmpty()) {
                result = result.append(Component.text(parts[i]).style(originalStyle));
            }
        }
        return result;
    }
}

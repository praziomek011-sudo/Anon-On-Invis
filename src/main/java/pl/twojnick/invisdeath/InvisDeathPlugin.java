package pl.twojnick.invisdeath;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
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

        String originalMessage = event.getDeathMessage();
        if (originalMessage == null) {
            return;
        }

        List<String> namesToHide = new ArrayList<>();
        if (victimIsInvisible) {
            namesToHide.add(victim.getName());
        }
        if (killerIsInvisible) {
            namesToHide.add(killer.getName());
        }

        Component newComponent = createObfuscatedComponent(originalMessage, namesToHide);
        String newMessage = LegacyComponentSerializer.legacySection().serialize(newComponent);
        event.setDeathMessage(newMessage);
    }

    private Component createObfuscatedComponent(String message, List<String> namesToHide) {
        String token = "%%INVIS%%";
        for (String name : namesToHide) {
            message = message.replace(name, token);
        }

        String[] parts = message.split(Pattern.quote(token), -1);
        Component result = Component.empty();

        for (int i = 0; i < parts.length; i++) {
            if (i > 0) {
                result = result.append(
                        Component.text("???")
                                .decorate(TextDecoration.OBFUSCATED)
                );
            }
            if (!parts[i].isEmpty()) {
                result = result.append(Component.text(parts[i]));
            }
        }
        return result;
    }
}

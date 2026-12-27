package pi6.f1xal.ru;

import com.destroystokyo.paper.event.player.PlayerAdvancementCriterionGrantEvent;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;

 
                             
  
                                                                        
                                                                         
                      
 
public final class QuestListener implements Listener {

    private final PiQuest plugin;

    public QuestListener(PiQuest plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onAdvancementDone(PlayerAdvancementDoneEvent event) {
        Advancement advancement = event.getAdvancement();
        if (advancement == null) {
            return;
        }
        Player player = event.getPlayer();

        PiQuest.QuestResult result = plugin.grant(
                player.getUniqueId(), player.getName(), advancement, false);

        switch (result.status()) {
            case GRANTED -> {
                plugin.announce(player, result);
                
                plugin.bridge().refresh(player);
            }
            case DUPLICATE, SKIPPED, UNAVAILABLE -> {
                
            }
        }
    }

                                                                                
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCriterionGranted(PlayerAdvancementCriterionGrantEvent event) {
        if (!plugin.isGrantOnCriterion()) {
            return;
        }
        Advancement advancement = event.getAdvancement();
        if (advancement == null) {
            return;
        }
        Player player = event.getPlayer();

        PiQuest.QuestResult result = plugin.grant(
                player.getUniqueId(), player.getName(), advancement, false);

        if (result.status() == PiQuest.QuestResult.Status.GRANTED) {
            plugin.announce(player, result);
            plugin.bridge().refresh(player);
        }
    }
}

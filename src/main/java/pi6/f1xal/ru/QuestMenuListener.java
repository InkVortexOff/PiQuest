package pi6.f1xal.ru;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

                                                
public final class QuestMenuListener implements Listener {

    private final PiQuest plugin;

    public QuestMenuListener(PiQuest plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getInventory().getHolder() instanceof QuestMenu menu)) {
            return;
        }
        event.setCancelled(true);
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }
        int slot = event.getRawSlot();
        if (slot == QuestMenu.SLOT_CLOSE) {
            player.closeInventory();
            return;
        }
        if (slot == QuestMenu.SLOT_PREV && menu.page() > 1) {
            player.openInventory(QuestMenu.open(plugin, player, menu.page() - 1).getInventory());
            return;
        }
        if (slot == QuestMenu.SLOT_NEXT && menu.page() < menu.pages()) {
            player.openInventory(QuestMenu.open(plugin, player, menu.page() + 1).getInventory());
        }
    }

    @EventHandler(priority = EventPriority.HIGH)
    public void onDrag(InventoryDragEvent event) {
        if (event.getInventory().getHolder() instanceof QuestMenu) {
            event.setCancelled(true);
        }
    }
}

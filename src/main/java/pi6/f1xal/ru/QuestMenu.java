package pi6.f1xal.ru;

import io.papermc.paper.advancement.AdvancementDisplay;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

                                                         
public final class QuestMenu implements InventoryHolder {

    public static final int SIZE = 54;
    public static final int PAGE_SIZE = 45;

    public static final int SLOT_PREV = 45;
    public static final int SLOT_CLOSE = 49;
    public static final int SLOT_NEXT = 53;

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private final PiQuest plugin;
    private final Player player;
    private final List<Advancement> items;
    private final int page;
    private final int pages;
    private final Inventory inventory;

    private QuestMenu(PiQuest plugin, Player player, List<Advancement> items, int page) {
        this.plugin = plugin;
        this.player = player;
        this.items = items;
        this.pages = Math.max(1, (items.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        this.page = Math.max(1, Math.min(page, pages));
        this.inventory = Bukkit.createInventory(this, SIZE,
                plugin.color("&8Достижения &7" + this.page + "/" + pages));
        build();
    }

    public static QuestMenu open(PiQuest plugin, Player player) {
        return open(plugin, player, 1);
    }

    public static QuestMenu open(PiQuest plugin, Player player, int page) {
        return new QuestMenu(plugin, player, collect(plugin, player), page);
    }

    private static List<Advancement> collect(PiQuest plugin, Player player) {
        List<Advancement> list = new ArrayList<>();
        for (Advancement advancement : plugin.advancements().values()) {
            AdvancementDisplay display = advancement.getDisplay();
            if (display == null) {
                continue;
            }
            if (!plugin.isAllowed(advancement)) {
                continue;
            }
            list.add(advancement);
        }
        list.sort(Comparator
                .comparing((Advancement advancement) -> plugin.progress().isGranted(
                        player.getUniqueId(), advancement.getKey().toString()))
                .thenComparing(advancement -> plugin.title(advancement), String.CASE_INSENSITIVE_ORDER));
        return list;
    }

    private void build() {
        inventory.clear();
        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(items.size(), from + PAGE_SIZE);

        for (int index = from; index < to; index++) {
            inventory.setItem(index - from, icon(items.get(index)));
        }

        if (page > 1) {
            inventory.setItem(SLOT_PREV, button(Material.ARROW, "&eНазад",
                    List.of("&7Страница &f" + (page - 1))));
        }
        if (page < pages) {
            inventory.setItem(SLOT_NEXT, button(Material.ARROW, "&eВперёд",
                    List.of("&7Страница &f" + (page + 1))));
        }
        inventory.setItem(SLOT_CLOSE, button(Material.BARRIER, "&cЗакрыть",
                List.of("&7Всего достижений: &f" + items.size())));
    }

    private ItemStack icon(Advancement advancement) {
        AdvancementDisplay display = advancement.getDisplay();
        ItemStack stack = display != null && display.icon() != null
                ? display.icon().clone()
                : new ItemStack(Material.BOOK);
        ItemMeta meta = stack.getItemMeta();
        if (meta == null) {
            return stack;
        }

        String key = advancement.getKey().toString();
        boolean done = plugin.progress().isGranted(player.getUniqueId(), key);

        meta.displayName(plugin.color((done ? "&a" : "&7") + plugin.title(advancement)));

        List<Component> lore = new ArrayList<>();
        String description = display != null && display.description() != null
                ? PLAIN.serialize(display.description()).trim()
                : "";
        if (!description.isEmpty()) {
            for (String line : wrap(description, 38)) {
                lore.add(plugin.color("&7" + line));
            }
            lore.add(Component.empty());
        }
        lore.add(plugin.color("&8Ключ: &7" + key));
        lore.add(plugin.color(done ? "&a[+] Выполнено" : "&c[-] Не выполнено"));
        lore.add(plugin.color("&7Награда: &e+" + plugin.amountPerQuest() + " кредита"));
        meta.lore(lore);

        stack.setItemMeta(meta);
        return stack;
    }

    private ItemStack button(Material material, String name, List<String> lore) {
        ItemStack stack = new ItemStack(material);
        ItemMeta meta = stack.getItemMeta();
        if (meta != null) {
            meta.displayName(plugin.color(name));
            List<Component> lines = new ArrayList<>();
            for (String line : lore) {
                lines.add(plugin.color(line));
            }
            meta.lore(lines);
            stack.setItemMeta(meta);
        }
        return stack;
    }

    private static List<String> wrap(String text, int width) {
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        for (String word : text.split("\\s+")) {
            if (current.length() > 0 && current.length() + 1 + word.length() > width) {
                lines.add(current.toString());
                current.setLength(0);
            }
            if (current.length() > 0) {
                current.append(' ');
            }
            current.append(word);
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return lines;
    }

    public int page() {
        return page;
    }

    public int pages() {
        return pages;
    }

    @Override
    public Inventory getInventory() {
        return inventory;
    }
}

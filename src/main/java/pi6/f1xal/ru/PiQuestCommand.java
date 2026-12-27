package pi6.f1xal.ru;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.advancement.Advancement;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

                                                                           
public final class PiQuestCommand implements CommandExecutor, TabCompleter {

    private static final List<String> SUBS = List.of("help", "status", "list", "menu", "add", "reset", "reload");
    private static final int LIST_LIMIT = 30;

    private final PiQuest plugin;

    public PiQuestCommand(PiQuest plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            if (sender instanceof Player player && player.hasPermission("piquest.use")) {
                status(sender, player.getName());
            } else {
                help(sender);
            }
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "help", "?" -> help(sender);
            case "status" -> status(sender, args.length > 1 ? args[1] : null);
            case "list" -> list(sender, args.length > 1 ? args[1] : null);
            case "menu", "gui" -> menu(sender);
            case "add" -> add(sender, args);
            case "reset" -> reset(sender, args);
            case "reload" -> reload(sender);
            default -> plugin.message(sender, "messages.usage");
        }
        return true;
    }

    private void help(CommandSender sender) {
        plugin.messageList(sender, "messages.help");
    }

                                                
    private void status(CommandSender sender, String targetName) {
        if (!sender.hasPermission("piquest.use")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        if (targetName == null) {
            if (!(sender instanceof Player player)) {
                plugin.message(sender, "messages.usage");
                return;
            }
            plugin.message(sender, "messages.status-self",
                    "{count}", String.valueOf(plugin.progress().count(player.getUniqueId())),
                    "{credit}", credit(player.getUniqueId()));
            return;
        }

        Target target = resolve(targetName);
        if (target == null) {
            plugin.message(sender, "messages.unknown-player");
            return;
        }
        plugin.message(sender, "messages.status-other",
                "{player}", target.name(),
                "{count}", String.valueOf(plugin.progress().count(target.uuid())),
                "{credit}", credit(target.uuid()));
    }

                                                
    private void list(CommandSender sender, String targetName) {
        if (!sender.hasPermission("piquest.use")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        String name = targetName;
        UUID uuid;
        if (name == null) {
            if (!(sender instanceof Player player)) {
                plugin.message(sender, "messages.usage");
                return;
            }
            uuid = player.getUniqueId();
            name = player.getName();
        } else {
            Target target = resolve(name);
            if (target == null) {
                plugin.message(sender, "messages.unknown-player");
                return;
            }
            uuid = target.uuid();
            name = target.name();
        }

        List<String> quests = plugin.progress().quests(uuid);
        plugin.message(sender, "messages.list-header",
                "{player}", name,
                "{count}", String.valueOf(quests.size()));
        if (quests.isEmpty()) {
            plugin.message(sender, "messages.list-empty");
            return;
        }
        for (String key : quests.subList(0, Math.min(LIST_LIMIT, quests.size()))) {
            plugin.message(sender, "messages.list-entry",
                    "{key}", key,
                    "{quest}", questTitle(key));
        }
        if (quests.size() > LIST_LIMIT) {
            plugin.message(sender, "messages.list-limit",
                    "{rest}", String.valueOf(quests.size() - LIST_LIMIT),
                    "{limit}", String.valueOf(LIST_LIMIT));
        }
    }

                                                          
    private void menu(CommandSender sender) {
        if (!sender.hasPermission("piquest.use")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        if (!(sender instanceof Player player)) {
            plugin.message(sender, "messages.players-only");
            return;
        }
        player.openInventory(QuestMenu.open(plugin, player).getInventory());
    }

                                                       
    private void add(CommandSender sender, String[] args) {
        if (!sender.hasPermission("piquest.grant")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        if (args.length != 3) {
            plugin.message(sender, "messages.usage");
            return;
        }
        Target target = resolve(args[1]);
        if (target == null) {
            plugin.message(sender, "messages.unknown-player");
            return;
        }
        Advancement advancement = plugin.findAdvancement(args[2]);
        if (advancement == null) {
            plugin.message(sender, "messages.unknown-quest", "{quest}", args[2]);
            return;
        }

        PiQuest.QuestResult result = plugin.grant(target.uuid(), target.name(), advancement, true);
        switch (result.status()) {
            case GRANTED -> plugin.message(sender, "messages.added",
                    "{quest}", result.title(),
                    "{key}", result.key(),
                    "{player}", target.name(),
                    "{credit}", String.valueOf(result.credit()));
            case DUPLICATE -> plugin.message(sender, "messages.already", "{quest}", result.title());
            case SKIPPED -> plugin.message(sender, "messages.filtered-quest", "{quest}", result.title());
            case UNAVAILABLE -> plugin.message(sender, "messages.no-credit-plugin");
        }

        Player online = Bukkit.getPlayer(target.uuid());
        if (online != null) {
            plugin.bridge().refresh(online);
        }
    }

                                                      
    private void reset(CommandSender sender, String[] args) {
        if (!sender.hasPermission("piquest.admin")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        if (args.length != 2) {
            plugin.message(sender, "messages.usage");
            return;
        }
        Target target = resolve(args[1]);
        if (target == null) {
            plugin.message(sender, "messages.unknown-player");
            return;
        }
        int removed = plugin.progress().reset(target.uuid());
        plugin.message(sender, "messages.reset-done",
                "{player}", target.name(),
                "{count}", String.valueOf(removed));
    }

    private void reload(CommandSender sender) {
        if (!sender.hasPermission("piquest.admin")) {
            plugin.message(sender, "messages.no-permission");
            return;
        }
        plugin.reloadSettings();
        plugin.bridge().setTargetName(plugin.getConfig().getString("socialcredit.plugin", "PiSocialCredit"));
        plugin.message(sender, "messages.reloaded");
    }

    
    
    

    private String credit(UUID uuid) {
        Integer credit = plugin.bridge().getCredit(uuid);
        return credit == null ? "?" : String.valueOf(credit);
    }

                                                   
    private String questTitle(String key) {
        Advancement advancement = plugin.findAdvancement(key);
        return advancement == null ? key : plugin.title(advancement);
    }

    private Target resolve(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) {
            return new Target(online.getUniqueId(), online.getName());
        }
        UUID stored = plugin.bridge().findByName(name);
        if (stored != null) {
            String resolved = Bukkit.getOfflinePlayer(stored).getName();
            return new Target(stored, resolved != null ? resolved : name);
        }
        OfflinePlayer offline = Bukkit.getOfflinePlayer(name);
        if (offline.hasPlayedBefore() || offline.isOnline()) {
            String resolved = offline.getName();
            return new Target(offline.getUniqueId(), resolved != null ? resolved : name);
        }
        return null;
    }

    private record Target(UUID uuid, String name) {
    }

    
    
    

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(SUBS, args[0]);
        }

        String sub = args[0].toLowerCase(Locale.ROOT);
        boolean needsPlayer = sub.equals("list") || sub.equals("add") || sub.equals("reset");
        if (!needsPlayer) {
            return List.of();
        }
        boolean perm = sub.equals("list") ? sender.hasPermission("piquest.use")
                : sub.equals("add") ? sender.hasPermission("piquest.grant")
                : sender.hasPermission("piquest.admin");
        if (!perm) {
            return List.of();
        }
        if (args.length == 2) {
            return filter(playerNames(), args[1]);
        }
        if (args.length == 3 && sub.equals("add")) {
            return filter(new ArrayList<>(plugin.advancements().keySet()), args[2]);
        }
        return List.of();
    }

    private List<String> playerNames() {
        List<String> names = new ArrayList<>(plugin.bridge().names());
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!names.contains(player.getName())) {
                names.add(player.getName());
            }
        }
        return names;
    }

    private List<String> filter(List<String> input, String token) {
        String lower = token.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String value : input) {
            if (value.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(value);
            }
        }
        result.sort(String::compareToIgnoreCase);
        int limit = 100;
        return result.size() > limit ? result.subList(0, limit) : result;
    }
}

package pi6.f1xal.ru;

import io.papermc.paper.advancement.AdvancementDisplay;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.Sound;
import org.bukkit.advancement.Advancement;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

 
                                                                        
  
                                                              
                                                                
 
public final class PiQuest extends JavaPlugin {

    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.legacyAmpersand();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private ProgressStorage progress;
    private SocialCreditBridge bridge;

    private int amountPerQuest = 1;
    private boolean oneTime = true;
    private boolean ignoreRoots = true;
    private boolean ignoreHidden = true;
    private boolean grantOnCriterion = false;
    private boolean autosave = true;

    private boolean announceChat = true;
    private boolean announceBroadcast = false;
    private boolean announceActionBar = false;
    private Sound announceSound;

    private String creditPluginName = "PiSocialCredit";
    private boolean ignoreRecipes = true;
    private List<Pattern> excluded = List.of();
    private List<Pattern> included = List.of();

                                                                     
    private final Map<String, Advancement> advancementCache = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadSettings();
        progress = new ProgressStorage(this);
        bridge = new SocialCreditBridge(this);
        bridge.setTargetName(creditPluginName);

        PluginCommand command = getCommand("piq");
        if (command != null) {
            PiQuestCommand handler = new PiQuestCommand(this);
            command.setExecutor(handler);
            command.setTabCompleter(handler);
        } else {
            getLogger().warning("Команда piq не описана в plugin.yml.");
        }

        getServer().getPluginManager().registerEvents(new QuestListener(this), this);
        getServer().getPluginManager().registerEvents(new QuestMenuListener(this), this);

        getLogger().info("Бонус: +" + amountPerQuest + " кредита за достижение"
                + (bridge.isAvailable() ? "." : " (плагин '" + bridge.targetName() + "' недоступен!)"));
        pi6.f1xal.lib.Startup.printManaged(this, "PiQuest", new String[]{});
    }

    @Override
    public void onDisable() {
        getServer().getScheduler().cancelTasks(this);
        if (progress != null) {
            progress.save();
        }
        pi6.f1xal.lib.Startup.printDisable("PiQuest");
    }

                                                            
    public void reloadSettings() {
        reloadConfig();

        amountPerQuest = getConfig().getInt("settings.amount-per-quest", 1);
        oneTime = getConfig().getBoolean("settings.one-time", true);
        ignoreRoots = getConfig().getBoolean("settings.ignore-roots", true);
        ignoreHidden = getConfig().getBoolean("settings.ignore-hidden", true);
        grantOnCriterion = getConfig().getBoolean("settings.grant-on-criterion", false);
        autosave = getConfig().getBoolean("settings.autosave", true);

        announceChat = getConfig().getBoolean("announce.chat", true);
        announceBroadcast = getConfig().getBoolean("announce.broadcast", false);
        announceActionBar = getConfig().getBoolean("announce.actionbar", false);
        announceSound = resolveSound(getConfig().getString("announce.sound", ""));

        creditPluginName = getConfig().getString("socialcredit.plugin", "PiSocialCredit");
        ignoreRecipes = getConfig().getBoolean("filters.ignore-recipes", true);
        excluded = compilePatterns(getConfig().getStringList("filters.excluded"));
        included = compilePatterns(getConfig().getStringList("filters.included"));

        advancementCache.clear();
        progressLoad();
    }

    private void progressLoad() {
        if (progress != null) {
            progress.load();
        }
    }

    
    
    

     
                                      
      
                                                                               
     
    public QuestResult grant(UUID uuid, String name, Advancement advancement, boolean manual) {
        String key = advancement.getKey().toString();
        String title = title(advancement);
        boolean already = oneTime && progress.isGranted(uuid, key);

        if (already && !manual) {
            return new QuestResult(QuestResult.Status.DUPLICATE, key, title, 0, creditOf(uuid), progress.count(uuid));
        }
        if (!isAllowed(advancement)) {
            return new QuestResult(QuestResult.Status.SKIPPED, key, title, 0, creditOf(uuid), progress.count(uuid));
        }
        if (amountPerQuest == 0) {
            return new QuestResult(QuestResult.Status.SKIPPED, key, title, 0, creditOf(uuid), progress.count(uuid));
        }

        if (!bridge.addCredit(uuid, name, amountPerQuest)) {
            return new QuestResult(QuestResult.Status.UNAVAILABLE, key, title, amountPerQuest, creditOf(uuid),
                    progress.count(uuid));
        }

        
        
        progress.markGranted(uuid, key, autosave);

        return new QuestResult(QuestResult.Status.GRANTED, key, title, amountPerQuest, creditOf(uuid),
                progress.count(uuid));
    }

    private int creditOf(UUID uuid) {
        Integer credit = bridge.getCredit(uuid);
        return credit == null ? 0 : credit;
    }

                                                              
    public boolean isAllowed(Advancement advancement) {
        NamespacedKey key = advancement.getKey();
        String id = key.toString();

        if (ignoreRoots && key.getKey().endsWith("/root")) {
            return false;
        }
        
        
        if (ignoreRecipes && key.getKey().startsWith("recipes/")) {
            return false;
        }
        if (ignoreHidden) {
            AdvancementDisplay display = advancement.getDisplay();
            if (display != null && display.isHidden()) {
                return false;
            }
        }
        if (!included.isEmpty() && !matchesAny(included, id)) {
            return false;
        }
        return !matchesAny(excluded, id);
    }

    
    
    

                                                          
    public void announce(Player player, QuestResult result) {
        String quest = result.title();
        String credit = String.valueOf(result.credit());
        String amount = String.valueOf(result.amount());
        String playerName = player.getName();

        if (announceChat) {
            message(player, "messages.quest-complete",
                    "{player}", playerName,
                    "{quest}", quest,
                    "{key}", result.key(),
                    "{amount}", amount,
                    "{credit}", credit,
                    "{total}", String.valueOf(result.total()));
        }
        if (announceBroadcast) {
            for (Player other : Bukkit.getOnlinePlayers()) {
                if (other.equals(player)) {
                    continue;
                }
                message(other, "messages.quest-broadcast",
                        "{player}", playerName,
                        "{quest}", quest,
                        "{key}", result.key(),
                        "{amount}", amount,
                        "{credit}", credit);
            }
        }
        if (announceActionBar) {
            player.sendActionBar(color(replace(getConfig().getString("messages.quest-actionbar", ""),
                    "{quest}", quest,
                    "{key}", result.key(),
                    "{amount}", amount,
                    "{credit}", credit)));
        }
        if (announceSound != null) {
            player.playSound(player.getLocation(), announceSound, 1.0f, 1.0f);
        }
    }

                                                                        
    public void actionBar(Player player, String path, String... replacements) {
        player.sendActionBar(color(replace(getConfig().getString(path, ""), replacements)));
    }

    public void message(CommandSender sender, String path, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "");
        sender.sendMessage(color(prefix + replace(getConfig().getString(path, ""), replacements)));
    }

                                                         
    public void messageList(CommandSender sender, String path, String... replacements) {
        String prefix = getConfig().getString("messages.prefix", "");
        for (String line : getConfig().getStringList(path)) {
            sender.sendMessage(color(prefix + replace(line, replacements)));
        }
    }

    public Component color(String input) {
        return LEGACY.deserialize(input == null ? "" : input);
    }

    public String replace(String input, String... replacements) {
        if (input == null || replacements == null) {
            return input == null ? "" : input;
        }
        String result = input;
        for (int i = 0; i + 1 < replacements.length; i += 2) {
            result = result.replace(replacements[i], replacements[i + 1]);
        }
        return result;
    }

                                                      
    public String title(Advancement advancement) {
        AdvancementDisplay display = advancement.getDisplay();
        if (display != null && display.title() != null) {
            String title = PLAIN.serialize(display.title()).trim();
            if (!title.isEmpty()) {
                return title;
            }
        }
        if (advancement.displayName() != null) {
            String name = PLAIN.serialize(advancement.displayName()).trim();
            if (!name.isEmpty()) {
                return name;
            }
        }
        return advancement.getKey().toString();
    }

    
    
    

                                                          
    public Map<String, Advancement> advancements() {
        if (advancementCache.isEmpty()) {
            Iterator<Advancement> iterator = Bukkit.advancementIterator();
            while (iterator.hasNext()) {
                Advancement advancement = iterator.next();
                advancementCache.put(advancement.getKey().toString(), advancement);
            }
        }
        return advancementCache;
    }

                                                                         
    public Advancement findAdvancement(String input) {
        if (input == null || input.isBlank()) {
            return null;
        }
        String normalized = input.trim().toLowerCase(Locale.ROOT);
        Advancement cached = advancements().get(normalized);
        if (cached != null) {
            return cached;
        }
        NamespacedKey key = normalized.contains(":")
                ? NamespacedKey.fromString(normalized)
                : NamespacedKey.minecraft(normalized);
        if (key == null) {
            return null;
        }
        return advancements().get(key.toString());
    }

    
    
    

    public ProgressStorage progress() {
        return progress;
    }

    public SocialCreditBridge bridge() {
        return bridge;
    }

    public boolean isGrantOnCriterion() {
        return grantOnCriterion;
    }

                                                            
    public int amountPerQuest() {
        return amountPerQuest;
    }

    public boolean isDebug() {
        return getConfig().getBoolean("debug", false);
    }

    
    
    

                                                        
    private static List<Pattern> compilePatterns(List<String> raw) {
        List<Pattern> patterns = new ArrayList<>();
        if (raw == null) {
            return patterns;
        }
        for (String entry : raw) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            StringBuilder regex = new StringBuilder("^");
            for (char symbol : entry.trim().toLowerCase(Locale.ROOT).toCharArray()) {
                if (symbol == '*') {
                    regex.append(".*");
                } else {
                    regex.append(Pattern.quote(String.valueOf(symbol)));
                }
            }
            patterns.add(Pattern.compile(regex.append('$').toString()));
        }
        return patterns;
    }

    private static boolean matchesAny(List<Pattern> patterns, String key) {
        String lower = key.toLowerCase(Locale.ROOT);
        for (Pattern pattern : patterns) {
            if (pattern.matcher(lower).matches()) {
                return true;
            }
        }
        return false;
    }

     
                                                                    
                                                             
                                                                 
     
    private static Sound resolveSound(String name) {
        if (name == null || name.isBlank()) {
            return null;
        }
        String trimmed = name.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.equals("none") || lower.equals("off") || lower.equals("false")) {
            return null;
        }
        String key = lower.contains(".") ? lower : lower.replace('_', '.');
        try {
            return Registry.SOUNDS.get(NamespacedKey.minecraft(key));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

                                                 
    public record QuestResult(Status status, String key, String title, int amount, int credit, int total) {

        public enum Status {
                               
            GRANTED,
                                   
            DUPLICATE,
                                                
            SKIPPED,
                                         
            UNAVAILABLE
        }
    }
}

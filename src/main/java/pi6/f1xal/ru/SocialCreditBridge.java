package pi6.f1xal.ru;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import pi6.f1xal.ru.PiSocialCredit;
import pi6.f1xal.ru.CreditStorage;

 
                                                            
  
                                                           
                                                            
                                                                                
  
                                                                   
                                                
 
public final class SocialCreditBridge {

    private final PiQuest plugin;

    private String targetName = "PiSocialCredit";

    private PiSocialCredit creditPlugin;

    private boolean warnedMissing;
    private boolean warnedIncompatible;

    public SocialCreditBridge(PiQuest plugin) {
        this.plugin = plugin;
    }

    public String targetName() {
        return targetName;
    }

    public void setTargetName(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        this.targetName = name.trim();
        reset();
    }

                                                                           
    public void reset() {
        creditPlugin = null;
    }

    public boolean isAvailable() {
        return resolve() != null;
    }

                                                             
    public boolean addCredit(UUID uuid, String name, int amount) {
        PiSocialCredit p = resolve();
        if (p == null) {
            return false;
        }
        try {
            p.storage().addCredit(uuid, name, amount);
            return true;
        } catch (Throwable throwable) {
            reportFailure("addCredit", throwable);
            return false;
        }
    }

                                                               
    public Integer getCredit(UUID uuid) {
        PiSocialCredit p = resolve();
        if (p == null) {
            return null;
        }
        try {
            return p.storage().getCredit(uuid);
        } catch (Throwable throwable) {
            reportFailure("getCredit", throwable);
            return null;
        }
    }

                                                     
    public UUID findByName(String name) {
        PiSocialCredit p = resolve();
        if (p == null) {
            return null;
        }
        try {
            return p.storage().findByName(name);
        } catch (Throwable throwable) {
            reportFailure("findByName", throwable);
            return null;
        }
    }

                                                 
    public List<String> names() {
        PiSocialCredit p = resolve();
        if (p == null) {
            return Collections.emptyList();
        }
        try {
            return p.storage().names();
        } catch (Throwable throwable) {
            reportFailure("names", throwable);
            return Collections.emptyList();
        }
    }

                                                                    
    public void refresh(Player player) {
        PiSocialCredit p = resolve();
        if (p == null) {
            return;
        }
        try {
            p.ensurePlayer(player);
            p.updateEffects(player);
            p.updateTab(player);
        } catch (Throwable throwable) {
            reportFailure("refresh", throwable);
        }
    }

     
                                                    
                                                                                
     
    private synchronized PiSocialCredit resolve() {
        if (creditPlugin != null && creditPlugin.isEnabled()) {
            return creditPlugin;
        }

        Plugin found = Bukkit.getPluginManager().getPlugin(targetName);
        if (found == null || !found.isEnabled()) {
            if (creditPlugin != null) {
                reset();
            }
            if (!warnedMissing) {
                warnedMissing = true;
                plugin.getLogger().warning("Плагин репутации '" + targetName
                        + "' не найден или выключен — начисление отключено. Проверь socialcredit.plugin в config.yml.");
            }
            return null;
        }

        if (!(found instanceof PiSocialCredit psc)) {
            reset();
            if (!warnedIncompatible) {
                warnedIncompatible = true;
                plugin.getLogger().warning("Плагин '" + targetName
                        + "' не является PiSocialCredit, начисление отключено.");
            }
            return null;
        }

        creditPlugin = psc;
        if (warnedMissing || warnedIncompatible) {
            plugin.getLogger().info("Связь с плагином '" + targetName + "' восстановлена.");
            warnedMissing = false;
            warnedIncompatible = false;
        }
        return psc;
    }

    private void reportFailure(String method, Throwable throwable) {
        Throwable cause = throwable.getCause() != null ? throwable.getCause() : throwable;
        plugin.getLogger().warning("PiSocialCredit#" + method + " не удался: " + cause);
        if (plugin.isDebug()) {
            cause.printStackTrace();
        }
        reset();
    }
}
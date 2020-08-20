package github.notjacobdev.conf;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;

import static github.notjacobdev.conf.Util.cset;

public class BConfig {

    public enum Node {
        ENABLED,
        PREFIX,
        DEBUG
    }

    private static final String path = "plugins/Empyre/config.yml";
    public File file;
    private YamlConfiguration yml;
    {
        Util.getThread().execute(() -> {
            file = new File(path);
            yml = YamlConfiguration.loadConfiguration(file);
            cset(yml, "ENABLED", "true");
            cset(yml, "DEBUG", "false");
            cset(yml, "PREFIX", "&8[&cBarrier&fBlocker&8]&r ");
            try {
                yml.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    public void set(Node n, Object toSet) {
        Util.getThread().execute(() -> {
            yml.set(n.toString(), String.valueOf(toSet));
            try {
                yml.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
    public String get(Node n) {
        return yml.getString(n.toString());
    }
    public void reload() {
        Util.getThread().execute(() -> {
            yml = YamlConfiguration.loadConfiguration(file);
        });
    }

}

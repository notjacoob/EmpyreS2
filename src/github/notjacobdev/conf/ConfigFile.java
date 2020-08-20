package github.notjacobdev.conf;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

public class ConfigFile {
    public static final ExecutorService thread = Executors.newSingleThreadExecutor();
    public static final String path = "plugins/Empyre";
    private final File file;
    private YamlConfiguration conf;
    public ConfigFile(String name, Consumer<ConfigFile> postAction) {
        file = new File(path + name + ".yml");
        thread.execute(() -> {
            if (!file.exists()) {
                try {
                    file.createNewFile();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            conf = YamlConfiguration.loadConfiguration(file);
            if (postAction != null) {
                postAction.accept(this);
            }
        });
    }
    public YamlConfiguration getConfig() {
        return conf;
    }
    public File getFile() {
        return file;
    }
    public void safeSet(String path, Object toSet) {
        if (!conf.isSet(path)) {
            conf.set(path, toSet);
        }
    }
    public void saveAsync() {
        thread.execute(() -> {
            try {
                conf.save(file);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}

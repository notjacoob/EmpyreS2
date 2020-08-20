package github.notjacobdev.conf.sequel;

import github.notjacobdev.conf.BConfig;
import github.notjacobdev.conf.ConfigFile;
import github.notjacobdev.conf.Util;
import github.notjacobdev.main.Empyre;
import org.bukkit.Location;

import java.io.File;
import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Level;

public class Database {
    private static final ExecutorService thread = Executors.newSingleThreadExecutor();
    private static Database instance;
    public static Database get() {
        return instance;
    }
    private Connection con;
    private final File file = new File(ConfigFile.path + "/database-h2.mv.db");
    {
        makeConnection();
    }
    private void makeConnection() {
        try {
            Class.forName("org.h2.Driver");
            if (!file.exists()) {
                file.createNewFile();
            }
            con = DriverManager.getConnection("jdbc:h2:" + file.getPath(), "EmpyrePlugin", "");
            PreparedStatement st = con.prepareStatement("CREATE TABLE IF NOT EXISTS Empyre_DeathLog (name TEXT NOT NULL, uuid TEXT NOT NULL, when TEXT NOT NULL, where TEXT NOT NULL, dmsg TEXT NOT NULL);");
        } catch(IOException | ClassNotFoundException | SQLException e) {
            if (e instanceof IOException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Could not create database file!");
            } else if (e instanceof ClassNotFoundException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Could not find H2 library!");
            } else if (e instanceof SQLException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Error connecting to database!");
            }
            if (Empyre.getPluginConfig().get(BConfig.Node.DEBUG).equalsIgnoreCase("true")) {
                e.printStackTrace();
            }
        }
    }

    public CompletableFuture<List<DeathLog>> getForPlayer(UUID uuid) {
        CompletableFuture<List<DeathLog>> t = new CompletableFuture<>();
        thread.execute(() -> {
            try {
                List<DeathLog> temp = new ArrayList<>();
                PreparedStatement statement = con.prepareStatement("SELECT * FROM Empyre_DeathLog WHERE uuid = " + uuid.toString());
                ResultSet r = statement.executeQuery();
                    while (r.next()) {
                        String pName = r.getString("name");
                        UUID uuid1 = UUID.fromString("uuid");
                        Long when = Long.parseLong(r.getString("when"));
                        Location where = Util.parseLocation(r.getString("where"));
                        String msg = r.getString("dmsg");
                        DeathLog log = new DeathLog(where, msg, uuid1, when, pName);
                        temp.add(log);
                    }
                    t.complete(temp);
            } catch (SQLException throwables) {
                Empyre.getPlugin().getLogger().warning("SQL process threw exception!");
                t.completeExceptionally(throwables);
            }
        });
        return t;
    }

}

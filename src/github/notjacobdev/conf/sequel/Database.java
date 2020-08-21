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
        if (instance == null) {
            instance = new Database();
        }
        return instance;
    }
    private Connection con;
    private final File file = new File(ConfigFile.path + "/database-sqlite.db");
    {
        makeConnection();
    }
    private void makeConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            String URL = "jdbc:sqlite:" + file.getPath();
            if (!file.exists()) {
                file.createNewFile();
            }
            con = DriverManager.getConnection(URL);
            PreparedStatement st = con.prepareStatement("CREATE TABLE IF NOT EXISTS `Empyre_DeathLog` (`name` TEXT NOT NULL, `uuid` TEXT NOT NULL, `when` TEXT NOT NULL, `where` TEXT NOT NULL, `dmsg` TEXT NOT NULL);");
            st.execute();
            Empyre.getPlugin().getLogger().info("Logged in to database " + URL);
        }
        catch(IOException | ClassNotFoundException | SQLException e) {
            if (e instanceof IOException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Could not create database file!");
            } else if (e instanceof ClassNotFoundException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Could not find SQLITE library!");
            } else if (e instanceof SQLException) {
                Empyre.getPlugin().getLogger().log(Level.SEVERE, "Error connecting to database!");
            }
            e.printStackTrace();
        }
    }
    private ResultSet match(String collumn, String toMatch) throws SQLException {
        PreparedStatement statement = con.prepareStatement("SELECT * FROM `Empyre_DeathLog` WHERE `" + collumn + "` = '" + toMatch + "';");
        return statement.executeQuery();
    }
    public CompletableFuture<List<DeathLog>> getForPlayer(UUID uuid) {
        CompletableFuture<List<DeathLog>> t = new CompletableFuture<>();
        thread.execute(() -> {
            try {
                List<DeathLog> temp = new ArrayList<>();
                ResultSet r = match("uuid", uuid.toString());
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
                if (Empyre.getPluginConfig().get(BConfig.Node.DEBUG).equalsIgnoreCase("true")) {
                    throwables.printStackTrace();
                }
                t.completeExceptionally(throwables);
            }
        });
        return t;
    }
    public CompletableFuture<List<DeathLog>> getForName(String name) {
        CompletableFuture<List<DeathLog>> t = new CompletableFuture<>();
        thread.execute(() -> {
            try {
                List<DeathLog> temp = new ArrayList<>();
                ResultSet r = match("name", name);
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
            } catch (SQLException ex) {
                Empyre.getPlugin().getLogger().warning("SQL process threw exception!");
                if (Empyre.getPluginConfig().get(BConfig.Node.DEBUG).equalsIgnoreCase("true")) {
                    ex.printStackTrace();
                }
                t.completeExceptionally(ex);
            }
        });
        return t;
    }
    public CompletableFuture<Boolean> submit(DeathLog aa) {
        CompletableFuture<Boolean> t = new CompletableFuture<>();
        thread.execute(() -> {
            try {
                PreparedStatement st = con.prepareStatement("INSERT INTO `Empyre_DeathLog` values ('" + aa.playerName + "', '" + aa.playerUUID.toString() + "', '" + aa.when.toString() + "', '" + Util.encryptLocation(aa.where) + "', '" + aa.message + "');");
                boolean b = st.execute();
                t.complete(b);
            } catch (SQLException ex) {
                t.completeExceptionally(ex);
                Empyre.getPlugin().getLogger().warning("SQL process threw exception!");
                if (Empyre.getPluginConfig().get(BConfig.Node.DEBUG).equalsIgnoreCase("true")) {
                    ex.printStackTrace();
                }
            }
        });
        return t;
    }

}

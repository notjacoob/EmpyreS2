package github.notjacobdev.conf.sequel;

import org.bukkit.Location;

import java.util.UUID;

public class DeathLog {

    public final Location where;
    public final String message;
    public final UUID playerUUID;
    public final Long when;
    public final String playerName;
    public DeathLog(Location a, String b, UUID c, Long d, String e) {
        where =a;
        message=b;
        playerUUID=c;
        when=d;
        playerName=e;
    }

}

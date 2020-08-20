package github.notjacobdev.listener;

import github.notjacobdev.main.Empyre;
import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import litebans.api.Database;
import org.bukkit.entity.Player;

public class MessageInterceptor {
    public static final class PlayInChatWrapper {
        public final Player player;
        public final String msg;
        public PlayInChatWrapper(String a, Player b) {
            player = b;
            msg = a;
        }
    }
    private final TextChannel logs = DiscordSRV.getPlugin().getDestinationTextChannelForGameChannelName("mc-alerts");
    public void submit(PlayInChatWrapper wrapper) {
        if (wrapper.msg.startsWith("/")) {
            handleCommand(wrapper);
        } else {
            handleChatMessage(wrapper);
        }
    }
    private void handleCommand(PlayInChatWrapper wr) {
        MessageEmbed emb = new EmbedBuilder().setFooter("Command run").setTitle(wr.msg).addField("Executor", wr.player.getName(), true).build();
        if (logs != null) {
            logs.sendMessage(emb).queue();
        }
    }
    private void handleChatMessage(PlayInChatWrapper wr) {
        String groupPrefix = Empyre.getPlugin().getChathook().getPlayerPrefix(wr.player);
        String muted = Database.get().isPlayerMuted(wr.player.getUniqueId(), wr.player.getAddress().getAddress().getHostName()) ? "**(Muted)**" : "";
        String format = muted + " **[" + groupPrefix + "]** " + wr.player.getName() + " » " + wr.msg;
        logs.sendMessage(format).queue();
    }

}

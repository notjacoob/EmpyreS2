package github.notjacobdev.commands;

import github.notjacobdev.conf.ConfigFile;
import github.notjacobdev.conf.Util;
import github.notjacobdev.main.Empyre;
import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.Permission;
import github.scarsz.discordsrv.dependencies.jda.api.events.message.guild.GuildMessageReceivedEvent;
import github.scarsz.discordsrv.dependencies.jda.api.hooks.ListenerAdapter;
import net.luckperms.api.LuckPerms;
import net.luckperms.api.model.data.DataMutateResult;
import net.luckperms.api.model.user.User;
import net.luckperms.api.node.Node;
import org.bukkit.Bukkit;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.scheduler.BukkitRunnable;

import javax.annotation.Nonnull;
import java.io.*;
import java.util.*;

public class DiscordCommands extends ListenerAdapter {
    public static final List<User> silent = new ArrayList<>();
    private final List<String> loaded = new ArrayList<>();
    private final BukkitRunnable autosave = new BukkitRunnable() {
        @Override
        public void run() {
            suspicious.getConfig().set("values", loaded);
            suspicious.saveAsync();
        }
    };
    private final ConfigFile suspicious = new ConfigFile("/suspicious", ob -> {
        loaded.addAll(ob.getConfig().getStringList("values"));
        autosave.runTaskTimer(Empyre.getPlugin(), 1200L, 1200L);
    });

    @Override
    public void onGuildMessageReceived(@Nonnull GuildMessageReceivedEvent event) {
        if (event.getMessage().getContentRaw().startsWith(".")) {
            String[] args = event.getMessage().getContentRaw().split(" ");
            String command = args[0].replace(".", "");
            if (command.equalsIgnoreCase("suspicious")) {
                if (args[1].equalsIgnoreCase("add") && args.length > 2) {
                    loaded.add(args[2]);
                    event.getChannel().sendMessage("Added!").queue();
                } else if (args[1].equalsIgnoreCase("remove") && args.length > 2) {
                    boolean a = loaded.remove(args[2]);
                    if (!a) {
                        event.getChannel().sendMessage("Invalid user").queue();
                    }
                } else if (args[1].equalsIgnoreCase("has") && args.length > 2) {
                    int streamed = (int) loaded.stream().filter(str -> str.equals(args[2])).count();
                    if (streamed > 0) {
                        event.getChannel().sendMessage("Found user! Infraction count: " + streamed).queue();
                    } else {
                        event.getChannel().sendMessage("Did not find user!").queue();
                    }
                } else if (args[1].equalsIgnoreCase("all")) {
                    StringBuilder sb = new StringBuilder();
                    Map<String, Integer> countMap = new HashMap<>();
                    loaded.forEach(str -> {
                        if (countMap.containsKey(str)) {
                            countMap.replace(str, countMap.get(str) + 1);
                        } else {
                            countMap.put(str, 1);
                        }
                    });
                    countMap.forEach((str, num) -> {
                        sb.append("user: [").append(str).append("], infraction count: [").append(num).append("]\n");
                    });
                    ConfigFile.thread.execute(() -> {
                        try {
                            File tDir = new File(ConfigFile.path + "/temp/");
                            if (!tDir.exists()) {
                                tDir.mkdir();
                            }
                            File tf = new File(ConfigFile.path + "/temp/" + "out-" + event.getAuthor().getName() + ".txt");
                            if (!tf.exists()) {
                                tf.createNewFile();
                            }
                            BufferedWriter w = new BufferedWriter(new FileWriter(tf));
                            w.write(sb.toString());
                            w.flush();
                            w.close();
                            event.getChannel().sendFile(tf).queue(message -> {
                                tf.delete();
                                tDir.delete();
                            });
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    });

                } else if (args[1].equalsIgnoreCase("save")) {
                    suspicious.getConfig().set("values", loaded);
                    suspicious.saveAsync();
                    event.getChannel().sendMessage("Saved!").queue();
                } else {
                    event.getChannel().sendMessage("Invalid subcommand...").queue();

                }
            } else if (command.equalsIgnoreCase("silent")) {
                if (event.getMember().hasPermission(Permission.MESSAGE_MANAGE)) {
                    if (Util.checkPlugin("LuckPerms") && Util.checkPlugin("DiscordSRV")) {
                        UUID id = DiscordSRV.getPlugin().getAccountLinkManager().getUuid(event.getAuthor().getId());
                        RegisteredServiceProvider<LuckPerms> lp = Bukkit.getServicesManager().getRegistration(LuckPerms.class);
                        if (lp != null && id != null) {
                            lp.getProvider().getUserManager().loadUser(id).thenAccept(luckpermsUser -> {
                                if (luckpermsUser != null) {
                                    DataMutateResult result = luckpermsUser.data().add(Node.builder("essentials.silentjoin").value(true).build());
                                    DataMutateResult result2 = luckpermsUser.data().add(Node.builder("essentials.silentleave").value(true).build());
                                    silent.add(luckpermsUser);
                                    lp.getProvider().getUserManager().saveUser(luckpermsUser).thenRun(() -> {
                                        if (result.wasSuccessful() && result2.wasSuccessful()) {
                                            event.getChannel().sendMessage("Operation completed successfully!").queue();
                                            Bukkit.getScheduler().runTaskLater(Empyre.getPlugin(), () -> {
                                                luckpermsUser.data().add(Node.builder("essentials.silentjoin").value(false).build());
                                                luckpermsUser.data().add(Node.builder("essentials.silentleave").value(false).build());
                                                lp.getProvider().getUserManager().saveUser(luckpermsUser);
                                                silent.remove(luckpermsUser);
                                            }, 6000);
                                        } else {
                                            event.getChannel().sendMessage("Could not complete operation successfully").queue();
                                        }
                                    });
                                } else {
                                    event.getChannel().sendMessage("Could not find luckperms data for you").queue();
                                }
                            });
                        } else {
                            event.getChannel().sendMessage("Exception executing that").queue();
                        }
                    } else {
                        event.getChannel().sendMessage("Don't have needed dependencies").queue();
                    }
                } else {
                    event.getChannel().sendMessage("You don't have permission").queue();
                }
            }
        }
    }


}

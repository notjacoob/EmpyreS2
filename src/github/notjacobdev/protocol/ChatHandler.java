package github.notjacobdev.protocol;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import github.notjacobdev.listener.MessageInterceptor;
import github.notjacobdev.main.Empyre;

public class ChatHandler extends PacketHandler {
    @Override
    public String getName() {
        return "Chat";
    }

    @Override
    public void initHandler() {
        Empyre.getPlugin().getProtocol().addPacketListener(new PacketAdapter(Empyre.getPlugin(), PacketType.Play.Client.CHAT) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                Empyre.getPlugin().getChatLogsHandler().submit(new MessageInterceptor
                        .PlayInChatWrapper(event.getPacket().getStrings().read(0), event.getPlayer()));
            }
        });
    }
}

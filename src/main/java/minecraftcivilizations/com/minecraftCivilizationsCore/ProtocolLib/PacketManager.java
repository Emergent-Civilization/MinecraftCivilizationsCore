package minecraftcivilizations.com.minecraftCivilizationsCore.ProtocolLib;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.*;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUI.ListGUI;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUI.SearchSignGUI;
import minecraftcivilizations.com.minecraftCivilizationsCore.MinecraftCivilizationsCore;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlaceOption;
import minecraftcivilizations.com.minecraftCivilizationsCore.Player.CustomPlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;

public class PacketManager {

    public static ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
    
    public static void init() {
        protocolManager.addPacketListener(new PacketAdapter(MinecraftCivilizationsCore.getInstance(), PacketType.Play.Server.OPEN_SIGN_EDITOR) {
            @Override
            public void onPacketSending(PacketEvent packetEvent) {
                MinecraftCivilizationsCore.logger.info(String.valueOf(packetEvent.getPacket().getBooleans().read(0)));
            }
        });
        protocolManager.addPacketListener(new PacketAdapter(MinecraftCivilizationsCore.getInstance(), PacketType.Play.Client.UPDATE_SIGN) {
            @Override
            public void onPacketReceiving(PacketEvent packetEvent) {
                Bukkit.getScheduler().runTask(MinecraftCivilizationsCore.getInstance(), () -> {
                    Player player = packetEvent.getPlayer();

                    // Only process if this player has an active search sign
                    if (!SearchSignGUI.hasActiveSearchSign(player.getUniqueId())) {
                        return; // Ignore regular sign updates
                    }

                    // Clear the active search sign flag since we're processing it

                    BlockPosition blockPosition = new BlockPosition((int) player.getLocation().getX(), (int) player.getLocation().getY() - 2, (int) player.getLocation().getZ());
                    player.sendBlockChange(blockPosition.toLocation(player.getWorld()), player.getWorld().getBlockAt(blockPosition.getX(), blockPosition.getY(), blockPosition.getZ()).getBlockData());

                    Function<String, Void> search = SearchSignGUI.getSearch(player);
                    search.apply(packetEvent.getPacket().getStringArrays().read(0)[0]);

                    SearchSignGUI.removePlayer(player.getUniqueId());
                });
            }
        });
    }
}

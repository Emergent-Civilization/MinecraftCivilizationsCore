package minecraftcivilizations.com.minecraftCivilizationsCore.ProtocolLib;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.wrappers.*;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIs.ListGUI;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIs.SearchSignGUI;
import minecraftcivilizations.com.minecraftCivilizationsCore.MinecraftCivilizationsCore;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlaceOption;
import minecraftcivilizations.com.minecraftCivilizationsCore.Player.CustomPlayer;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;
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

                    Function<String, List<ItemStack>> search = SearchSignGUI.getSearch(player);
                    ListGUI openGUI = new ListGUI(Component.text("Search Results"), 54, search.apply(packetEvent.getPacket().getStringArrays().read(0)[0]));
                    CustomPlayer customPlayer = MinecraftCivilizationsCore.getInstance().getCustomPlayerManager().getCustomPlayer(player.getUniqueId());
                    openGUI.setParentGUI(MinecraftCivilizationsCore.getInstance().getGuiManager().findGUIById(customPlayer.getCurrentGUI()))
                            .addOption(GUIPlaceOption.SHOULD_PLACE_BACK, true)
                            .addOption(GUIPlaceOption.SHOULD_PLACE_SEARCH, false);
                    openGUI.open(player);

                    SearchSignGUI.removePlayer(player.getUniqueId());
                });
            }
        });
    }
}

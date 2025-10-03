package minecraftcivilizations.com.minecraftCivilizationsCore.GUI;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;

@Getter
@Setter
public class GUIOptions {
    boolean shouldSetBackground = true;
    Material backgroundMaterial = Material.LIGHT_GRAY_STAINED_GLASS_PANE;
}

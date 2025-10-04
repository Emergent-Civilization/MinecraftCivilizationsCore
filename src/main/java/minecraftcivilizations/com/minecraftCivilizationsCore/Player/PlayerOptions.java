package minecraftcivilizations.com.minecraftCivilizationsCore.Player;

import lombok.Getter;
import lombok.Setter;
import org.bukkit.Material;

public class PlayerOptions {
    @Getter
    @Setter
    private boolean isAdvancedClassesGUIEnabled = false;
    @Getter
    @Setter
    private boolean isSoundEnabled = true;
    @Getter
    @Setter
    private boolean isNewRecipeGUIIteration = false;
    @Getter
    @Setter
    private Material defaultBackgroundMaterial = Material.LIGHT_GRAY_STAINED_GLASS_PANE;
}

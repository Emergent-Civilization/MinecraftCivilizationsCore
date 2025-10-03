package minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIItem;

import lombok.AllArgsConstructor;
import lombok.Getter;
import minecraftcivilizations.com.minecraftCivilizationsCore.Lore.Lore;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@Getter
public class GUIItemClickEvent {
    private Runnable runnable;
    private Lore shortDescriptionOfEvent;
    private GUIItemClickOptions options;

    public static GUIItemClickEvent of(Runnable runnable, Lore lore, GUIItemClickOptions options) {
        return new GUIItemClickEvent(runnable, lore, options);
    }

    public static GUIItemClickEvent of(Runnable runnable, Lore lore) {
        return new GUIItemClickEvent(runnable, lore, GUIItemClickOptions.of(true, true));
    }

    public static GUIItemClickEvent of(Runnable runnable) {
        return new GUIItemClickEvent(runnable, null, GUIItemClickOptions.of(false, false));
    }
}

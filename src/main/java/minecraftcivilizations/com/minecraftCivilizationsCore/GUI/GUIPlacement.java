package minecraftcivilizations.com.minecraftCivilizationsCore.GUI;

import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public record GUIPlacement(Integer slot, boolean shouldBeVisible, Function<String, Void> searchFunction) {

    public static GUIPlacement of(Integer slot, boolean shouldBeVisible, Function<String, Void> searchFunction) {
        return new GUIPlacement(slot, shouldBeVisible, searchFunction);
    }

    public static GUIPlacement of(Integer slot, boolean shouldBeVisible) {
        return new GUIPlacement(slot, shouldBeVisible, null);
    }

    public static GUIPlacement of(boolean shouldBeVisible) {
        return new GUIPlacement(null, shouldBeVisible, null);
    }
}

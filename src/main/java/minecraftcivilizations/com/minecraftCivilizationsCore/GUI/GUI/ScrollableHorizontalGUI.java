package minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUI;

import lombok.Getter;
import lombok.Setter;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIItem.GUIItem;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlaceOption;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlacement;
import minecraftcivilizations.com.minecraftCivilizationsCore.Options.Pair;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScrollableHorizontalGUI extends GUI {
    @Getter
    @Setter
    private int scrollIndex = 0;
    @Getter
    private final List<GUIItem> visibleItems = new ArrayList<>(0);


    public ScrollableHorizontalGUI(Component title, int size, List<GUIItem> items, Map<GUIPlaceOption, GUIPlacement> placementOptions) {
        super(title, size, placementOptions);
        visibleItems.addAll(items);
        overridePlacementOptions();
    }

    public ScrollableHorizontalGUI(Component title, int size, List<GUIItem> items) {
        super(title, size, Map.of(GUIPlaceOption.SHOULD_PLACE_EXIT, GUIPlacement.of(true),
                GUIPlaceOption.SHOULD_PLACE_NEXT, GUIPlacement.of(size - 1, true),
                GUIPlaceOption.SHOULD_PLACE_BACK, GUIPlacement.of(size - 9, true),
                GUIPlaceOption.SHOULD_PLACE_SEARCH, GUIPlacement.of(false),
                GUIPlaceOption.SHOULD_PLACE_BACK_TO_DIFFERENT_MENU, GUIPlacement.of(true)));
        visibleItems.addAll(items);
        overridePlacementOptions();
    }

    private void overridePlacementOptions() {
        placementOverride.put(GUIPlaceOption.SHOULD_PLACE_BACK, Pair.of(GUIPlacement.of(
                                placementOptions.containsKey(GUIPlaceOption.SHOULD_PLACE_EXIT) && placementOptions.get(GUIPlaceOption.SHOULD_PLACE_EXIT).slot() != null ? placementOptions.get(GUIPlaceOption.SHOULD_PLACE_BACK).slot() : getSize() - 9,
                                true),
                        new GUIItem(Material.ARROW, "Back")
                                .addOnClick(() -> back((Player) getInventory().getViewers().getFirst()), ClickType.UNKNOWN)
                                .addOnClick(() -> back((Player) getInventory().getViewers().getFirst(), 7), ClickType.SHIFT_LEFT)
                )
        );

        placementOverride.put(GUIPlaceOption.SHOULD_PLACE_NEXT, Pair.of(GUIPlacement.of(
                                placementOptions.containsKey(GUIPlaceOption.SHOULD_PLACE_NEXT) && placementOptions.get(GUIPlaceOption.SHOULD_PLACE_NEXT).slot() != null ? placementOptions.get(GUIPlaceOption.SHOULD_PLACE_NEXT).slot() : getSize() - 1,
                                true),
                        new GUIItem(Material.ARROW, "Next")
                                .addOnClick(() -> next((Player) getInventory().getViewers().getFirst()), ClickType.UNKNOWN)
                                .addOnClick(() -> next((Player) getInventory().getViewers().getFirst(), 7), ClickType.SHIFT_LEFT)
                )
        );
    }

    @Override
    public void open(Player player) {
        int itemIndex = 0;
        int rows = getSize() / 9 - 2;
        int offset = scrollIndex * rows;



        for (int row = 0; row < 7; row++) {
            for (int column = 0; column < rows; column++) {
                if (itemIndex + offset < visibleItems.size()) {
                    this.getItems().put(row + 10 + (column * 9), visibleItems.get(itemIndex + offset));
                } else {
                    this.getItems().remove(row + 10 + (column * 9));
                }
                itemIndex++;
            }
        }

        if (scrollIndex == 0) {
            if (getParentGUI() == null) {
                this.getItems().remove(placementOverride.get(GUIPlaceOption.SHOULD_PLACE_BACK).firstValue().slot());
                placementOverride.put(GUIPlaceOption.SHOULD_PLACE_BACK, Pair.of(GUIPlacement.of(false), null));
            } else {
                placementOverride.put(GUIPlaceOption.SHOULD_PLACE_BACK, Pair.of(GUIPlacement.of(
                                        placementOptions.containsKey(GUIPlaceOption.SHOULD_PLACE_EXIT) && placementOptions.get(GUIPlaceOption.SHOULD_PLACE_EXIT).slot() != null ? placementOptions.get(GUIPlaceOption.SHOULD_PLACE_BACK).slot() : getSize() - 9,
                                        true),
                                new GUIItem(Material.ARROW, "Back")
                                        .addOnClick(() -> back((Player) getInventory().getViewers().getFirst()), ClickType.UNKNOWN)
                                        .addOnClick(() -> back((Player) getInventory().getViewers().getFirst(), 7), ClickType.SHIFT_LEFT)
                        )
                );
            }
        }

        if (visibleItems.size() < (itemIndex + offset)) {
            this.getItems().remove(placementOverride.get(GUIPlaceOption.SHOULD_PLACE_NEXT).firstValue().slot());
            placementOverride.put(GUIPlaceOption.SHOULD_PLACE_NEXT, Pair.of(GUIPlacement.of(false), null));
        } else {
            placementOverride.put(GUIPlaceOption.SHOULD_PLACE_NEXT, Pair.of(GUIPlacement.of(
                                    placementOptions.containsKey(GUIPlaceOption.SHOULD_PLACE_NEXT) && placementOptions.get(GUIPlaceOption.SHOULD_PLACE_NEXT).slot() != null ? placementOptions.get(GUIPlaceOption.SHOULD_PLACE_NEXT).slot() : getSize() - 1,
                                    true),
                            new GUIItem(Material.ARROW, "Next")
                                    .addOnClick(() -> next((Player) getInventory().getViewers().getFirst()), ClickType.UNKNOWN)
                                    .addOnClick(() -> next((Player) getInventory().getViewers().getFirst(), 7), ClickType.SHIFT_LEFT)
                    )
            );
        }

        super.open(player);
    }

    // Help by cheetah71114 on discord what a legend!

    @Override
    public void next(Player player) {
        scrollIndex++;
        open(player);
    }

    public void next(Player player, int amount) {
        int rows = getSize() / 9 - 2;
        int offset = (scrollIndex + amount) * rows;
        int itemInCenter = rows * 7;

        if ((itemInCenter + offset) - visibleItems.size() > rows) {
            next(player, amount-1);
            return;
        }

        scrollIndex += amount;
        open(player);
    }


    @Override
    public void back(Player player) {
        if (scrollIndex > 0) {
            scrollIndex--;
            open(player);
            return;
        }
        super.back(player);
    }

    public void back(Player player, int amount) {
        if (scrollIndex - amount < 0) scrollIndex = 0;
        else scrollIndex -= amount;
        open(player);
    }
}

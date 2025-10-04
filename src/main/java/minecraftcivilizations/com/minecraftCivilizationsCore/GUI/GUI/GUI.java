package minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUI;

import lombok.Getter;
import minecraftcivilizations.com.minecraftCivilizationsCore.Component.ComponentUtils;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIItem.GUIItem;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIOptions;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlaceOption;
import minecraftcivilizations.com.minecraftCivilizationsCore.MinecraftCivilizationsCore;
import minecraftcivilizations.com.minecraftCivilizationsCore.Options.Pair;
import minecraftcivilizations.com.minecraftCivilizationsCore.Util.ItemUtils;
import minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIPlacement;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.Inventory;

import java.util.*;

public abstract class GUI {
    @Getter
    private final Map<Integer, GUIItem> items = new HashMap<>();
    protected final Map<GUIPlaceOption, GUIPlacement> placementOptions = new HashMap<>(0);
    @Getter
    protected final Map<GUIPlaceOption, Pair<GUIPlacement, GUIItem>> placementOverride = new HashMap<>(0);
    @Getter
    private final GUIOptions options = new GUIOptions();
    @Getter
    private final Component title;
    @Getter
    private final UUID id = UUID.randomUUID();
    @Getter
    private final int size;
    @Getter
    private GUI parentGUI;
    @Getter
    private GUI childGUI;
    @Getter
    private Inventory inventory;

    public GUI(Component title, int size, Map<Integer, GUIItem> items, Map<GUIPlaceOption, GUIPlacement> placementOptions) {
        this.title = title;
        this.size = size;
        this.items.putAll(items);
        this.placementOptions.putAll(placementOptions);
        if (items.size() == size) return;
        MinecraftCivilizationsCore.getInstance().getGuiManager().getGUIs().add(this);
    }

    public GUI(Component title, int size, Map<GUIPlaceOption, GUIPlacement> placementOptions) {
        this.title = title;
        this.size = size;
        this.placementOptions.putAll(placementOptions);
        if (items.size() == size) return;
        MinecraftCivilizationsCore.getInstance().getGuiManager().getGUIs().add(this);
    }

    public GUI(Component title, int size) {
        this.title = title;
        this.size = size;
        if (size == 0) return;
        MinecraftCivilizationsCore.getInstance().getGuiManager().getGUIs().add(this);
    }

    public void open(Player player) {
        fillEmptySlots(player);
        placeOptions();
        inventory = Bukkit.createInventory(null, size, title);
        items.forEach((key, value) -> {
            if (value != null) {
                inventory.setItem(key, value.getItem());
            }
        });
        player.openInventory(inventory);
    }

    public void closeGUI() {
        removeGUI();
        inventory.getViewers().getFirst().closeInventory();
    }

    private void removeGUI() {
        if (getParentGUI() != null) {
            getParentGUI().removeGUI();
        }
        if (getChildGUI() != null) {
            getChildGUI().removeGUI();
        }
    }

    public void click(int index, ClickType clickType) {
        if (items.get(index) == null || items.get(index).getOnClickList() == null) return;
        if (items.get(index).getOnClickList().get(clickType) != null) {
            items.get(index).getOnClickList().get(clickType).getRunnable().run();
        } else if (items.get(index).getOnClickList().get(ClickType.UNKNOWN) != null) {
            items.get(index).getOnClickList().get(ClickType.UNKNOWN).getRunnable().run();
        }
    }

    private void fillEmptySlots(Player player) {
        if (!options.isShouldSetBackground()) return;
        for (int i = 0; i < size; i++) {
            if (!this.items.containsKey(i)) {
                this.items.put(i, ItemUtils.makeGUIItemOfType(
                        MinecraftCivilizationsCore.getInstance().getCustomPlayerManager().getCustomPlayer(
                                player.getUniqueId()
                        ).getPlayerOptions().getDefaultBackgroundMaterial(),
                        ""));
            }
        }
    }

    public void addItem(int slot, GUIItem guiItem) {
        this.items.put(slot, guiItem);
    }

    public void addItems(Map<Integer, GUIItem> items) {
        this.items.putAll(items);
    }

    public GUI addOption(GUIPlaceOption option, GUIPlacement placement) {
        this.placementOptions.put(option, placement);
        return this;
    }

    public GUI addOption(GUIPlaceOption option, boolean value) {
        this.placementOptions.put(option, GUIPlacement.of(value));
        return this;
    }

    public void removeOption(GUIPlaceOption option) {
        if (placementOptions.containsKey(option)) {
            this.getItems().remove(placementOptions.get(GUIPlaceOption.SHOULD_PLACE_NEXT).slot());
            this.placementOptions.remove(option);
        }
    }

    public GUIPlacement getOption(GUIPlaceOption option) {
        return placementOptions.get(option);
    }

    public Map<GUIPlaceOption, GUIPlacement> getPlacementOptions() {
        return Map.copyOf(placementOptions);
    }

    private void placeOption(Map.Entry<GUIPlaceOption, Pair<GUIPlacement, GUIItem>> option) {
        switch (option.getKey()) {
            case SHOULD_PLACE_BACK:
                if (option.getValue().secondValue() != null && option.getValue().firstValue().shouldBeVisible()) {
                    if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                        this.items.put(this.size - 9, option.getValue().secondValue());
                    } else {
                        this.items.put(option.getValue().firstValue().slot(), option.getValue().secondValue());
                    }
                    return;
                }
                if (getParentGUI() == null || !option.getValue().firstValue().shouldBeVisible()) return;
                GUIItem back = ItemUtils.makeGUIItemOfType(Material.ARROW, "Back");
                back.addOnClick(() -> back((Player) inventory.getViewers().getFirst()));
                if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                    this.items.put(this.size - 9, back);
                } else {
                    this.items.put(option.getValue().firstValue().slot(), back);
                }
                break;
            case SHOULD_PLACE_NEXT:
                if (option.getValue().secondValue() != null && option.getValue().firstValue().shouldBeVisible()) {
                    if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                        this.items.put(this.size - 1, option.getValue().secondValue());
                    } else {
                        this.items.put(option.getValue().firstValue().slot(), option.getValue().secondValue());
                    }
                    return;
                }
                if (getChildGUI() == null || !option.getValue().firstValue().shouldBeVisible()) return;
                GUIItem next = ItemUtils.makeGUIItemOfType(Material.ARROW, "Next");
                next.addOnClick(() -> next((Player) inventory.getViewers().getFirst()));
                if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                    this.items.put(this.size - 1, next);
                } else {
                    this.items.put(option.getValue().firstValue().slot(), next);
                }
                break;
            case SHOULD_PLACE_EXIT:
                if (!option.getValue().firstValue().shouldBeVisible()) return;
                if (option.getValue().secondValue() != null) {
                    if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                        this.items.put(this.size - 5, option.getValue().secondValue());
                    } else {
                        this.items.put(option.getValue().firstValue().slot(), option.getValue().secondValue());
                    }
                    return;
                }
                GUIItem exit = ItemUtils.makeGUIItemOfType(Material.BARRIER, "Exit");
                exit.addOnClick(this::closeGUI);
                if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                    this.items.put(this.size - 5, exit);
                } else {
                    this.items.put(option.getValue().firstValue().slot(), exit);
                }
                break;
            case SHOULD_PLACE_SEARCH:
                if (!option.getValue().firstValue().shouldBeVisible()) return;
                if (option.getValue().secondValue() != null) {
                    if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                        this.items.put(4, option.getValue().secondValue());
                    } else {
                        this.items.put(option.getValue().firstValue().slot(), option.getValue().secondValue());
                    }
                    return;
                }
                GUIItem search = ItemUtils.makeGUIItemOfType(Material.OAK_SIGN, "Search");
                search.addOnClick(() -> {
                    MinecraftCivilizationsCore.getInstance().getCustomPlayerManager().getCustomPlayer((inventory.getViewers().getFirst()).getUniqueId()).setCurrentGUI(GUI.this.id);
                    SearchSignGUI.openSearch((Player) inventory.getViewers().getFirst(), option.getValue().firstValue().searchFunction());
                });
                if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                    this.items.put(4, search);
                } else {
                    this.items.put(option.getValue().firstValue().slot(), search);
                }
                break;
            case SHOULD_PLACE_BACK_TO_DIFFERENT_MENU:
                if (!option.getValue().firstValue().shouldBeVisible()) return;
                if (option.getValue().secondValue() != null) {
                    if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                        this.items.put(this.size - 5, option.getValue().secondValue());
                    } else {
                        this.items.put(option.getValue().firstValue().slot(), option.getValue().secondValue());
                    }
                    return;
                }
                GUI gui = findFirstDifferentParent(this);
                if (gui == null || getChildGUI() == gui) return;
                GUIItem returnBack = ItemUtils.makeGUIItemOfType(Material.BARRIER, "Return to " + ComponentUtils.serializeComponentAsString(gui.getTitle()));
                returnBack.addOnClick(() -> gui.open((Player) inventory.getViewers().getFirst()));
                if (option.getValue().firstValue().slot() == null || option.getValue().firstValue().slot() == -1) {
                    this.items.put(this.size - 5, returnBack);
                } else {
                    this.items.put(option.getValue().firstValue().slot(), returnBack);
                }
                break;
            default:
        }
    }

    private void placeOptions() {
        if (placementOptions.isEmpty()) return;
        for (GUIPlaceOption placement : GUIPlaceOption.values()) {
            if (placementOverride.containsKey(placement)) {
                placeOption(Map.entry(placement, placementOverride.get(placement)));
            } else if (placementOptions.containsKey(placement)) {
                placeOption(Map.entry(placement, Pair.of(placementOptions.get(placement), null)));
            }
        }
    }





    public GUI setParentGUI(GUI parentGUI) {
        this.parentGUI = parentGUI;
        return this;
    }

    public GUI setChildGUI(GUI childGUI) {
        this.childGUI = childGUI;
        return this;
    }

    public static GUI findFirstDifferentParent(GUI gui) {
        if (gui == null) return null;

        Class<?> baseClass = gui.getClass();
        GUI current = gui.getParentGUI();

        while (current != null && current.getClass() == baseClass) {
            current = current.getParentGUI();
        }

        return current; // either null or the first different type
    }

    public void next(Player player) {
        if (this.getChildGUI() == null) return;
        this.getChildGUI().open(player);
    }

    public void back(Player player) {
        if (this.getParentGUI() == null) return;
        this.getParentGUI().open(player);
    }

//    public void reloadGUI() {
//        open();
//    }
}
package minecraftcivilizations.com.minecraftCivilizationsCore.GUI.GUIItem;

import lombok.Getter;
import minecraftcivilizations.com.minecraftCivilizationsCore.Lore.Lore;
import minecraftcivilizations.com.minecraftCivilizationsCore.Util.ItemUtils;
import org.bukkit.Material;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GUIItem {
    @Getter @NotNull
    private final ItemStack item;
    @NotNull
    private final Map<@NotNull ClickType, @NotNull GUIItemClickEvent> onClickList = new HashMap<>(0);
    @Getter @NotNull
    private GUIItemOptions options = new GUIItemOptions();

    public GUIItem(@NotNull ItemStack item) {
        this.item = item;
    }

    public GUIItem(@NotNull Material material, @NotNull String name) {
        this.item = ItemUtils.makeItemOfType(material, name);
    }

    public Map<ClickType, GUIItemClickEvent> getOnClickList() {
        return Map.copyOf(onClickList);
    }

    public GUIItem setOptions(@NotNull GUIItemOptions options) {
        this.options = options;
        return this;
    }

    public GUIItem addOnClick(GUIItemClickEvent onClick, ClickType clickType) {
        this.onClickList.put(clickType, onClick);
        return this;
    }

    public GUIItem addOnClick(Runnable runnable, ClickType clickType) {
        this.onClickList.put(clickType, GUIItemClickEvent.of(runnable));
        return this;
    }

    public GUIItem addOnClick(Runnable runnable) {
        this.onClickList.put(ClickType.UNKNOWN, GUIItemClickEvent.of(runnable));
        return this;
    }

    public GUIItem addOnClick(Runnable runnable, List<ClickType> clickTypes) {
        for (ClickType clickType : clickTypes) {
            this.onClickList.put(clickType, GUIItemClickEvent.of(runnable));
        }
        return this;
    }

    public GUIItem build() {
        if (this.options.isEnchant()) {
            item.editMeta(item -> item.setEnchantmentGlintOverride(true));
        }
        for (Map.Entry<ClickType, GUIItemClickEvent> entry : this.onClickList.entrySet()) {
            if (entry.getValue().getOptions().isShowShortDescription()) {
                item.lore(new Lore(item.lore()).addEmptyLine().addLoreLines(entry.getValue().getShortDescriptionOfEvent().build()).build());
            }
        }
        return this;
    }






}

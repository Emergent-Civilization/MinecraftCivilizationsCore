package minecraftcivilizations.com.minecraftCivilizationsCore.Item;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.papermc.paper.persistence.PersistentDataContainerView;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import minecraftcivilizations.com.minecraftCivilizationsCore.Ability.CustomAbility;
import minecraftcivilizations.com.minecraftCivilizationsCore.Ability.CustomItemAbilityRegistry;
import minecraftcivilizations.com.minecraftCivilizationsCore.Component.ComponentUtils;
import minecraftcivilizations.com.minecraftCivilizationsCore.MinecraftCivilizationsCore;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@NoArgsConstructor
public class CustomItem {

    private static final Gson GSON = new Gson();
    private static final NamespacedKey CUSTOM_ITEM_KEY =
            new NamespacedKey(MinecraftCivilizationsCore.getInstance(), "customItem");
    private static final NamespacedKey LORE_KEY =
            new NamespacedKey(MinecraftCivilizationsCore.getInstance(), "lore");
    private static final NamespacedKey ABILITIES_KEY =
            new NamespacedKey(MinecraftCivilizationsCore.getInstance(), "abilities");

    @Getter @Setter
    private ItemStack item;

    @Getter
    private final Set<CustomAbility> abilities = new HashSet<>(0);

    public CustomItem(@NotNull Material material, @NotNull Component name) {
        item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        meta.displayName(name.decoration(TextDecoration.ITALIC, false));
        meta.addItemFlags(ItemFlag.values());
        item.setItemMeta(meta);
        item.editPersistentDataContainer(pdc -> pdc.set(CUSTOM_ITEM_KEY, PersistentDataType.BOOLEAN, true));
    }

    public static boolean isCustomItem(@NotNull ItemStack item) {
        return item != null
                && item.hasItemMeta()
                && item.getPersistentDataContainer().has(CUSTOM_ITEM_KEY);
    }

    public static CustomItem from(@NotNull ItemStack item) {
        if (!isCustomItem(item)) return null;
        CustomItem customItem = new CustomItem();
        customItem.setItem(item);
        customItem.reloadItem();
        return customItem;
    }

    public void setLore(Plugin plugin, List<Component> lore) {
        if (!isCustomItem(item)) return;
        cleanLegacyLoreKeys();
        List<String> serialized = new ArrayList<>(lore.size());
        for (Component c : lore) serialized.add(ComponentUtils.serializeComponent(c));
        String newJson = GSON.toJson(serialized, new TypeToken<List<String>>() {}.getType());
        String oldJson = item.getPersistentDataContainer().get(LORE_KEY, PersistentDataType.STRING);
        if (!Objects.equals(oldJson, newJson)) {
            item.editPersistentDataContainer(pdc -> pdc.set(LORE_KEY, PersistentDataType.STRING, newJson));
            reloadItem();
        }
    }

    public void addLore(Plugin plugin, List<Component> lore) {
        if (!isCustomItem(item)) return;
        cleanLegacyLoreKeys();
        List<Component> existing = getLore();
        LinkedHashSet<String> merged = new LinkedHashSet<>();
        if (existing != null) {
            for (Component c : existing) merged.add(ComponentUtils.serializeComponent(c));
        }
        for (Component c : lore) merged.add(ComponentUtils.serializeComponent(c));
        String newJson = GSON.toJson(new ArrayList<>(merged), new TypeToken<List<String>>() {}.getType());
        String oldJson = item.getPersistentDataContainer().get(LORE_KEY, PersistentDataType.STRING);
        if (!Objects.equals(oldJson, newJson)) {
            item.editPersistentDataContainer(pdc -> pdc.set(LORE_KEY, PersistentDataType.STRING, newJson));
            reloadItem();
        }
    }

    public void addAbility(NamespacedKey customAbility) {
        if (!isCustomItem(item)) return;
        CustomAbility ability = CustomItemAbilityRegistry.getAbility(customAbility);
        if (ability == null) return;
        abilities.add(ability);

        PersistentDataContainerView pdcView = item.getPersistentDataContainer();
        String value = pdcView.get(ABILITIES_KEY, PersistentDataType.STRING);

        List<NamespacedKey> keys = null;
        if (value != null) {
            keys = GSON.fromJson(value, new TypeToken<List<NamespacedKey>>() {}.getType());
        }
        if (keys == null) keys = new ArrayList<>();

        if (!keys.contains(customAbility)) keys.add(customAbility);
        keys.sort(Comparator.comparing(NamespacedKey::toString));

        String json = GSON.toJson(keys, new TypeToken<List<NamespacedKey>>() {}.getType());
        item.editPersistentDataContainer(pdc -> pdc.set(ABILITIES_KEY, PersistentDataType.STRING, json));
    }

    public List<Component> getLore() {
        if (!isCustomItem(item)) return null;
        String loreStr = item.getPersistentDataContainer().get(LORE_KEY, PersistentDataType.STRING);
        if (loreStr == null) return null;
        List<String> loreList = GSON.fromJson(loreStr, new TypeToken<List<String>>() {}.getType());
        if (loreList == null) return null;
        List<Component> out = new ArrayList<>(loreList.size());
        for (String s : loreList) out.add(ComponentUtils.deserializeComponent(s).decoration(TextDecoration.ITALIC, false));
        return out;
    }

    public List<Component> getLoreFrom(Plugin plugin) {
        return getLore();
    }

    private Set<CustomAbility> getCustomAbilitiesInternal() {
        if (!isCustomItem(item)) return null;
        String value = item.getPersistentDataContainer().get(ABILITIES_KEY, PersistentDataType.STRING);
        if (value == null) return null;
        List<NamespacedKey> keys = GSON.fromJson(value, new TypeToken<List<NamespacedKey>>() {}.getType());
        if (keys == null) return null;
        Set<CustomAbility> out = new HashSet<>();
        for (NamespacedKey k : keys) {
            CustomAbility a = CustomItemAbilityRegistry.getAbility(k);
            if (a != null) out.add(a);
        }
        return out;
    }

    public void reloadItem() {
        if (!isCustomItem(item)) return;

        cleanLegacyLoreKeys();

        List<Component> pdcLore = getLore();
        if (pdcLore != null) {
            ItemMeta meta = item.getItemMeta();
            if (!Objects.equals(meta.lore(), pdcLore)) {
                meta.lore(pdcLore);
                item.setItemMeta(meta);
            }
        }

        Set<CustomAbility> parsed = getCustomAbilitiesInternal();
        abilities.clear();
        if (parsed != null) abilities.addAll(parsed);
    }

    private void cleanLegacyLoreKeys() {
        item.editPersistentDataContainer(pdc -> {
            for (NamespacedKey key : new HashSet<>(pdc.getKeys())) {
                if ("lore".equals(key.getKey()) && !key.equals(LORE_KEY)) {
                    pdc.remove(key);
                }
            }
        });
    }
}

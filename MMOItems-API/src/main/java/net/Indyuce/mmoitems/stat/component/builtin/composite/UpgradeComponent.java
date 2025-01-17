package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.UpgradeTemplate;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.IntegerComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.BiConsumer;

public class UpgradeComponent extends ObjectComponent {
    private IntegerComponent level, min, max;
    private StringComponent template;
    /*
    private String reference;
    private boolean workbench;
    private boolean destroy;
    private double success;
    */

    //region API

    public double getSuccess() {
        return 0;
    }

    public int getMaxUpgrades() {
        return 0;
    }

    public boolean destroysOnFail() {
        return false;
    }

    public boolean canLevelUp() {
        return false;
    }

    public boolean isWorkbench() {
        return false;
    }

    public String getReference() {
        return "";
    }

    @Nullable
    public UpgradeTemplate getTemplate() {
        return template == null ? null : MMOItems.plugin.getUpgrades().getTemplate(template.getValue());
    }

    /*
    public String getTemplateName() {
return template==null ? null
    }
    */

    public void setTemplate(@Nullable UpgradeTemplate template) {
        this.template = template == null ? null : new StringComponent(template.getId());
    }

    public int getMax() {
        return max == null ? 0 : max.getValue();
    }

    public void setMax(int max) {
        this.max = max == 0 ? null : new IntegerComponent(max);
    }

    public int getMin() {
        return min == null ? 0 : min.getValue();
    }

    public void setMin(int min) {
        this.min = min == 0 ? null : new IntegerComponent(min);
    }

    public int getLevel() {
        return level == null ? 0 : level.getValue();
    }

    public void setLevel(int level) {
        this.level = level == 0 ? null : new IntegerComponent(level);
    }

    @NotNull
    public UpgradeComponent clone() {
        UpgradeComponent clone = new UpgradeComponent();
        clone.setTemplate(getTemplate());
        clone.setLevel(getLevel());
        clone.setMax(getMax());
        clone.setMin(getMin());
        return clone;
    }

    public void upgrade(@NotNull MMOItem mmoitem) {
        UpgradeTemplate template = getTemplate();
        if (template == null) {
            MMOItems.plugin.getLogger().warning("Couldn't find upgrade template '" + template + "'. Does it exist?");
            return;
        }

        getTemplate().upgrade(mmoitem);
    }

    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @NotNull StatComponent component) {
        switch (key) {
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {

    }

    @NotNull
    @Override
    public Collection<String> getComponentKeys() {
        return List.of();
    }

    //endregion
}

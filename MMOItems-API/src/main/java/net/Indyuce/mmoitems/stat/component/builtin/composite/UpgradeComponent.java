package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.MMOItems;
import net.Indyuce.mmoitems.api.UpgradeTemplate;
import net.Indyuce.mmoitems.api.item.mmoitem.MMOItem;
import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public class UpgradeComponent extends ObjectComponent {
    private IntegerComponent level, min, max;
    private StringComponent template;
    private DoubleComponent success;
    private BooleanComponent destroyOnFail, workbench;
    private StringComponent reference;

    public UpgradeComponent() {
        // Empty constructor
    }

    public static final String LEVEL = "Level";
    public static final String MIN = "Min";
    public static final String MAX = "Max";
    public static final String TEMPLATE = "Template";
    public static final String SUCCESS = "Success";
    public static final String DESTROY_ON_FAIL = "Destroy";
    public static final String WORKBENCH = "Workbench";
    public static final String REFERENCE = "Reference";

    //region API

    public double getSuccess() {
        return DoubleComponent.getValue(success);
    }

    public void setSuccess(double success) {
        this.success = success <= 0 ? null : new DoubleComponent(Math.min(1, success));
    }

    public int getMin() {
        return IntegerComponent.getValue(min);
    }

    public void setMin(int min) {
        this.min = IntegerComponent.from(min);
    }

    public int getMax() {
        return IntegerComponent.getValue(max);
    }

    public void setMax(int max) {
        this.max = IntegerComponent.from(max);
    }

    public boolean destroysOnFail() {
        return BooleanComponent.getValue(destroyOnFail);
    }

    public void setDestroyOnFail(boolean destroyOnFail) {
        this.destroyOnFail = BooleanComponent.from(destroyOnFail);
    }

    public boolean canLevelUp() {
        int max = getMax();
        return max == 0 || getLevel() < max;
    }

    public boolean isWorkbench() {
        return BooleanComponent.getValue(workbench);
    }

    public void setWorkbench(boolean workbench) {
        this.workbench = BooleanComponent.from(workbench);
    }

    public String getReference() {
        return StringComponent.getValue(reference);
    }

    public void setReference(@Nullable String reference) {
        this.reference = StringComponent.fromString(reference);
    }

    @Nullable
    public UpgradeTemplate getTemplate() {
        return template == null ? null : MMOItems.plugin.getUpgrades().getTemplate(template.getValue());
    }

    public void setTemplate(@Nullable UpgradeTemplate template) {
        this.template = template == null ? null : new StringComponent(template.getId());
    }

    public int getLevel() {
        return IntegerComponent.getValue(level);
    }

    public void setLevel(int level) {
        this.level = IntegerComponent.from(level);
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

    @NotNull
    public UpgradeComponent clone() {
        UpgradeComponent clone = new UpgradeComponent();

        clone.level = StatComponent.clone(level);
        clone.min = StatComponent.clone(min);
        clone.max = StatComponent.clone(max);
        clone.template = StatComponent.clone(template);
        clone.success = StatComponent.clone(success);
        clone.destroyOnFail = StatComponent.clone(destroyOnFail);
        clone.workbench = StatComponent.clone(workbench);
        clone.reference = StatComponent.clone(reference);

        return clone;
    }

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @Nullable StatComponent component) {
        switch (key) {
            case LEVEL:
                level = (IntegerComponent) component;
                return;
            case MIN:
                min = (IntegerComponent) component;
                return;
            case MAX:
                max = (IntegerComponent) component;
                return;
            case TEMPLATE:
                template = (StringComponent) component;
                return;
            case SUCCESS:
                success = (DoubleComponent) component;
                return;
            case DESTROY_ON_FAIL:
                destroyOnFail = (BooleanComponent) component;
                return;
            case WORKBENCH:
                workbench = (BooleanComponent) component;
                return;
            case REFERENCE:
                reference = (StringComponent) component;
                return;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Nullable
    @Override
    public StatComponent get(@NotNull String key) {
        switch (key) {
            case LEVEL:
                return level;
            case MIN:
                return min;
            case MAX:
                return max;
            case TEMPLATE:
                return template;
            case SUCCESS:
                return success;
            case DESTROY_ON_FAIL:
                return destroyOnFail;
            case WORKBENCH:
                return workbench;
            case REFERENCE:
                return reference;
            default:
                throw new InvalidComponentKeyException(this, key);
        }
    }

    @Override
    public void forEachComponent(@NotNull BiConsumer<String, StatComponent> action) {
        if (level != null) action.accept(LEVEL, level);
        if (min != null) action.accept(MIN, min);
        if (max != null) action.accept(MAX, max);
        if (template != null) action.accept(TEMPLATE, template);
        if (success != null) action.accept(SUCCESS, success);
        if (destroyOnFail != null) action.accept(DESTROY_ON_FAIL, destroyOnFail);
        if (workbench != null) action.accept(WORKBENCH, workbench);
        if (reference != null) action.accept(REFERENCE, reference);
    }

    //endregion
}

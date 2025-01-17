package net.Indyuce.mmoitems.api.item.template.explorer;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.template.MMOItemTemplate;
import net.Indyuce.mmoitems.api.player.RPGPlayer;
import net.Indyuce.mmoitems.stat.component.builtin.StringComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.ArrayModel;
import net.Indyuce.mmoitems.stat.component.model.builtin.StringModel;

import java.util.function.Predicate;

/**
 * Filters items with a specific class
 */
public class ClassFilter implements Predicate<MMOItemTemplate> {
    private final String name;

    public ClassFilter(RPGPlayer player) {
        this(player.getClassName());
    }

    public ClassFilter(String name) {
        this.name = name;
    }

    @Override
    public boolean test(MMOItemTemplate template) {
        ArrayModel<StringComponent> model = (ArrayModel<StringComponent>) template.getModels().get(ItemStats.REQUIRED_CLASS);
        if (model == null) return true;

        for (Model<?> professModel : model.getModels())
            // Not case sensitive
            if (((StringModel) professModel).getFormat().equalsIgnoreCase(name)) return true;

        return false;
    }
}

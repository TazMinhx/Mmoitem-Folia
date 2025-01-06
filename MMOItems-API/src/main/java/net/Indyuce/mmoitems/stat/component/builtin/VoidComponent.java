package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.api.item.build.MMOItemBuilder;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;

public class VoidComponent extends StatComponent implements Model<VoidComponent> {
    @Override
    public VoidComponent randomizeComponent(MMOItemBuilder builder) {
        return new VoidComponent();
    }
}

package net.Indyuce.mmoitems.stat.component.builtin;

import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;

public class VoidComponent extends StatComponent implements Model<VoidComponent> {

    @Override
    public boolean isEmpty() {
        throw new RuntimeException("Not supported");
    }

    @Override
    public StatComponent clone() {
        throw new RuntimeException("Not supported");
    }
}

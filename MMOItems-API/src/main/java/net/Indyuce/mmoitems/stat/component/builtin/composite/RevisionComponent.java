package net.Indyuce.mmoitems.stat.component.builtin.composite;

import net.Indyuce.mmoitems.stat.annotation.InvalidComponentKeyException;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ObjectComponent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public class RevisionComponent extends ObjectComponent {


    private static final String SOME_KEY = "SomeKey";
    private static final String SOME_OTHER_KEY = "SomeOtherKey";
    private static final String LAST_KEY = "LastKey";

    public RevisionComponent() {
        // Empty
    }

    //region API



    //endregion

    //region ObjectComponent Interface

    @Override
    public void set(@NotNull String key, @Nullable StatComponent component) {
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

    @Override
    public StatComponent clone() {
        TemplateClass clone = new TemplateClass();



        return clone;
    }

    //endregion
}

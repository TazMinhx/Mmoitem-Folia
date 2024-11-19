package net.Indyuce.mmoitems.stat.component.type.builtin;

import io.lumine.mythic.lib.gson.JsonElement;
import net.Indyuce.mmoitems.stat.component.StatComponent;
import net.Indyuce.mmoitems.stat.component.builtin.ArrayComponent;
import net.Indyuce.mmoitems.stat.component.model.Model;
import net.Indyuce.mmoitems.stat.component.model.builtin.ArrayModel;
import net.Indyuce.mmoitems.stat.component.type.ComponentType;
import org.apache.commons.lang.NotImplementedException;
import org.apache.commons.lang.Validate;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ArrayComponentType<C extends StatComponent>
        extends ComponentType<ArrayModel<C>, ArrayComponent<C>> {

    /**
     * The component type that you can find inside your array.
     * This must be specified for MMOItems to parse tags containing
     * arrays of arbitrary types into component objects.
     */
    private ComponentType<?, C> subtype;

    private boolean displayList;

    private String nbElementsFormat = "Element Count: %s";
    private String listElPrefix = "";
    private String listHeader = ComponentType.CURRENT_VALUE;

    @NotNull
    @Override
    public List<String> editionUiFormat(ArrayModel<C> data) {
/*
        // Display all the elements
        if (displayList) {

            // Empty list
            List<StatComponent> list = data.getComponents();
            if (list.isEmpty()) return Collections.singletonList(listElPrefix + ComponentType.NO_VALUE);

            // Display full list
            List<String> lore = new ArrayList<>(1 + list.size());
            lore.add(listHeader);
            for (StatComponent comp : list) {
                List<String> el = ((ComponentType) subtype).editionUiFormat(comp); // Can throw casting errors
                lore.add(listElPrefix + el.removeFirst());
                lore.addAll(el);
            }
            return lore;
        }

        // Simply print number of elements
        else return Collections.singletonList(String.format(nbElementsFormat, data.getComponents().size()));
        */
        throw new NotImplementedException();
    }

    @Override
    public ArrayModel fromConfig(@NotNull Object object) {
        throw new NotImplementedException();
    }

    @Override
    public Object fromInput(@NotNull String playerInput) {
        throw new RuntimeException("Cannot input an array");
    }

    @Override
    public ArrayComponent<C> fromJson(@NotNull JsonElement json) {
        ArrayComponent<C> arr = new ArrayComponent<>();

        for (JsonElement el : json.getAsJsonArray())
            arr.getComponents().add(subtype.fromJson(el));

        return arr;
    }

    /*
    @NotNull
    public static <C extends StatComponent> ArrayComponentType<C>.Builder array() {
        return new ArrayComponentType<C>().new Builder();
    }
    */

    @NotNull
    public static <M extends Model<S>, T extends ComponentType<M, S>, S extends StatComponent> ArrayComponentType<S>.Builder arrayOf(T of) {
        return new ArrayComponentType<S>().new Builder().of(of);
    }

    public class Builder extends ComponentType<ArrayModel<C>, ArrayComponent<C>>.Builder {
        public Builder() {
            //setActionLoreTags("Left click to edit this material.", "Right click to remove this option.");
        }

        public <M extends Model<C>> Builder of(@NotNull ComponentType<M, C> subtype) {
            ArrayComponentType.this.subtype = subtype;
            return this;
        }

        public Builder displayList(boolean val) {
            ArrayComponentType.this.displayList = val;
            return this;
        }

        public ArrayComponentType<C> build() {
            Validate.notNull(subtype, "Subtype cannot be null");
            return (ArrayComponentType<C>) super.build();
        }
    }
}

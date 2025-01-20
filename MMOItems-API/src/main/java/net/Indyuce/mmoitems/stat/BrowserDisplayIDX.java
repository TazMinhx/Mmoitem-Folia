package net.Indyuce.mmoitems.stat;

import net.Indyuce.mmoitems.ItemStats;
import net.Indyuce.mmoitems.api.item.template.MMOItemTemplate;
import net.Indyuce.mmoitems.api.util.NumericStatFormula;
import net.Indyuce.mmoitems.stat.annotation.HasCategory;
import net.Indyuce.mmoitems.stat.component.model.builtin.NumberModel;
import net.Indyuce.mmoitems.stat.type.IntegerStat;
import org.bukkit.Material;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

@HasCategory(cat = "template_option")
public class BrowserDisplayIDX extends IntegerStat {
    public BrowserDisplayIDX() {
        super("BROWSER_IDX",
                Material.GHAST_TEAR,
                "Browser Index",
                "Used to display similar items together, neatly in the GUI &a/mmoitems browse. &7Items with the same index are grouped.",
                null);

        setTemplateOption(true);
    }

    /**
     * They will be ordered.
     *
     * @return The MMOItem Templates separated by Index. Those with no index
     *         will be linked to the null index.
     */
    @NotNull
    public static HashMap<Double, ArrayList<MMOItemTemplate>> select(@NotNull Collection<MMOItemTemplate> templates) {
        HashMap<Double, ArrayList<MMOItemTemplate>> ret = new HashMap<>();

        // Go through them all
        for (MMOItemTemplate template : templates) {
            if (template == null) { continue; }

            Double armorIDX = null;
            if (template.getType().getAvailableStats().contains(ItemStats.BROWSER_DISPLAY_IDX)) {
                NumberModel indexData = (NumberModel) template.getModels().get(ItemStats.BROWSER_DISPLAY_IDX);

                // Get value if it existed
                if (indexData != null && indexData.getFormula().getBase() != 0) { armorIDX = indexData.getFormula().getBase(); }
            }

            // Get that map
            ArrayList<MMOItemTemplate> perIndexTemplates = ret.get(armorIDX);
            if (perIndexTemplates == null) { perIndexTemplates = new ArrayList<>(); }

            // Include template
            perIndexTemplates.add(template);
            ret.put(armorIDX, perIndexTemplates);
        }

        return ret;
    }

    /**
     * @param i Index you search
     *
     * @param templates Templates from which to gather
     *
     * @return The Ith Template of this Array.
     */
    @Nullable public static MMOItemTemplate getAt(int i, @NotNull HashMap<Double, ArrayList<MMOItemTemplate>> templates) {
        Map.Entry<Double, ArrayList<MMOItemTemplate>> nullEntry = null;

        // Iterate every entry
        for (Map.Entry<Double, ArrayList<MMOItemTemplate>> entry : templates.entrySet()) {

            // Null entry are always displayed at the end, reference and skip.
            if (entry.getKey() == null) { nullEntry = entry; continue; }

            // Identify list, add null entries until it has a size multiple of four.
            @NotNull ArrayList<MMOItemTemplate> list = entry.getValue();
            while (list.size() % 4 != 0) { list.add(null); }

            /*
             * Go through each entry until i equals zero
             */
            for (MMOItemTemplate observed : list) {

                // Yes
                if (i == 0) { return observed; }
                i--;
            }
        }

        // No more
        if (nullEntry == null) { return null; }

        // Still standing...
        @NotNull ArrayList<MMOItemTemplate> list = nullEntry.getValue();

        /*
         * Go through each entry until i equals zero
         */
        for (MMOItemTemplate observed : list) {

            // Yes
            if (i == 0) { return observed; }
            i--;
        }

        // None found
        return null;
    }
}

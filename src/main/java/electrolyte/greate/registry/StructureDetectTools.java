package electrolyte.greate.registry;

import com.tterrag.registrate.util.entry.ItemEntry;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.item.StructureDetectToolItem;

public class StructureDetectTools {

    public static ItemEntry<StructureDetectToolItem> STRUCTURE_DETECT_TOOL;

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        STRUCTURE_DETECT_TOOL = GreateRegistries.REGISTRATE
                .item("structure_detect_tool", StructureDetectToolItem::new)
                .properties(p -> p.stacksTo(1))
                .model((c, p) -> {
                })
                .register();
    }
}

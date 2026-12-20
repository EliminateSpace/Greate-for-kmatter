package electrolyte.greate.registry;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.gregtechceu.gtceu.api.GTCEuAPI;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.nullness.NonNullBiConsumer;
import electrolyte.greate.Greate;
import electrolyte.greate.GreateRegistries;
import electrolyte.greate.content.gtceu.material.GreatePropertyKeys;
import electrolyte.greate.content.kinetics.chainDrive.TieredChainDriveBlock;
import electrolyte.greate.content.kinetics.chainDrive.TieredChainGearshiftBlock;
import electrolyte.greate.foundation.client.models.ChainDriveModel;
import electrolyte.greate.infrastructure.config.GStress;
import net.minecraft.world.level.material.MapColor;

import static electrolyte.greate.registry.GreateTagPrefixes.chainDrive;
import static electrolyte.greate.registry.GreateTagPrefixes.chainGearshift;

/** 分材料链式传动箱 / 可调节链式传动箱。 */
public class ChainDrives {

    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<TieredChainDriveBlock>> CHAIN_DRIVE_BUILDER = ImmutableTable.builder();
    static ImmutableTable.Builder<TagPrefix, Material, BlockEntry<TieredChainGearshiftBlock>> CHAIN_GEARSHIFT_BUILDER = ImmutableTable.builder();
    public static Table<TagPrefix, Material, BlockEntry<TieredChainDriveBlock>> CHAIN_DRIVES;
    public static Table<TagPrefix, Material, BlockEntry<TieredChainGearshiftBlock>> CHAIN_GEARSHIFTS;

    public static void register() {
        GreateRegistries.REGISTRATE.creativeModeTab(Greate.GREATE_TAB);
        generate();
    }

    private static void generate() {
        for (Material mat : GTCEuAPI.materialManager.getRegisteredMaterials()) {
            if (!mat.hasProperty(GreatePropertyKeys.KINETIC)) continue;
            int tier = mat.getProperty(GreatePropertyKeys.KINETIC).getTier();

            BlockEntry<TieredChainDriveBlock> drive = GreateRegistries.REGISTRATE
                    .block(mat.getName() + "_encased_chain_drive", p -> new TieredChainDriveBlock(p, mat))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
                    .transform(GStress.setNoImpact())
                    .onRegister(c -> c.setTier(tier))
                    .onRegister(c -> ChainDriveModel.create(c, mat, false))
                    .blockstate(NonNullBiConsumer.noop())
                    .item()
                    .transform(GTItems.unificationItem(chainDrive, mat))
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            CHAIN_DRIVE_BUILDER.put(chainDrive, mat, drive);

            BlockEntry<TieredChainGearshiftBlock> gearshift = GreateRegistries.REGISTRATE
                    .block(mat.getName() + "_adjustable_chain_gearshift", p -> new TieredChainGearshiftBlock(p, mat))
                    .initialProperties(SharedProperties::stone)
                    .properties(p -> p.noOcclusion().mapColor(MapColor.PODZOL))
                    .transform(GStress.setNoImpact())
                    .onRegister(c -> c.setTier(tier))
                    .onRegister(c -> ChainDriveModel.create(c, mat, true))
                    .blockstate(NonNullBiConsumer.noop())
                    .item()
                    .transform(GTItems.unificationItem(chainGearshift, mat))
                    .model(NonNullBiConsumer.noop()).build()
                    .register();
            CHAIN_GEARSHIFT_BUILDER.put(chainGearshift, mat, gearshift);
        }
        CHAIN_DRIVES = CHAIN_DRIVE_BUILDER.build();
        CHAIN_GEARSHIFTS = CHAIN_GEARSHIFT_BUILDER.build();
    }
}

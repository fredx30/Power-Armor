package com.portingdeadmods.power_armor.datagen.data;

import com.portingdeadmods.power_armor.registries.PABlocks;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class EMBlockLootTableProvider extends BlockLootSubProvider {
    private final Set<Block> knownBlocks = new ReferenceOpenHashSet<>();

    public EMBlockLootTableProvider(LootTableSubProvider.Context context) {
        super(Set.of(), FeatureFlags.VANILLA_SET, context);
    }

    @Override
    protected void generate() {
        dropSelf(PABlocks.MACHINE_FRAME.get());
        dropSelf(PABlocks.COMPRESSOR.get());
        dropSelf(PABlocks.ARMOR_MODIFICATION_TABLE.get());
    }

    @Override
    public @NotNull Set<Block> getKnownBlocks() {
        return knownBlocks;
    }

    @Override
    protected void add(@NotNull Block block, @NotNull LootTable.Builder table) {
        super.add(block, table);
        knownBlocks.add(block);
    }

}

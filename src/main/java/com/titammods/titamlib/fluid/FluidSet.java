package com.titammods.titamlib.fluid;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.LavaFluid;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class FluidSet {

    public record Registers(DeferredRegister<FluidType> types, DeferredRegister<Fluid> fluids,
                            DeferredRegister.Blocks blocks, DeferredRegister.Items items) {}

    public final DeferredHolder<FluidType, FluidType> type;
    public final DeferredHolder<Fluid, Source> source;
    public final DeferredHolder<Fluid, Flowing> flowing;
    public final DeferredBlock<LiquidBlock> block;
    public final DeferredItem<BucketItem> bucket;

    public FluidSet(Registers registers, String name, String flowingName,
                    Supplier<? extends FluidType> type, int lightLevel) {
        this.type = registers.types().register(name, type);
        this.source = registers.fluids().register(name, () -> new Source(this));
        this.flowing = registers.fluids().register(flowingName, () -> new Flowing(this));
        this.block = registers.blocks().register(name + "_block", id ->
                new LiquidBlock(
                        this.source.get(),
                        BlockBehaviour.Properties.of()
                                .setId(ResourceKey.create(Registries.BLOCK, id))
                                .noCollision()
                                .replaceable()
                                .randomTicks()
                                .strength(100.0F)
                                .lightLevel(state -> lightLevel)
                                .pushReaction(PushReaction.DESTROY)
                                .noLootTable()
                                .liquid()
                                .sound(SoundType.EMPTY)));
        this.bucket = registers.items().register(name + "_bucket", id ->
                new BucketItem(
                        this.source.get(),
                        new Item.Properties()
                                .setId(ResourceKey.create(Registries.ITEM, id))
                                .craftRemainder(Items.BUCKET)
                                .stacksTo(1)));
    }

    public abstract static class Base extends LavaFluid {

        protected final FluidSet set;

        protected Base(FluidSet set) {
            this.set = set;
        }

        public FluidSet set() {
            return set;
        }

        @Override
        public FluidType getFluidType() {
            return set.type.get();
        }

        @Override
        public Fluid getFlowing() {
            return set.flowing.get();
        }

        @Override
        public Fluid getSource() {
            return set.source.get();
        }

        @Override
        public BucketItem getBucket() {
            return set.bucket.get();
        }

        @Override
        public BlockState createLegacyBlock(FluidState state) {
            return set.block.get().defaultBlockState()
                    .setValue(LiquidBlock.LEVEL, FlowingFluid.getLegacyLevel(state));
        }

        @Override
        public boolean isSame(Fluid other) {
            return other == set.source.get() || other == set.flowing.get();
        }
    }

    public static class Source extends Base {

        public Source(FluidSet set) {
            super(set);
        }

        @Override
        public boolean isSource(FluidState state) {
            return true;
        }

        @Override
        public int getAmount(FluidState state) {
            return 8;
        }
    }

    public static class Flowing extends Base {

        public Flowing(FluidSet set) {
            super(set);
        }

        @Override
        public boolean isSource(FluidState state) {
            return false;
        }

        @Override
        public int getAmount(FluidState state) {
            return state.getValue(FlowingFluid.LEVEL);
        }

        @Override
        protected void createFluidStateDefinition(StateDefinition.Builder<Fluid, FluidState> builder) {
            super.createFluidStateDefinition(builder);
            builder.add(FlowingFluid.LEVEL);
        }
    }
}

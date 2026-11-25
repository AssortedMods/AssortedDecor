package com.grim3212.assorted.colorizer.common.blocks.colorizer;

import com.grim3212.assorted.colorizer.api.colorizer.IColorizer;
import com.grim3212.assorted.colorizer.common.blocks.blockentity.ColorizerBlockEntity;
import com.grim3212.assorted.lib.core.block.ExtraPropertyBlock;
import com.grim3212.assorted.lib.core.block.effects.ServerEffectUtils;
import com.grim3212.assorted.lib.util.NBTHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class ColorizerBlock extends ExtraPropertyBlock implements IColorizer, EntityBlock {

    public ColorizerBlock(Properties props) {
        super(props);
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter reader, BlockPos pos, CollisionContext context) {
        BlockState stored = this.getStoredState(reader, pos);
        return !stored.isAir() ? stored.getVisualShape(reader, pos, context) : super.getVisualShape(state, reader, pos, context);
    }

    // NeoForge deprecates this in favour of its IBlockExtension overload, which defaults to calling
    // it, so overriding this one is what answers pick block on both loaders.
    @SuppressWarnings("deprecation")
    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        ItemStack itemstack = new ItemStack(this);
        NBTHelper.putTag(itemstack, "stored_state", NbtUtils.writeBlockState(Blocks.AIR.defaultBlockState()));
        return itemstack;
    }

    /** Public, as {@link IColorizer} declares it; see {@link IColorizer#storedPropagatesSkylightDown}. */
    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return this.storedPropagatesSkylightDown(level, pos, super.propagatesSkylightDown(state, level, pos));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ColorizerBlockEntity(pos, state);
    }

    /** ExtraPropertyBlock's own answer would win over the interface default, so hand it on by hand. */
    @Override
    public int getLightEmission(BlockState state, BlockGetter world, BlockPos pos) {
        return IColorizer.super.getLightEmission(state, world, pos);
    }

    @Override
    public float getFriction(BlockState state, LevelReader levelReader, BlockPos pos, @Nullable Entity entity) {
        BlockState stored = this.getStoredState(levelReader, pos);
        return stored.isAir() ? state.getBlock().getFriction() : stored.getBlock().getFriction();
    }

    // NeoForge deprecates BlockState#getSoundType() for its level-aware overload, which only exists in its patched jar; common builds against vanilla, so this is the only accessor.
    @SuppressWarnings("deprecation")
    @Override
    public SoundType getSoundType(BlockState state, LevelReader levelReader, BlockPos pos, @Nullable Entity entity) {
        BlockState stored = this.getStoredState(levelReader, pos);
        return stored.isAir() ? state.getSoundType() : stored.getSoundType();
    }

    @Override
    public boolean addLandingEffects(BlockState state1, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
        return ServerEffectUtils.addLandingEffects(this.getStoredState(level, pos), level, entity, numberOfParticles);
    }

    @Override
    public boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
        return ServerEffectUtils.addRunningEffects(this.getStoredState(level, pos), level, entity);
    }
}

package com.grim3212.assorted.displays.common.blocks.blockentity;

import com.grim3212.assorted.displays.Constants;
import com.grim3212.assorted.displays.api.DisplaysTags;
import com.grim3212.assorted.displays.common.helpers.CageLogic;
import com.grim3212.assorted.displays.common.inventory.CageContainer;
import com.grim3212.assorted.lib.core.inventory.IInventoryBlockEntity;
import com.grim3212.assorted.lib.core.inventory.IPlatformInventoryStorageHandler;
import com.grim3212.assorted.lib.core.inventory.impl.ItemStackStorageHandler;
import com.grim3212.assorted.lib.core.inventory.locking.StorageUtil;
import com.grim3212.assorted.lib.platform.Services;
import com.grim3212.assorted.lib.util.NBTHelper;
import net.minecraft.core.BlockPos;
import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.TypedDataComponent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.Function;


public class CageBlockEntity extends BlockEntity implements IInventoryBlockEntity, MenuProvider, Nameable {

    private static final String STORED_ENTITY = "StoredEntity";
    /** What isValidCage answers for a mob held in a tagged component rather than in custom data. */
    private static final String TAGGED_COMPONENT = "#cage_entity_data";

    private Entity cachedEntity;
    private Component customName;

    private final CageLogic cageLogic = new CageLogic(this);

    protected IPlatformInventoryStorageHandler platformInventoryStorageHandler;
    private final ItemStackStorageHandler storageHandler;

    public CageBlockEntity(BlockPos pos, BlockState state) {
        this(DisplaysBlockEntityTypes.CAGE.get(), pos, state);
    }

    public CageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);

        this.storageHandler = new ItemStackStorageHandler(1) {
            @Override
            public int getSlotLimit(int slot) {
                return 1;
            }

            @Override
            public boolean isItemValid(int slot, @NotNull ItemStack stack) {
                return isValidCage(stack) != null;
            }

            @Override
            public void onContentsChanged(int slot) {
                CageBlockEntity.this.setChanged();
            }

            @Override
            public boolean stillValid(Player player) {
                if (CageBlockEntity.this.level.getBlockEntity(CageBlockEntity.this.worldPosition) != CageBlockEntity.this) {
                    return false;
                } else {
                    return player.distanceToSqr((double) CageBlockEntity.this.worldPosition.getX() + 0.5D, (double) CageBlockEntity.this.worldPosition.getY() + 0.5D, (double) CageBlockEntity.this.worldPosition.getZ() + 0.5D) <= 64.0D;
                }
            }
        };
    }

    @Override
    public IPlatformInventoryStorageHandler getStorageHandler() {
        if (this.platformInventoryStorageHandler == null) {
            this.platformInventoryStorageHandler = this.createStorageHandler();
        }

        return this.platformInventoryStorageHandler;
    }

    public IPlatformInventoryStorageHandler createStorageHandler() {
        return Services.INVENTORY.createStorageInventoryHandler(this.storageHandler);
    }

    public ItemStackStorageHandler getItemStackStorageHandler() {
        return this.storageHandler;
    }

    @Override
    public AbstractContainerMenu createMenu(int windowId, Inventory playerInventory, Player playerEntity) {
        return new CageContainer(windowId, playerInventory, this.storageHandler);
    }

    public CageLogic getCageLogic() {
        return cageLogic;
    }

    public void clientTick() {
        this.cageLogic.clientTick();
    }

    public void serverTick() {
        this.cageLogic.serverTick();
    }

    public void setCustomName(Component name) {
        this.customName = name;
    }

    @Override
    public Component getName() {
        return this.customName != null ? this.customName : this.getDefaultName();
    }

    @Override
    public Component getDisplayName() {
        return this.getName();
    }

    @Override
    public Component getCustomName() {
        return this.customName;
    }

    protected Component getDefaultName() {
        return Component.translatable(Constants.MOD_ID + ".container.cage");
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (this.platformInventoryStorageHandler != null) {
            this.platformInventoryStorageHandler.invalidate();
        }
        this.cachedEntity = null;
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storageHandler.deserialize(tag.getCompound("Inventory"), registries);
        this.customName = tag.contains("CustomName", Tag.TAG_STRING) ? parseCustomNameSafe(tag.getString("CustomName"), registries) : null;

        this.cachedEntity = null;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);

        CompoundTag inventory = new CompoundTag();
        this.storageHandler.serialize(inventory, registries);
        tag.put("Inventory", inventory);
        if (this.customName != null) {
            tag.putString("CustomName", Component.Serializer.toJson(this.customName, registries));
        }
    }

    /** Drops the caged stack, from {@code CageBlock#onRemove} while this still exists. */
    public void onBlockRemoved(Level level, BlockPos pos) {
        StorageUtil.dropContents(level, pos, this.storageHandler);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        this.cachedEntity = null;
        super.setChanged();
        this.level.sendBlockUpdated(this.getBlockPos(), this.getBlockState(), this.getBlockState(), 3);
        this.getCachedEntity();
    }

    public Entity getCachedEntity() {
        if (this.cachedEntity == null) {
            ItemStack stack = this.storageHandler.getStackInSlot(0);
            if (!stack.isEmpty()) {
                String tag = isValidCage(stack);
                if (tag != null) {
                    this.storeEntity(stack, tag);
                }
            }
        }
        return this.cachedEntity;
    }

    /**
     * Builds the caged mob. It is only ever drawn, never added to a level. An entity takes its id
     * from a counter as it is constructed on 1.21.1, so a display entity needs no marking, the same
     * as the one a spawner draws.
     */
    private void storeEntity(ItemStack stack, String tag) {
        if (stack.getItem() instanceof SpawnEggItem egg) {
            // Spawn eggs carry their entity in the ENTITY_DATA component, not in stack NBT
            Entity ent = egg.getType(stack).create(this.level);
            if (ent != null) {
                this.cachedEntity = ent;
                return;
            }
        }

        this.cachedEntity = faceForward(EntityType.loadEntityRecursive(entityData(stack, tag), this.level, Function.identity()));
    }

    /** A loaded mob keeps the way it faced but its body and head start a frame behind at zero, which draws as a twitch. */
    private static Entity faceForward(Entity entity) {
        if (entity == null) {
            return null;
        }
        entity.moveTo(entity.getX(), entity.getY(), entity.getZ(), 0.0F, 0.0F);
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = living.yBodyRotO = 0.0F;
            living.yHeadRot = living.yHeadRotO = 0.0F;
        }
        return entity;
    }

    private static CompoundTag entityData(ItemStack stack, String tag) {
        return TAGGED_COMPONENT.equals(tag) ? taggedEntityData(stack).orElseGet(CompoundTag::new) : NBTHelper.getTag(stack, tag);
    }

    /** The mob in a component tagged #cage_entity_data, saved the way the stack itself would save it. */
    private static Optional<CompoundTag> taggedEntityData(ItemStack stack) {
        for (TypedDataComponent<?> component : stack.getComponents()) {
            if (BuiltInRegistries.DATA_COMPONENT_TYPE.wrapAsHolder(component.type()).is(DisplaysTags.DataComponents.CAGE_ENTITY_DATA)) {
                Optional<CompoundTag> entity = encode(component).filter(data -> data.contains("id"));
                if (entity.isPresent()) {
                    return entity;
                }
            }
        }
        return Optional.empty();
    }

    private static <T> Optional<CompoundTag> encode(TypedDataComponent<T> component) {
        Codec<T> codec = component.type().codec();
        if (codec == null) {
            return Optional.empty();
        }
        return codec.encodeStart(NbtOps.INSTANCE, component.value()).result().filter(CompoundTag.class::isInstance).map(CompoundTag.class::cast);
    }

    public static String isValidCage(ItemStack stack) {
        if (stack.getItem() instanceof SpawnEggItem) {
            return "EntityTag";
        }

        if (taggedEntityData(stack).isPresent()) {
            return TAGGED_COMPONENT;
        }

        if (!stack.is(DisplaysTags.Items.CAGE_SUPPORTED)) {
            return null;
        }

        if (NBTHelper.hasTag(stack, STORED_ENTITY)) {
            return STORED_ENTITY;
        }

        if (NBTHelper.hasTag(stack, "EntityTag")) {
            return "EntityTag";
        }

        return null;
    }
}

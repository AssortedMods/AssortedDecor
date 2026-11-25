package com.grim3212.assorted.hangeables.common.blocks.blockentity;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.DynamicOps;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class NeonSignBlockEntity extends BlockEntity {

    public static final MutableComponent EMPTY = Component.literal("");

    public MutableComponent[] signText = new MutableComponent[]{EMPTY, EMPTY, EMPTY, EMPTY};
    private UUID owner;
    public int mode = 0;

    public NeonSignBlockEntity(BlockEntityType<?> tileEntityTypeIn, BlockPos pos, BlockState state) {
        super(tileEntityTypeIn, pos, state);
    }

    public NeonSignBlockEntity(BlockPos pos, BlockState state) {
        super(HangeablesBlockEntityTypes.NEON_SIGN.get(), pos, state);
    }

    public MutableComponent getText(int line) {
        return this.signText[line];
    }

    public void setText(int line, MutableComponent signText) {
        this.signText[line] = signText;
    }

    public void setOwner(Entity newOwner) {
        this.owner = newOwner.getUUID();
    }

    public Entity getOwner() {
        return this.owner != null && this.level instanceof ServerLevel ? ((ServerLevel) this.level).getEntity(this.owner) : null;
    }

    public boolean executeCommand(Player playerIn) {
        for (Component itextcomponent : this.signText) {
            Style style = itextcomponent == null ? null : itextcomponent.getStyle();
            ClickEvent click = style == null ? null : style.getClickEvent();
            if (click != null && click.getAction() == ClickEvent.Action.RUN_COMMAND) {
                this.level.getServer().getCommands().performPrefixedCommand(this.getCommandSource((ServerPlayer) playerIn), click.getValue());
            }
        }

        return true;
    }

    public CommandSourceStack getCommandSource(@Nullable ServerPlayer playerIn) {
        ServerLevel level = (ServerLevel) this.level;
        // Permission level 2, a game master's, as vanilla's signs run their commands with.
        String name = playerIn == null ? "Sign" : playerIn.getName().getString();
        Component displayName = playerIn == null ? Component.literal("Sign") : playerIn.getDisplayName();
        return new CommandSourceStack(CommandSource.NULL, Vec3.atCenterOf(this.worldPosition), Vec2.ZERO, level, 2, name, displayName, level.getServer(), playerIn);
    }

    /** Only an operator may set a neon sign's data from an item, as for a vanilla sign: it can run commands. */
    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("Mode", this.mode);
        if (this.owner != null) {
            tag.putUUID("Owner", this.owner);
        }

        DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (int i = 0; i < 4; ++i) {
            final String key = "Text" + (i + 1);
            ComponentSerialization.CODEC.encodeStart(ops, this.signText[i]).result().ifPresent(text -> tag.put(key, text));
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        this.mode = tag.getInt("Mode");
        this.owner = tag.hasUUID("Owner") ? tag.getUUID("Owner") : null;

        DynamicOps<Tag> ops = registries.createSerializationContext(NbtOps.INSTANCE);
        for (int i = 0; i < 4; ++i) {
            Tag text = tag.get("Text" + (i + 1));
            Component line = text == null ? EMPTY : ComponentSerialization.CODEC.parse(ops, text).result().orElse(EMPTY);
            this.signText[i] = this.resolveLine(line);
        }
    }

    /**
     * Selectors and scores in a line are resolved against the sign itself, exactly like a vanilla sign does
     */
    private MutableComponent resolveLine(Component line) {
        if (this.level instanceof ServerLevel) {
            try {
                return ComponentUtils.updateForEntity(this.getCommandSource(null), line, null, 0);
            } catch (CommandSyntaxException commandsyntaxexception) {
                // fall through to the unresolved line
            }
        }

        return line.copy();
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}

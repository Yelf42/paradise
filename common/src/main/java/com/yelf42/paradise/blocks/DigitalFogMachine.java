package com.yelf42.paradise.blocks;

import com.mojang.serialization.MapCodec;
import com.yelf42.paradise.dimensions.WhitelistsSavedData;
import com.yelf42.paradise.dimensions.settings.ParadiseDimensionSettings;
import com.yelf42.paradise.registry.ModPackets;
import com.yelf42.paradise.util.ParadiseDimensionUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class DigitalFogMachine extends Block {

    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final VoxelShape EAST_WEST_SHAPE = Block.box(2.0F, 0.0F, 4.0F, 14.0F, 16.0F, 12.0F);
    public static final VoxelShape NORTH_SOUTH_SHAPE = Block.box(4.0F, 0.0F, 2.0F, 12.0F, 16.0F, 14.0F);
    public static final MapCodec<DigitalFogMachine> CODEC = simpleCodec(DigitalFogMachine::new);

    public DigitalFogMachine(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public MapCodec<DigitalFogMachine> codec() {
        return CODEC;
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        boolean digital = ParadiseDimensionUtil.isParadiseDimension(context.getLevel());
        if (!digital) return null;
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (state.getValue(FACING) == Direction.NORTH || state.getValue(FACING) == Direction.SOUTH) {
            return NORTH_SOUTH_SHAPE;
        }
        return EAST_WEST_SHAPE;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.getX() + 0.5 + random.nextDouble() * 0.2 - 0.1, pos.getY() + 1.3, pos.getZ() + 0.5 + random.nextDouble() * 0.2 - 0.1, 0.0F, 0.07, 0.0F);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            openScreen(serverPlayer, serverLevel);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public boolean openScreen(ServerPlayer serverPlayer, ServerLevel serverLevel) {

        ParadiseDimensionSettings paradiseDimensionSettings = ParadiseDimensionUtil.getSettings(serverLevel);
        if (paradiseDimensionSettings == null) return false;

        ParadiseDimensionSettings defaults = ParadiseDimensionUtil.getDefaultSettings(serverLevel);
        if (defaults == null) return false;

        ResourceLocation dimId = serverLevel.dimension().location();
        if (!paradiseDimensionSettings.gameplaySettings().canWhitelist()) return false;

        WhitelistsSavedData whitelistsSavedData = WhitelistsSavedData.getOrCreate(serverLevel.getServer().overworld());
        if (!whitelistsSavedData.isWhitelisted(dimId, serverPlayer.getName().getString()) && !serverPlayer.isCreative()) {
            serverPlayer.displayClientMessage(Component.translatable("gui.paradise.teleport.not_whitelisted").withStyle(ChatFormatting.RED), true);
            return false;
        }

        ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(
                new ModPackets.OpenFogSettingsPayload(dimId, paradiseDimensionSettings.visualSettings(), defaults.visualSettings()));
        serverPlayer.connection.send(packet);

        return true;
    }

    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
}

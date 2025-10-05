package com.kryeit.tasks.tasks;

import com.kryeit.tasks.MinecraftServerSupplier;
import com.simibubi.create.content.contraptions.actors.psi.PortableFluidInterfaceBlockEntity;
import com.simibubi.create.content.contraptions.actors.psi.PortableItemInterfaceBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;

public class TaskContainerUtil {

    public static BlockEntity getContainer(BlockPos pos) {
        Level level = MinecraftServerSupplier.getServer().overworld();

        BlockEntity be = level.getBlockEntity(pos);
        return isValid(be) ? be : null;
    }

    public static boolean isValid(BlockEntity be) {

        return be instanceof ChestBlockEntity
                || be instanceof BarrelBlockEntity
                || be instanceof PortableFluidInterfaceBlockEntity
                || be instanceof PortableItemInterfaceBlockEntity;
    }

    public static boolean isFluidContainer(BlockEntity be) {
        return be instanceof PortableFluidInterfaceBlockEntity;
    }
}

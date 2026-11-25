package com.grim3212.assorted.buildingblocks.common.blocks.building;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/** One shape turned to each horizontal facing or axis; 1.21.1's {@link Shapes} has no rotation of its own. */
public final class HorizontalShapes {

    private HorizontalShapes() {
    }

    /** {@code north} as given, and turned clockwise (seen from above) for east, south and west. */
    public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape north) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        VoxelShape shape = north;
        for (Direction facing : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            shapes.put(facing, shape);
            shape = clockwise(shape);
        }
        return shapes;
    }

    /** {@code zAxis} along Z, and turned a quarter for X. */
    public static Map<Direction.Axis, VoxelShape> rotateHorizontalAxis(VoxelShape zAxis) {
        Map<Direction.Axis, VoxelShape> shapes = new EnumMap<>(Direction.Axis.class);
        shapes.put(Direction.Axis.Z, zAxis);
        shapes.put(Direction.Axis.X, clockwise(zAxis));
        return shapes;
    }

    private static VoxelShape clockwise(VoxelShape shape) {
        VoxelShape turned = Shapes.empty();
        for (AABB box : shape.toAabbs()) {
            turned = Shapes.or(turned, Shapes.box(1.0 - box.maxZ, box.minY, box.minX, 1.0 - box.minZ, box.maxY, box.maxX));
        }
        return turned.optimize();
    }
}

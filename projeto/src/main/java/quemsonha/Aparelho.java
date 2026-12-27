package quemsonha;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Um objeto da historia: tem um lado (para onde fica de frente) e um estado de 0 a 3 (pote vazio ou cheio, cama baguncada ou arrumada...). */
public class Aparelho extends Block {
	public static final DirectionProperty LADO = BlockStateProperties.HORIZONTAL_FACING;
	public static final IntegerProperty N = IntegerProperty.create("n", 0, 3);
	private final VoxelShape[] formas = new VoxelShape[4];
	private final boolean solido;

	/** forma: x1 y1 z1 x2 y2 z2, com a frente para o sul */
	public Aparelho(Properties p, boolean solido, double... f) {
		super(p);
		this.solido = solido;
		registerDefaultState(stateDefinition.any().setValue(LADO, Direction.SOUTH).setValue(N, 0));
		for (Direction d : Direction.Plane.HORIZONTAL)
			formas[d.get2DDataValue()] = switch (d) {
				case WEST -> Block.box(16 - f[5], f[1], f[0], 16 - f[2], f[4], f[3]);
				case NORTH -> Block.box(16 - f[3], f[1], 16 - f[5], 16 - f[0], f[4], 16 - f[2]);
				case EAST -> Block.box(f[2], f[1], 16 - f[3], f[5], f[4], 16 - f[0]);
				default -> Block.box(f[0], f[1], f[2], f[3], f[4], f[5]);
			};
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
		b.add(LADO, N);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext c) {
		return defaultBlockState().setValue(LADO, c.getHorizontalDirection().getOpposite());
	}

	@Override
	protected VoxelShape getShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) {
		return formas[s.getValue(LADO).get2DDataValue()];
	}

	@Override
	protected VoxelShape getCollisionShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) {
		return solido ? getShape(s, m, p, c) : Shapes.empty();
	}

	@Override
	protected VoxelShape getOcclusionShape(BlockState s, BlockGetter m, BlockPos p) {
		return Shapes.empty();
	}

	/** a cortina: fechada, nao deixa o sol entrar */
	public static class Cortina extends Aparelho {
		public Cortina(Properties p) {
			super(p, false, 0, 0, 0, 16, 16, 3);
		}

		@Override
		protected int getLightBlock(BlockState s, BlockGetter m, BlockPos p) {
			return s.getValue(N) == 0 ? 15 : 0;
		}

		@Override
		protected boolean propagatesSkylightDown(BlockState s, BlockGetter m, BlockPos p) {
			return s.getValue(N) != 0;
		}
	}

	/** o chuveiro: so o piso ocupa lugar; o cano e a ducha nao batem na cabeca (1 = ducha, 2 = so o piso, 3 = cano) */
	public static class Chuveiro extends Aparelho {
		public Chuveiro(Properties p) {
			super(p, true, 0, 0, 0, 16, 1.4, 16);
		}

		@Override
		protected VoxelShape getCollisionShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) {
			return s.getValue(N) % 2 == 0 ? super.getCollisionShape(s, m, p, c) : Shapes.empty();
		}
	}

	/** o box do banheiro: so o piso e o vidro ocupam lugar, entao da para entrar */
	public static class Box extends Aparelho {
		public Box(Properties p) {
			super(p, true, 0, 0, 15, 16, 16, 16);
		}

		@Override
		protected VoxelShape getShape(BlockState s, BlockGetter m, BlockPos p, CollisionContext c) {
			VoxelShape vidro = super.getShape(s, m, p, c);
			return s.getValue(N) == 0 ? Shapes.or(vidro, Block.box(0, 0, 0, 16, 1.4, 16)) : vidro;
		}
	}
}

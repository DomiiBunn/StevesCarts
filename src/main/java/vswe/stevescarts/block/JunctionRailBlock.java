package vswe.stevescarts.block;

import com.mojang.serialization.MapCodec;

public class JunctionRailBlock extends ImplementedRailBlock {

	public static final MapCodec<JunctionRailBlock> CODEC = simpleCodec(JunctionRailBlock::new);

	public JunctionRailBlock(Properties settings) {
		super(settings);
	}

	@Override
	public MapCodec<JunctionRailBlock> codec() {
		return CODEC;
	}
}

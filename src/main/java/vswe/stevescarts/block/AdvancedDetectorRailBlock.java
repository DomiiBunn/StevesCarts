package vswe.stevescarts.block;

import com.mojang.serialization.MapCodec;

public class AdvancedDetectorRailBlock extends ImplementedRailBlock {

	public static final MapCodec<AdvancedDetectorRailBlock> CODEC = simpleCodec(AdvancedDetectorRailBlock::new);

	public AdvancedDetectorRailBlock(Properties settings) {
		super(settings);
	}

	@Override
	public MapCodec<AdvancedDetectorRailBlock> codec() {
		return CODEC;
	}
}

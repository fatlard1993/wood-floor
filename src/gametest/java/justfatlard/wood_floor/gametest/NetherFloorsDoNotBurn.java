package justfatlard.wood_floor.gametest;

import justfatlard.pandorical.gametest.Smoke;
import justfatlard.wood_floor.Main;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Each floor takes fire the way the wood it is cut from does. Lava sets a plank floor alight, as it
 * does oak planks; the Crimson and Warped floors, plank and stem alike, are no more lit by lava nor
 * caught by fire than vanilla's crimson and warped planks and stems.
 */
public final class NetherFloorsDoNotBurn implements FabricClientGameTest {

	@Override
	public void runTest(ClientGameTestContext context) {
		if (!Smoke.full()) return;

		// The overworld floors burn, so a floor that does not is a choice and not a broken check.
		for (Block floor : new Block[] {Main.OAK_FLOOR, Main.OAK_LOG_TOP_FLOOR}) {
			check(Blocks.OAK_PLANKS.defaultBlockState().ignitedByLava() && floor.defaultBlockState().ignitedByLava(),
				floor + " is not lit by lava, as oak planks are");
			check(burns(floor) > 0, floor + " does not burn, as oak planks do");
		}

		netherLike(Main.CRIMSON_FLOOR, Blocks.CRIMSON_PLANKS);
		netherLike(Main.WARPED_FLOOR, Blocks.WARPED_PLANKS);
		netherLike(Main.CRIMSON_STEM_TOP_FLOOR, Blocks.CRIMSON_STEM);
		netherLike(Main.WARPED_STEM_TOP_FLOOR, Blocks.WARPED_STEM);

		// Each floor sounds like the wood it is cut from: vanilla's own block is the measure.
		soundsLike(Main.OAK_FLOOR, Blocks.OAK_PLANKS);
		soundsLike(Main.CRIMSON_FLOOR, Blocks.CRIMSON_PLANKS);
		soundsLike(Main.WARPED_FLOOR, Blocks.WARPED_PLANKS);
		soundsLike(Main.CRIMSON_STEM_TOP_FLOOR, Blocks.CRIMSON_STEM);
		soundsLike(Main.WARPED_STEM_TOP_FLOOR, Blocks.WARPED_STEM);
		soundsLike(Main.CHERRY_FLOOR, Blocks.CHERRY_PLANKS);
		soundsLike(Main.CHERRY_LOG_TOP_FLOOR, Blocks.CHERRY_LOG);
		soundsLike(Main.BAMBOO_FLOOR, Blocks.BAMBOO_PLANKS);
		soundsLike(Main.BAMBOO_MOSAIC_FLOOR, Blocks.BAMBOO_MOSAIC);
	}

	/** Neither lit by lava nor burning, as the vanilla nether wood it is cut from is neither. */
	private static void netherLike(Block floor, Block wood) {
		check(!wood.defaultBlockState().ignitedByLava(), wood + " is lit by lava now: this test's premise has changed");
		check(!floor.defaultBlockState().ignitedByLava(), floor + " is lit by lava, as " + wood + " is not");
		check(burns(floor) == 0, floor + " burns at " + burns(floor) + ", as " + wood + " does not burn");
	}

	private static void soundsLike(Block floor, Block wood) {
		check(floor.defaultBlockState().getSoundType() == wood.defaultBlockState().getSoundType(),
			floor + " does not sound like " + wood);
	}

	private static int burns(Block block) {
		FlammableBlockRegistry.Entry entry = FlammableBlockRegistry.getDefaultInstance().get(block);
		return entry == null ? 0 : entry.getBurnOdds();
	}

	private static void check(boolean ok, String complaint) {
		if (!ok) throw new AssertionError(complaint);
	}
}

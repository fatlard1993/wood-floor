package justfatlard.wood_floor.gametest;

import justfatlard.pandorical.gametest.CreativePlacing;
import justfatlard.pandorical.gametest.Smoke;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/**
 * Every floor sits in Building Blocks beside its own wood: a plank floor straight after that wood's
 * slab (bamboo's two after the mosaic slab), a log top floor straight after its stripped wood or
 * hyphae. No tab of their own.
 */
public final class CreativeTabPlacing implements FabricClientGameTest {
	private static final String MOD_ID = "wood-floor-justfatlard";

	@Override
	public void runTest(ClientGameTestContext context) {
		Smoke.run(context, MOD_ID, session -> {
			CreativePlacing placing = CreativePlacing.check(session, MOD_ID);
			for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "pale_oak", "poplar"}) {
				placing.after(CreativeModeTabs.BUILDING_BLOCKS, vanilla("stripped_" + wood + "_wood"), floor(wood + "_log_top_floor"));
				placing.after(CreativeModeTabs.BUILDING_BLOCKS, vanilla(wood + "_slab"), floor(wood + "_floor"));
			}
			placing.after(CreativeModeTabs.BUILDING_BLOCKS, Items.BAMBOO_MOSAIC_SLAB, floor("bamboo_floor"), floor("bamboo_mosaic_floor"));
			placing.after(CreativeModeTabs.BUILDING_BLOCKS, Items.STRIPPED_CRIMSON_HYPHAE, floor("crimson_stem_top_floor"));
			placing.after(CreativeModeTabs.BUILDING_BLOCKS, Items.CRIMSON_SLAB, floor("crimson_floor"));
			placing.after(CreativeModeTabs.BUILDING_BLOCKS, Items.STRIPPED_WARPED_HYPHAE, floor("warped_stem_top_floor"));
			placing.after(CreativeModeTabs.BUILDING_BLOCKS, Items.WARPED_SLAB, floor("warped_floor"));
			placing.verify();
		});
		System.out.println("[wood-floor test] PASSED CreativeTabPlacing");
	}

	private static Item floor(String name) {
		return item(Identifier.fromNamespaceAndPath(MOD_ID, name));
	}

	private static Item vanilla(String name) {
		return item(Identifier.withDefaultNamespace(name));
	}

	private static Item item(Identifier id) {
		return BuiltInRegistries.ITEM.getOptional(id).orElseThrow(() -> new AssertionError(id + " is not a registered item"));
	}
}

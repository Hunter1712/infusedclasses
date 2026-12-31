package com.hunter1712.infusedclasses;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The settle type is a data contract: the bonus is priced off what landed, so vanilla's
 * difficulty scaling must not scale it a second time, and no mitigation layer — armor,
 * effects, shields or protection enchantments — may price it a second time either.
 */
class SettleTypeTest {
	@Test
	void settleNeverScalesWithDifficulty() {
		InputStream in = SettleTypeTest.class.getResourceAsStream(
				"/data/infusedclasses/damage_type/settle.json");
		assertNotNull(in);
		JsonObject json = JsonParser.parseReader(
				new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();

		assertEquals("never", json.get("scaling").getAsString());
	}

	@Test
	void settleBypassesEveryMitigationLayer() {
		for (String tag : new String[] {"bypasses_armor", "bypasses_effects", "bypasses_shield",
				"bypasses_enchantments"}) {
			InputStream in = SettleTypeTest.class.getResourceAsStream(
					"/data/minecraft/tags/damage_type/" + tag + ".json");
			assertNotNull(in, () -> tag + " tag file ships with the mod");
			JsonObject json = JsonParser.parseReader(
					new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			boolean filed = false;
			for (com.google.gson.JsonElement v : json.getAsJsonArray("values")) {
				filed |= v.getAsString().equals("infusedclasses:settle");
			}
			assertTrue(filed, () -> "settle is filed under " + tag);
		}
	}
}

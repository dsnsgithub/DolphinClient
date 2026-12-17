/*
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient.
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 *
 * For more information, see the LICENSE file.
 */

package io.github.dolphinclient.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import com.google.gson.JsonObject;
import io.github.dolphinclient.config.options.OptionCategory;
import io.github.dolphinclient.config.options.BooleanOption;
import io.github.dolphinclient.config.options.ColorOption;
import io.github.dolphinclient.config.options.GraphicsOption;
import io.github.dolphinclient.config.options.IntegerOption;
import io.github.dolphinclient.config.profiles.ProfileFile;
import io.github.dolphinclient.config.value.Color;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class ProfileConfigManagerTest {
	private final OptionCategory root = OptionCategory.create("config");
	private final BooleanOption animation = new BooleanOption("blockHitting", true);
	private final BooleanOption general = new BooleanOption("customWindowTitle", true);

	private ProfileConfigManager manager(Path file) {
		var animations = OptionCategory.create("dolphinclient-oldanimations");
		var blocking = OptionCategory.create("blockingItemUsing");
		blocking.add(animation);
		animations.add(blocking);
		root.add(animations);
		root.add(general);
		return new ProfileConfigManager(file, root);
	}

	@Test
	void savesAndReloadsGeneralAndAnimationsInOneFile(@TempDir Path temp) throws Exception {
		var file = temp.resolve("Default.json");
		var manager = manager(file);
		animation.set(false);
		general.set(false);
		manager.save();
		try (var files = Files.list(temp)) {
			assertEquals(List.of(file), files.toList());
		}
		assertTrue(Files.readString(file).contains("dolphinclient-oldanimations"));
		animation.set(true);
		general.set(true);
		manager.load();
		assertFalse(animation.get());
		assertFalse(general.get());
	}

	@Test
	void switchesProfilesWithoutLeakingMissingAnimationCategory(@TempDir Path temp) throws Exception {
		var first = temp.resolve("First.json");
		var second = temp.resolve("Second.json");
		var manager = manager(first);
		animation.set(false);
		manager.save();
		Files.createDirectories(second.getParent());
		Files.writeString(second, "{\"name\":\"Second\",\"current\":false,\"config\":{\"customWindowTitle\":\"false\"}}");
		manager.setFile(second);
		manager.load();
		assertTrue(animation.get());
		assertFalse(general.get());
		manager.setFile(first);
		manager.load();
		assertFalse(animation.get());
		assertTrue(general.get());
	}

	@Test
	void missingCategoryUsesBundledProfileDefaults(@TempDir Path temp) throws Exception {
		var fastGrass = new BooleanOption("fastGrass", true);
		var models = OptionCategory.create("models");
		models.add(fastGrass);
		var resources = OptionCategory.create("resources");
		resources.add(models);
		var animations = OptionCategory.create("dolphinclient-oldanimations");
		animations.add(resources);
		var bundledRoot = OptionCategory.create("config");
		bundledRoot.add(animations);
		var manager = new ProfileConfigManager(temp.resolve("Empty.json"), bundledRoot);
		manager.load();
		assertFalse(fastGrass.get());

		var saved = new JsonObject();
		var savedConfig = new JsonObject();
		var savedAnimations = new JsonObject();
		var savedResources = new JsonObject();
		var savedModels = new JsonObject();
		savedModels.addProperty("fastGrass", "true");
		savedResources.add("models", savedModels);
		savedAnimations.add("resources", savedResources);
		savedConfig.add("dolphinclient-oldanimations", savedAnimations);
		saved.add("config", savedConfig);
		Files.writeString(temp.resolve("Saved.json"), saved.toString());
		fastGrass.set(false);
		manager.setFile(temp.resolve("Saved.json"));
		manager.load();
		assertTrue(fastGrass.get());
	}

	@Test
	void newProfileUsesDefaults(@TempDir Path temp) {
		var manager = manager(temp.resolve("Default.json"));
		animation.set(false);
		general.set(false);
		manager.load();
		assertTrue(animation.get());
		assertTrue(general.get());
	}

	@Test
	void legacyValuesLoadWithoutInvokingWidgetCallbacks(@TempDir Path temp) throws Exception {
		var calls = new AtomicInteger();
		var toggle = new BooleanOption("enabled", false, value -> calls.incrementAndGet());
		var amount = new IntegerOption("amount", 1, 0, 10);
		var color = new ColorOption("color", new Color(0));
		var icon = new GraphicsOption("icon", 2, 3);
		icon.get().setPixelColor(1, 2, 0x8100FF60);
		var options = OptionCategory.create("test");
		options.add(toggle, amount, color, icon);
		var path = temp.resolve("Legacy.json");
		var manager = new ProfileConfigManager(path, options);

		var values = new JsonObject();
		values.addProperty("enabled", "true");
		values.addProperty("amount", "12");
		values.addProperty("color", "#8112AB56;true;2.0");
		values.addProperty("icon", icon.toSerializedValue());
		var metadata = new JsonObject();
		metadata.addProperty("preserved", true);
		ProfileFile.putSection(path, ProfileFile.CUSTOM_HUD, metadata);
		ProfileFile.putSection(path, ProfileFile.CONFIG, values);
		icon.setDefault();

		manager.load();
		assertTrue(toggle.get());
		assertEquals(0, calls.get());
		assertEquals(10, amount.get());
		assertEquals("#8112AB56;true;2.0", color.toSerializedValue());
		assertEquals(0x8100FF60, icon.get().getPixelColor(1, 2));
		manager.save();
		assertEquals(metadata, ProfileFile.section(path, ProfileFile.CUSTOM_HUD));
	}

	@Test
	void missingOptionInSavedCategoryUsesBundledDefault(@TempDir Path temp) throws Exception {
		var fastGrass = new BooleanOption("fastGrass", true);
		var animations = OptionCategory.create("dolphinclient-oldanimations");
		var resources = OptionCategory.create("resources");
		var models = OptionCategory.create("models");
		root.add(animations);
		animations.add(resources);
		resources.add(models);
		models.add(fastGrass);
		var path = temp.resolve("Partial.json");
		Files.writeString(path, """
			{"config":{"dolphinclient-oldanimations":{"resources":{"models":{"fastGrass":[]}}}}}
			""");

		new ProfileConfigManager(path, root).load();

		assertFalse(fastGrass.get());
	}
}

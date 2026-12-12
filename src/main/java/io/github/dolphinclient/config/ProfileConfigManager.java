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

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.dolphinclient.config.options.Option;
import io.github.dolphinclient.config.options.OptionCategory;
import io.github.dolphinclient.config.profiles.ProfileFile;
import io.github.dolphinclient.util.GsonHelper;

/** Loads one profile document, with per-option defaults from the bundled profile. */
public class ProfileConfigManager {
	private static final String BUNDLED_PROFILE = "assets/dolphinclient/default-profile.json";

	private final OptionCategory root;
	private Path file;

	public ProfileConfigManager(Path file, OptionCategory root) {
		this.file = file;
		this.root = root;
	}

	public void setFile(Path file) {
		this.file = file;
	}

	public OptionCategory getRoot() {
		return root;
	}

	public void load() {
		try {
			JsonObject defaults = readBundledDefaults();
			JsonElement config = ProfileFile.section(file, ProfileFile.CONFIG);
			apply(root, defaults, config instanceof JsonObject saved ? saved : new JsonObject());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private static JsonObject readBundledDefaults() throws IOException {
		try (var in = ProfileConfigManager.class.getClassLoader().getResourceAsStream(BUNDLED_PROFILE)) {
			if (in != null) {
				var reader = new InputStreamReader(in, StandardCharsets.UTF_8);
				JsonObject document = GsonHelper.GSON.fromJson(reader, JsonObject.class);
				if (document != null) {
					return child(document, ProfileFile.CONFIG);
				}
			}
			return new JsonObject();
		}
	}

	private static JsonObject child(JsonObject parent, String name) {
		return parent.get(name) instanceof JsonObject child ? child : new JsonObject();
	}

	private static void apply(OptionCategory category, JsonObject defaults, JsonObject saved) {
		category.getOptionMap().forEach((option, persistent) -> {
			if (persistent && !apply(option, saved.get(option.getName()))
				&& !apply(option, defaults.get(option.getName()))) {
				option.setDefault();
			}
		});
		category.getSubCategoryMap().forEach((sub, persistent) -> {
			if (persistent) {
				apply(sub, child(defaults, sub.getName()), child(saved, sub.getName()));
			}
		});
	}

	private static boolean apply(Option<?> option, JsonElement value) {
		if (value == null || !value.isJsonPrimitive()) {
			return false;
		}
		try {
			option.fromSerializedValue(value.getAsString());
			return true;
		} catch (IllegalArgumentException | IllegalStateException ignored) {
			return false;
		}
	}

	private static JsonObject serialize(OptionCategory category) {
		JsonObject result = new JsonObject();
		category.getSubCategoryMap().forEach((sub, persistent) -> {
			if (persistent) {
				JsonObject child = serialize(sub);
				if (!child.entrySet().isEmpty()) {
					result.add(sub.getName(), child);
				}
			}
		});
		category.getOptionMap().forEach((option, persistent) -> {
			if (persistent) {
				String value = option.toSerializedValue();
				if (value != null) {
					result.addProperty(option.getName(), value);
				}
			}
		});
		return result;
	}

	public void save() {
		try {
			ProfileFile.putSection(file, ProfileFile.CONFIG, serialize(root));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}
}

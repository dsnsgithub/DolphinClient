/*
 * Copyright © 2024 moehreag <moehreag@gmail.com> & Contributors
 *
 * This file is part of AxolotlClient.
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

package io.github.dolphinclient.modules.hud.gui.hud.simple;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

import io.github.dolphinclient.config.options.Option;
import io.github.dolphinclient.config.options.BooleanOption;
import io.github.dolphinclient.config.options.StringOption;
import io.github.dolphinclient.bridge.MinecraftClientBridge;
import io.github.dolphinclient.bridge.key.ClientKeybinding;
import io.github.dolphinclient.bridge.key.ClientKeys;
import io.github.dolphinclient.bridge.render.ClientRenderContext;
import io.github.dolphinclient.bridge.util.ClientI18n;
import io.github.dolphinclient.bridge.util.ClientIdentifier;
import io.github.dolphinclient.modules.hud.gui.entry.SimpleTextHudEntry;
import io.github.dolphinclient.util.options.ForceableBooleanOption;
import lombok.Getter;

/**
 * This implementation of Hud modules is based on KronHUD.
 * <a href="https://github.com/DarkKronicle/KronHUD">Github Link.</a>
 *
 * <p>License: GPL-3.0</p>
 */

public class ToggleSprintHud extends SimpleTextHudEntry {

	public static final ClientIdentifier ID = ClientIdentifier.of("kronhud", "togglesprint");
	public final ForceableBooleanOption toggleSneak = new ForceableBooleanOption("toggleSneak", true);
	private final BooleanOption toggleSprint = new BooleanOption("toggleSprint", true);
	private final BooleanOption randomPlaceholder = new BooleanOption("randomPlaceholder", false);
	private final StringOption placeholder = new StringOption("placeholder", "No keys pressed");
	private final BooleanOption hideInsteadOfPlaceholder = new BooleanOption("togglesprint.hide_instead_of_placeholder", true);

	private final ClientKeybinding sprintToggle = ClientKeybinding.create(ClientKeys.KEY_K, "key.toggleSprint");
	private final ClientKeybinding sneakToggle = ClientKeybinding.create(ClientKeys.KEY_I, "key.toggleSneak");

	@Getter
	private final BooleanOption sprintToggled = new BooleanOption("sprintToggled", false);
	@Getter
	private final BooleanOption sneakToggled = new BooleanOption("sneakToggled", false);

	private final List<String> texts = new ArrayList<>();
	private String text = "";

	public ToggleSprintHud() {
		super(100);
	}

	@Override
	public void init() {
		sprintToggle.br$registerOnConsumeClick(() -> sprintToggled.set(toggleSprint.get() && !sprintToggled.get()));
		sneakToggle.br$registerOnConsumeClick(() -> sneakToggled.set(toggleSneak.get() && !sneakToggled.get()));
	}

	@Override
	public List<Option<?>> getSaveOptions() {
		List<Option<?>> options = super.getSaveOptions();
		options.add(sprintToggled);
		options.add(sneakToggled);
		return options;
	}

	@Override
	public ClientIdentifier getId() {
		return ID;
	}

	@Override
	public boolean tickable() {
		return true;
	}

	@Override
	public List<Option<?>> getConfigurationOptions() {
		List<Option<?>> options = super.getConfigurationOptions();
		options.add(toggleSprint);
		options.add(toggleSneak);
		options.add(randomPlaceholder);
		options.add(placeholder);
		options.add(hideInsteadOfPlaceholder);
		return options;
	}

	@Override
	public void render(ClientRenderContext ctx, float delta) {
		if (hideInsteadOfPlaceholder.get() &&
			!client.br$getGameOptions().br$getSneakKeybind().br$isPressed() &&
			!client.br$getGameOptions().br$getSprintKeybind().br$isPressed() &&
			(!toggleSneak.get() || !sneakToggled.get()) && (!toggleSprint.get() || !sprintToggled.get())) {
			return;
		}

		super.render(ctx, delta);
	}

	@Override
	public String getValue() {
		if (client.br$getGameOptions().br$getSneakKeybind().br$isPressed()) {
			return ClientI18n.translate("sneaking_pressed");
		}

		if (client.br$getGameOptions().br$getSprintKeybind().br$isPressed()) {
			return ClientI18n.translate("sprinting_pressed");
		}

		if (toggleSneak.get() && sneakToggled.get()) {
			return ClientI18n.translate("sneaking_toggled");
		}

		if (toggleSprint.get() && sprintToggled.get()) {
			return ClientI18n.translate("sprinting_toggled");
		}
		return getPlaceholderValue();
	}

	private String getRandomPlaceholder() {
		if (Objects.equals(text, "")) {
			loadRandomPlaceholder();
		}
		return text;
	}

	private void loadRandomPlaceholder() {
		try (var reader = MinecraftClientBridge.getInstance().br$getResourceManager()
			.br$getResource(ClientIdentifier.of("texts/splashes.txt")).br$asReader()) {

			String string;
			while ((string = reader.readLine()) != null) {
				string = string.trim();
				if (!string.isEmpty()) {
					texts.add(string);
				}
			}

			text = texts.get(new Random().nextInt(texts.size()));
		} catch (Exception e) {
			text = "";
		}
	}

	@Override
	public String getPlaceholderValue() {
		return randomPlaceholder.get() ? getRandomPlaceholder() : placeholder.get();
	}
}

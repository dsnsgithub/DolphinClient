/*
 * Copyright © 2025 moehreag <moehreag@gmail.com> & Contributors
 * Copyright © 2026 DSNS <dominic@seung.dev>
 *
 * This file is part of DolphinClient, a fork of AxolotlClient.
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

package io.github.dolphinclient.modules.hypixel.bedwars;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

import io.github.dolphinclient.DolphinClientCommon;
import io.github.dolphinclient.config.options.Option;
import io.github.dolphinclient.config.options.BooleanOption;
import io.github.dolphinclient.config.options.EnumOption;
import io.github.dolphinclient.bridge.BridgeVersion;
import io.github.dolphinclient.bridge.item.ClientItem;
import io.github.dolphinclient.bridge.item.ClientItemStack;
import io.github.dolphinclient.bridge.item.ClientItems;
import io.github.dolphinclient.bridge.render.ClientRenderContext;
import io.github.dolphinclient.bridge.util.ClientIdentifier;
import io.github.dolphinclient.modules.hud.gui.component.DynamicallyPositionable;
import io.github.dolphinclient.modules.hud.gui.entry.BoxHudEntry;
import io.github.dolphinclient.modules.hud.gui.layout.AnchorPoint;
import io.github.dolphinclient.modules.hud.util.DefaultOptions;
import io.github.dolphinclient.util.ItemUtil;

public class ResourceOverlay extends BoxHudEntry implements DynamicallyPositionable {
	public final static ClientIdentifier ID = ClientIdentifier.of(DolphinClientCommon.MODID, "bedwars_resources");
	private static final List<ClientItem> RESOURCES = List.of(ClientItems.IRON_INGOT, ClientItems.GOLD_INGOT, ClientItems.DIAMOND, ClientItems.EMERALD);
	private static final Map<ClientItem, Integer> PLACEHOLDER = Map.of(
		ClientItems.IRON_INGOT, 43,
		ClientItems.GOLD_INGOT, 7,
		ClientItems.DIAMOND, 7,
		ClientItems.EMERALD, 4
	);
	private final BooleanOption renderWhenRelevant = new BooleanOption(ID.br$getPath() + ".renderWhenRelevant", true);
	private final BooleanOption hideIfEmpty = DefaultOptions.getHideIfEmpty();
	private final EnumOption<AnchorPoint> anchor = DefaultOptions.getAnchorPoint(this);
	private final BedwarsMod mod;

	public ResourceOverlay(BedwarsMod mod) {
		super(4 * 18 + 1, 18 + 1, true);
		this.mod = mod;
	}

	@Override
	public void render(ClientRenderContext context, float delta) {
		if (!renderWhenRelevant.get() || mod.inGame()) {
			if (hideIfEmpty.get() && RESOURCES.stream().mapToInt(s -> ItemUtil.getTotal(client, s)).noneMatch(i -> i > 0)) {
				return;
			}
			super.render(context, delta);
		}
	}

	@Override
	public void renderComponent(ClientRenderContext context, float delta) {
		draw(context, s -> ItemUtil.getTotal(client, s));
	}

	private void draw(ClientRenderContext context, Function<ClientItem, Integer> countFunction) {
		var pos = getContentPos();
		int x = pos.x() + 1;
		int y = pos.y() + 1;
		for (ClientItem item : RESOURCES) {
			int amount = countFunction.apply(item);
			final var stack = ClientItemStack.of(item, amount);
			if (amount > 0) {
				context.br$renderGuiItemModel(stack, x, y);
				context.br$renderGuiItemOverlay(stack, x, y, String.valueOf(amount), -1, true);
				x += 18;
			}
		}
	}

	@Override
	public void renderPlaceholderComponent(ClientRenderContext context, float delta) {
		if (BridgeVersion.is26OrLater()) {
			if (client.br$getWorld() == null) {
				var pos = getContentPos();
				context.br$drawCenteredString(getName(), pos.x() + getContentWidth() / 2, pos.y() + getContentHeight() / 2 - context.br$getFont().br$getFontHeight() / 2, -1);
				return;
			}
		}
		draw(context, PLACEHOLDER::get);
	}

	@Override
	public ClientIdentifier getId() {
		return ID;
	}

	@Override
	public List<Option<?>> getConfigurationOptions() {
		List<Option<?>> options = super.getConfigurationOptions();
		options.add(anchor);
		options.add(hideIfEmpty);
		options.add(renderWhenRelevant);
		return options;
	}

	@Override
	public AnchorPoint getAnchor() {
		return anchor.get();
	}
}

/*
 * Copyright © 2024 moehreag <moehreag@gmail.com> & Contributors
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

package io.github.dolphinclient.modules.tnttime;

import java.text.DecimalFormat;

import io.github.dolphinclient.DolphinClientCommon;
import io.github.dolphinclient.config.options.OptionCategory;
import io.github.dolphinclient.config.options.IntegerOption;
import io.github.dolphinclient.bridge.util.ClientText;
import io.github.dolphinclient.modules.AbstractCommonModule;
import io.github.dolphinclient.util.options.ForceableBooleanOption;
import lombok.Getter;

public class TntTime extends AbstractCommonModule {
	@Getter
	private static final TntTime instance = new TntTime();

	public final ForceableBooleanOption enabled = new ForceableBooleanOption("enabled", false);
	private final OptionCategory category = OptionCategory.create("tnttime");
	private final IntegerOption decimalPlaces = new IntegerOption("decimalplaces", 2, 0, 6);
	private DecimalFormat format;
	private int decimals;

	@Override
	public void init() {
		category.add(enabled, decimalPlaces);
		DolphinClientCommon.getInstance().getConfig().rendering.add(category);
	}

	@Override
	public void tick() {
		if (decimalPlaces.get() != decimals || format == null) {
			StringBuilder string = new StringBuilder("#0");
			if (decimalPlaces.get() > 0) {
				string.append(".");
				string.append("0".repeat(Math.max(0, decimalPlaces.get())));
			}
			format = new DecimalFormat(string.toString());
			decimals = decimalPlaces.get();
		}
	}

	public ClientText getFuseTime(float time) {
		float secs = time / 20F;
		return ClientText.literal(String.valueOf(format.format(secs)))
			.br$color(getCurrentColor(secs));
	}

	private ClientText.Color getCurrentColor(float seconds) {
		if (seconds > 7d) {
			return ClientText.Color.DARK_AQUA;
		} else if (seconds > 6d) {
			return ClientText.Color.AQUA;
		} else if (seconds > 4d) {
			return ClientText.Color.DARK_GREEN;
		} else if (seconds > 3d) {
			return ClientText.Color.GREEN;
		} else if (seconds > 2d) {
			return ClientText.Color.GOLD;
		} else if (seconds > 1d) {
			return ClientText.Color.RED;
		} else if (seconds > 0d) {
			return ClientText.Color.DARK_RED;
		} else {
			return ClientText.Color.WHITE;
		}
	}
}

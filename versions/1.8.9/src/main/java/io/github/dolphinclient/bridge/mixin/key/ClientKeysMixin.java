/*
 * Copyright © 2025 moehreag <moehreag@gmail.com> & Contributors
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

package io.github.dolphinclient.bridge.mixin.key;

import io.github.dolphinclient.bridge.impl.ClientKeyImpl;
import io.github.dolphinclient.bridge.key.ClientKey;
import io.github.dolphinclient.bridge.key.ClientKeys;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientKeys.class, remap = false)
public abstract class ClientKeysMixin {

	@Mutable
	@Shadow
	@Final
	public static ClientKey KEY_I;

	@Mutable
	@Shadow
	@Final
	public static ClientKey KEY_K;

	@Mutable
	@Shadow
	@Final
	public static ClientKey MOUSE_LEFT;

	@Mutable
	@Shadow
	@Final
	public static ClientKey MOUSE_RIGHT;

	@Mutable
	@Shadow
	@Final
	public static ClientKey KEY_RSHIFT;

	@Mutable
	@Shadow
	@Final
	public static ClientKey KEY_UNKNOWN;

	@Mutable
	@Shadow
	@Final
	public static ClientKey KEY_C;

	@Inject(method = "<clinit>", at = @At("HEAD"), cancellable = true)
	private static void setStaticValues(CallbackInfo ci) {
		KEY_I = ClientKeyImpl.get(Keyboard.KEY_I);
		KEY_K = ClientKeyImpl.get(Keyboard.KEY_K);
		MOUSE_LEFT = ClientKeyImpl.get(-100);
		MOUSE_RIGHT = ClientKeyImpl.get(-99);
		KEY_RSHIFT = ClientKeyImpl.get(Keyboard.KEY_RSHIFT);
		KEY_UNKNOWN = ClientKeyImpl.get(0);
		KEY_C = ClientKeyImpl.get(Keyboard.KEY_C);
		ci.cancel();
	}
}

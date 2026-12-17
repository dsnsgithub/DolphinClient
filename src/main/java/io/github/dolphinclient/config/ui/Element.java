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

package io.github.dolphinclient.config.ui;

public interface Element {
	void render(int mouseX, int mouseY, float delta);
	default boolean mouseClicked(double x, double y, int button) { return false; }
	default boolean mouseReleased(double x, double y, int button) { return false; }
	default boolean mouseDragged(double x, double y, int button, double dx, double dy) { return false; }
	default boolean mouseScrolled(double x, double y, double dx, double dy) { return false; }
	default boolean keyPressed(char character, int keyCode) { return false; }
	default void setFocused(boolean focused) {}
	default void tick() {}
}

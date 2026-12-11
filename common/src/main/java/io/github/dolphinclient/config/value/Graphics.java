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

package io.github.dolphinclient.config.value;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;

import javax.imageio.ImageIO;

public final class Graphics {
	private BufferedImage image;

	public Graphics(int width, int height) {
		image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
	}

	public Graphics(int[][] pixels) {
		this(Arrays.stream(pixels).mapToInt(row -> row.length).max().orElseThrow(), pixels.length);
		for (int y = 0; y < pixels.length; y++) {
			image.setRGB(0, y, pixels[y].length, 1, pixels[y], 0, pixels[y].length);
		}
	}

	public int getWidth() {
		return image.getWidth();
	}

	public int getHeight() {
		return image.getHeight();
	}

	public int getPixelColor(int x, int y) {
		return image.getRGB(x, y);
	}

	public void setPixelColor(int x, int y, int color) {
		image.setRGB(x, y, color);
	}

	public void setPixelColor(int x, int y, Color color) {
		setPixelColor(x, y, color.toInt());
	}

	public Graphics copy() {
		Graphics copy = new Graphics(getWidth(), getHeight());
		copyTo(copy);
		return copy;
	}

	public void copyTo(Graphics target) {
		int width = Math.min(getWidth(), target.getWidth());
		int height = Math.min(getHeight(), target.getHeight());
		target.image.setRGB(0, 0, width, height, image.getRGB(0, 0, width, height, null, 0, width), 0, width);
	}

	public byte[] getPixelData() {
		try {
			var output = new ByteArrayOutputStream();
			ImageIO.write(image, "png", output);
			return output.toByteArray();
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	public void setPixelData(byte[] data) {
		try (var input = new javax.imageio.stream.MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
			var reader = ImageIO.getImageReadersByFormatName("png").next();
			try {
				reader.setInput(input);
				int width = reader.getWidth(0);
				int height = reader.getHeight(0);
				if (width > 256 || height > 256) throw new IllegalArgumentException("Icon exceeds 256 pixels per side");
				var decoded = reader.read(0);
				var replacement = new BufferedImage(Math.max(width, getWidth()), Math.max(height, getHeight()), BufferedImage.TYPE_INT_ARGB);
				replacement.setRGB(0, 0, width, height, decoded.getRGB(0, 0, width, height, null, 0, width), 0, width);
				image = replacement;
			} finally {
				reader.dispose();
			}
		} catch (IOException e) {
			throw new IllegalArgumentException("Invalid PNG icon", e);
		}
	}
}

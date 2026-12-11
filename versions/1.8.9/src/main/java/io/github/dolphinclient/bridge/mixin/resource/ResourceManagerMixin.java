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

package io.github.dolphinclient.bridge.mixin.resource;


import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

import io.github.dolphinclient.bridge.resource.ClientResource;
import io.github.dolphinclient.bridge.resource.ClientResourceManager;
import io.github.dolphinclient.bridge.util.ClientIdentifier;
import net.minecraft.client.resource.Resource;
import net.minecraft.client.resource.manager.ResourceManager;
import net.minecraft.resource.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ResourceManager.class)
public interface ResourceManagerMixin extends ClientResourceManager {

	@Shadow
	Resource getResource(Identifier identifier) throws IOException;

	@Override
	default Map<ClientIdentifier, ClientResource> br$listResources(String namespace, String prefix, Predicate<ClientIdentifier> filter) {
		// this cast is maybe not ideal
		var map = net.ornithemc.osl.resource.loader.api.resource.manager.ResourceManager.client().findResources(namespace, prefix, t -> filter.test(new Identifier(t.namespace(), t.identifier())));
		HashMap<ClientIdentifier, ClientResource> other = new HashMap<>(map.size());
		map.forEach((id, resource) -> other.put(new Identifier(id.namespace(), id.identifier()), new ClientResource() {
			@Override
			public InputStream br$asStream() throws IOException {
				return resource.open();
			}

			@Override
			public BufferedReader br$asReader() throws IOException {
				return resource.openAsReader();
			}
		}));
		return other;
	}

	@Override
	default ClientResource br$getResource(ClientIdentifier loc) throws IOException {
		return getResource((Identifier) loc);
	}
}

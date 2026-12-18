/**
 * The MIT License (MIT)
 * <p>
 * Copyright (c) 2022-2025 Bernardo Martínez Garrido
 * <p>
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 * <p>
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 * <p>
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.bernardomg.association.profile.adapter.inbound.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import com.bernardomg.association.profile.domain.exception.MissingContactMethodException;
import com.bernardomg.association.profile.domain.model.ContactChannel;
import com.bernardomg.association.profile.domain.model.ContactMethod;

/**
 * Contact channel entity mapper.
 */
public final class ContactChannelEntityMapper {

    private record ContactChannelKey(Long methodNumber, String detail) {

    }

    public static final ContactChannel toDomain(final BaseContactChannelEntity entity) {
        final ContactMethod method;

        method = ContactMethodEntityMapper.toDomain(entity.getContactMethod());
        return new ContactChannel(method, entity.getDetail());
    }

    public static final Collection<ContactChannelEntity> updateContactChannels(
            final Collection<ContactChannelEntity> existing, final Collection<ContactChannel> channels,
            final Collection<ContactMethodEntity> contactMethods) {
        return updateContactChannels(existing, channels, contactMethods, ContactChannelEntity::new);
    }

    public static final <T extends BaseContactChannelEntity> Collection<T> updateContactChannels(
            final Collection<T> existing, final Collection<ContactChannel> channels,
            final Collection<ContactMethodEntity> contactMethods, final Supplier<T> factory) {
        final Collection<T>                  result;
        final List<ContactChannelKey>        pending;
        final Map<Long, ContactMethodEntity> methods;

        methods = contactMethods.stream()
            .collect(Collectors.toMap(ContactMethodEntity::getNumber, Function.identity()));

        // Validate every requested method before modifying the managed collection.
        pending = channels.stream()
            .map(channel -> new ContactChannelKey(channel.contactMethod()
                .number(), channel.detail()))
            .collect(Collectors.toCollection(ArrayList::new));

        pending.stream()
            .map(ContactChannelKey::methodNumber)
            .filter(number -> !methods.containsKey(number))
            .findFirst()
            .ifPresent(number -> {
                throw new MissingContactMethodException(number);
            });

        result = existing == null ? new ArrayList<>() : existing;
        result.removeIf(channel -> !pending.remove(new ContactChannelKey(channel.getContactMethod()
            .getNumber(), channel.getDetail())));
        result.addAll(pending.stream()
            .map(key -> toEntity(key, methods.get(key.methodNumber()), factory))
            .toList());

        return result;
    }

    private static final <T extends BaseContactChannelEntity> T toEntity(final ContactChannelKey key,
            final ContactMethodEntity method, final Supplier<T> factory) {
        final T entity;

        entity = factory.get();
        entity.setContactMethod(method);
        entity.setDetail(key.detail());

        return entity;
    }

    private ContactChannelEntityMapper() {
        super();
    }

}

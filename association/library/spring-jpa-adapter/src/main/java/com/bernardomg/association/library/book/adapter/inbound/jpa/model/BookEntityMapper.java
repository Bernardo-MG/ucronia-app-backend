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

package com.bernardomg.association.library.book.adapter.inbound.jpa.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import com.bernardomg.association.library.author.adapter.inbound.jpa.model.AuthorEntity;
import com.bernardomg.association.library.author.domain.model.Author;
import com.bernardomg.association.library.book.domain.model.Book;
import com.bernardomg.association.library.book.domain.model.BookLendingInfo;
import com.bernardomg.association.library.book.domain.model.Donation;
import com.bernardomg.association.library.book.domain.model.Donor;
import com.bernardomg.association.library.book.domain.model.Title;
import com.bernardomg.association.library.booktype.adapter.inbound.jpa.model.BookTypeEntity;
import com.bernardomg.association.library.booktype.domain.model.BookType;
import com.bernardomg.association.library.gamesystem.adapter.inbound.jpa.model.GameSystemEntity;
import com.bernardomg.association.library.gamesystem.domain.model.GameSystem;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.model.PublisherEntity;
import com.bernardomg.association.library.publisher.domain.model.Publisher;
import com.bernardomg.association.profile.domain.model.Name;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditUserEntity;
import com.bernardomg.security.domain.audit.model.AuditDetails;
import com.bernardomg.security.domain.audit.model.AuditDetails.AuditUser;

/**
 * Author repository mapper.
 */
public final class BookEntityMapper {

    public static final Author toDomain(final AuthorEntity entity) {
        return new Author(entity.getNumber(), entity.getName(), toDomain(entity.getAudit()));
    }

    public static final Book toDomain(final BookEntity entity, final boolean lent,
            final Collection<BookLendingInfo> lendings) {
        final Collection<Publisher> publishers;
        final Collection<Donor>     donors;
        final Collection<Author>    authors;
        final Title                 title;
        final String                supertitle;
        final String                subtitle;
        final Optional<Donation>    donation;
        final AuditDetails          audit;

        // Publishers
        if (entity.getPublishers() == null) {
            publishers = List.of();
        } else {
            publishers = entity.getPublishers()
                .stream()
                .map(BookEntityMapper::toDomain)
                .toList();
        }

        // Authors
        if (entity.getAuthors() == null) {
            authors = List.of();
        } else {
            authors = entity.getAuthors()
                .stream()
                .map(BookEntityMapper::toDomain)
                .toList();
        }

        // Donation
        if (entity.getDonors() == null) {
            donors = List.of();
        } else {
            donors = entity.getDonors()
                .stream()
                .map(BookEntityMapper::toDonorDomain)
                .toList();
        }
        if ((entity.getDonationDate() != null) && (!donors.isEmpty())) {
            donation = Optional.of(new Donation(Optional.ofNullable(entity.getDonationDate()), donors));
        } else if (entity.getDonationDate() != null) {
            donation = Optional.of(new Donation(Optional.ofNullable(entity.getDonationDate()), List.of()));
        } else if (!donors.isEmpty()) {
            donation = Optional.of(new Donation(Optional.empty(), donors));
        } else {
            donation = Optional.empty();
        }

        if (entity.getSupertitle() == null) {
            supertitle = "";
        } else {
            supertitle = entity.getSupertitle();
        }
        if (entity.getSubtitle() == null) {
            subtitle = "";
        } else {
            subtitle = entity.getSubtitle();
        }
        title = new Title(supertitle, entity.getTitle(), subtitle);

        audit = toDomain(entity.getAudit());

        return new Book(entity.getNumber(), title, entity.getIsbn(), entity.getLanguage(),
            Optional.ofNullable(entity.getPublishDate()), lent, authors, lendings, publishers, donation, audit);
    }

    public static final BookType toDomain(final BookTypeEntity entity) {
        return new BookType(entity.getNumber(), entity.getName(), toDomain(entity.getAudit()));
    }

    public static final GameSystem toDomain(final GameSystemEntity entity) {
        return new GameSystem(entity.getNumber(), entity.getName(), toDomain(entity.getAudit()));
    }

    public static final Publisher toDomain(final PublisherEntity entity) {
        return new Publisher(entity.getNumber(), entity.getName(), toDomain(entity.getAudit()));
    }

    public static final Donor toDonorDomain(final DonorEntity entity) {
        final Name name;

        name = new Name(entity.getFirstName(), entity.getLastName(), Optional.ofNullable(entity.getNickname()));

        return new Donor(entity.getNumber(), name);
    }

    public static final void updateRelationships(final BookEntity entity, final Collection<AuthorEntity> authors,
            final Collection<PublisherEntity> publishers, final Collection<DonorEntity> donors) {
        if (entity.getAuthors() == null) {
            entity.setAuthors(new ArrayList<>(authors));
        } else if (!new ArrayList<>(entity.getAuthors()).equals(new ArrayList<>(authors))) {
            entity.getAuthors()
                .clear();
            entity.getAuthors()
                .addAll(authors);
        }

        if (entity.getPublishers() == null) {
            entity.setPublishers(new ArrayList<>(publishers));
        } else if (!new ArrayList<>(entity.getPublishers()).equals(new ArrayList<>(publishers))) {
            entity.getPublishers()
                .clear();
            entity.getPublishers()
                .addAll(publishers);
        }

        if (entity.getDonors() == null) {
            entity.setDonors(new ArrayList<>(donors));
        } else if (!new ArrayList<>(entity.getDonors()).equals(new ArrayList<>(donors))) {
            entity.getDonors()
                .clear();
            entity.getDonors()
                .addAll(donors);
        }
    }

    private static final AuditUser toAuditDomain(final AuditUserEntity user) {
        final AuditUser auditUser;

        if (user == null) {
            auditUser = null;
        } else {
            auditUser = new AuditUser(user.getEmail(), user.getUsername(), user.getName());
        }

        return auditUser;
    }

    private static final AuditDetails toDomain(final AuditMetadata audit) {
        final AuditDetails auditDetails;

        if (audit == null) {
            auditDetails = new AuditDetails();
        } else {
            auditDetails = new AuditDetails(audit.getCreatedAt(), toAuditDomain(audit.getCreatedBy()),
                audit.getUpdatedAt(), toAuditDomain(audit.getUpdatedBy()));
        }

        return auditDetails;
    }

    private BookEntityMapper() {
        super();
    }

}

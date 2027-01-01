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

import java.io.Serializable;
import java.time.Instant;
import java.util.Collection;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.bernardomg.association.library.author.adapter.inbound.jpa.model.AuthorEntity;
import com.bernardomg.association.library.publisher.adapter.inbound.jpa.model.PublisherEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "Book")
@Table(schema = "inventory", name = "books")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "type", discriminatorType = DiscriminatorType.STRING)
@EntityListeners(AuditingEntityListener.class)
public abstract class BookEntity implements Serializable {

    /**
     * Serialization ID.
     */
    @Transient
    private static final long           serialVersionUID = 5800151370938640858L;

    @Embedded
    private AuditMetadata               audit            = new AuditMetadata();

    @ManyToMany
    @JoinTable(schema = "inventory", name = "book_authors",
            joinColumns = { @JoinColumn(name = "book_id", referencedColumnName = "id") },
            inverseJoinColumns = { @JoinColumn(name = "author_id", referencedColumnName = "id") })
    private Collection<AuthorEntity>    authors;

    @Column(name = "donation_date")
    private Instant                     donationDate;

    @ManyToMany
    @JoinTable(schema = "inventory", name = "book_donors",
            joinColumns = { @JoinColumn(name = "book_id", referencedColumnName = "id") },
            inverseJoinColumns = { @JoinColumn(name = "donor_id", referencedColumnName = "id") })
    private Collection<DonorEntity>     donors;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long                        id;

    @Column(name = "isbn", nullable = false, length = 17)
    private String                      isbn;

    @Column(name = "language", nullable = false, length = 15)
    private String                      language;

    @Column(name = "number", nullable = false, unique = true)
    private Long                        number;

    @Column(name = "publish_date")
    private Instant                     publishDate;

    @ManyToMany
    @JoinTable(schema = "inventory", name = "book_publishers",
            joinColumns = { @JoinColumn(name = "book_id", referencedColumnName = "id") },
            inverseJoinColumns = { @JoinColumn(name = "publisher_id", referencedColumnName = "id") })
    private Collection<PublisherEntity> publishers;

    @Column(name = "subtitle", nullable = false, length = 100)
    private String                      subtitle;

    @Column(name = "supertitle", nullable = false, length = 100)
    private String                      supertitle;

    @Column(name = "title", nullable = false, length = 100)
    private String                      title;

    public AuditMetadata getAudit() {
        return audit;
    }

    public Collection<AuthorEntity> getAuthors() {
        return authors;
    }

    public Instant getDonationDate() {
        return donationDate;
    }

    public Collection<DonorEntity> getDonors() {
        return donors;
    }

    public Long getId() {
        return id;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getLanguage() {
        return language;
    }

    public Long getNumber() {
        return number;
    }

    public Instant getPublishDate() {
        return publishDate;
    }

    public Collection<PublisherEntity> getPublishers() {
        return publishers;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public String getSupertitle() {
        return supertitle;
    }

    public String getTitle() {
        return title;
    }

    public void setAudit(final AuditMetadata audit) {
        this.audit = audit;
    }

    public void setAuthors(final Collection<AuthorEntity> authors) {
        this.authors = authors;
    }

    public void setDonationDate(final Instant donationDate) {
        this.donationDate = donationDate;
    }

    public void setDonors(final Collection<DonorEntity> donors) {
        this.donors = donors;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setIsbn(final String isbn) {
        this.isbn = isbn;
    }

    public void setLanguage(final String language) {
        this.language = language;
    }

    public void setNumber(final Long number) {
        this.number = number;
    }

    public void setPublishDate(final Instant publishDate) {
        this.publishDate = publishDate;
    }

    public void setPublishers(final Collection<PublisherEntity> publishers) {
        this.publishers = publishers;
    }

    public void setSubtitle(final String subtitle) {
        this.subtitle = subtitle;
    }

    public void setSupertitle(final String supertitle) {
        this.supertitle = supertitle;
    }

    public void setTitle(final String title) {
        this.title = title;
    }

    @Override
    public String toString() {
        return "BookEntity [authors=" + authors + ", donationDate=" + donationDate + ", donors=" + donors + ", id=" + id
                + ", isbn=" + isbn + ", language=" + language + ", number=" + number + ", publishDate=" + publishDate
                + ", publishers=" + publishers + ", subtitle=" + subtitle + ", supertitle=" + supertitle + ", title="
                + title + ", audit=" + audit + "]";
    }

}

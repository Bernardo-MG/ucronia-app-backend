
package com.bernardomg.association.guest.adapter.inbound.jpa.model;

import java.io.Serializable;
import java.time.Instant;
import java.util.Collection;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.bernardomg.association.profile.adapter.inbound.jpa.model.ContactChannelEntity;
import com.bernardomg.security.adapter.inbound.jpa.model.audit.AuditMetadata;

import jakarta.persistence.AssociationOverride;
import jakarta.persistence.AssociationOverrides;
import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.SecondaryTable;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "ReadGuest")
@Table(schema = "directory", name = "guests")
@SecondaryTable(schema = "directory", name = "profiles",
        pkJoinColumns = @PrimaryKeyJoinColumn(name = "id", referencedColumnName = "id"))
public class ReadGuestEntity implements Serializable {

    /**
     *
     */
    @Transient
    private static final long                serialVersionUID = 8139806507534262996L;

    @Column(name = "address", table = "profiles")
    private String                           address;

    @Embedded
    @AttributeOverrides({
        @AttributeOverride(name = "createdAt",
                column = @Column(name = "created_at", table = "profiles", insertable = false, updatable = false)),
        @AttributeOverride(name = "createdById",
                column = @Column(name = "created_by", table = "profiles", insertable = false, updatable = false)),
        @AttributeOverride(name = "updatedAt",
                column = @Column(name = "updated_at", table = "profiles", insertable = false, updatable = false)),
        @AttributeOverride(name = "updatedById",
                column = @Column(name = "updated_by", table = "profiles", insertable = false, updatable = false))
    })
    @AssociationOverrides({
        @AssociationOverride(name = "createdBy", joinColumns = @JoinColumn(name = "created_by",
                referencedColumnName = "id", table = "profiles", insertable = false, updatable = false)),
        @AssociationOverride(name = "updatedBy", joinColumns = @JoinColumn(name = "updated_by",
                referencedColumnName = "id", table = "profiles", insertable = false, updatable = false))
    })
    private AuditMetadata                    audit            = new AuditMetadata();

    @Column(name = "birth_date", table = "profiles")
    private Instant                          birthDate;

    @Column(name = "comments", table = "profiles")
    private String                           comments;

    @OneToMany
    @JoinColumn(name = "profile_id", referencedColumnName = "id", insertable = false, updatable = false)
    private Collection<ContactChannelEntity> contactChannels;

    @Column(name = "first_name", table = "profiles", nullable = false)
    private String                           firstName;

    @ElementCollection
    @CollectionTable(schema = "directory", name = "guest_games", joinColumns = @JoinColumn(name = "guest_id"))
    @Column(name = "date", nullable = false)
    private Collection<Instant>              games            = new HashSet<>();

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, unique = true)
    private Long                             id;

    @Column(name = "identifier", table = "profiles")
    private String                           identifier;

    @Column(name = "last_name", table = "profiles")
    private String                           lastName;

    @Column(name = "nickname", table = "profiles")
    private String                           nickname;

    @Column(name = "number", table = "profiles")
    private Long                             number;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "types", table = "profiles")
    private Set<String>                      types;

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof final ReadGuestEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    public String getAddress() {
        return address;
    }

    public AuditMetadata getAudit() {
        return audit;
    }

    public Instant getBirthDate() {
        return birthDate;
    }

    public String getComments() {
        return comments;
    }

    public Collection<ContactChannelEntity> getContactChannels() {
        return contactChannels;
    }

    public String getFirstName() {
        return firstName;
    }

    public Collection<Instant> getGames() {
        return games;
    }

    public Long getId() {
        return id;
    }

    public String getIdentifier() {
        return identifier;
    }

    public String getLastName() {
        return lastName;
    }

    public String getNickname() {
        return nickname;
    }

    public Long getNumber() {
        return number;
    }

    public Set<String> getTypes() {
        return types;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setAudit(final AuditMetadata audit) {
        this.audit = audit;
    }

    public void setBirthDate(final Instant birthDate) {
        this.birthDate = birthDate;
    }

    public void setComments(final String comments) {
        this.comments = comments;
    }

    public void setContactChannels(final Collection<ContactChannelEntity> contactChannels) {
        this.contactChannels = contactChannels;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public void setGames(final Collection<Instant> games) {
        this.games = games;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setIdentifier(final String identifier) {
        this.identifier = identifier;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setNumber(final Long number) {
        this.number = number;
    }

    public void setTypes(final Set<String> types) {
        this.types = types;
    }

    @Override
    public String toString() {
        return "ReadGuestEntity [id=" + id + ", address=" + address + ", birthDate=" + birthDate + ", comments="
                + comments + ", contactChannels=" + contactChannels + ", firstName=" + firstName + ", lastName="
                + lastName + ", nickname=" + nickname + ", identifier=" + identifier + ", number=" + number + ", types="
                + types + ", games=" + games + "]";
    }

}

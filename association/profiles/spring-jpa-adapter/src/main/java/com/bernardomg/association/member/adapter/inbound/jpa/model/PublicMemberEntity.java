
package com.bernardomg.association.member.adapter.inbound.jpa.model;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.SecondaryTable;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

@Entity(name = "PublicMember")
@Table(schema = "directory", name = "members")
@SecondaryTable(schema = "directory", name = "profiles",
        pkJoinColumns = @PrimaryKeyJoinColumn(name = "id", referencedColumnName = "id"))
public class PublicMemberEntity implements Serializable {

    /**
     *
     */
    @Transient
    private static final long serialVersionUID = 8139806507534262996L;

    @Column(name = "active", table = "members", nullable = false)
    private Boolean           active;

    @Column(name = "first_name", table = "profiles", nullable = false, length = 50)
    private String            firstName;

    @Id
    @Column(name = "id", table = "members", nullable = false, unique = true)
    private Long              id;

    @Column(name = "last_name", table = "profiles", length = 50)
    private String            lastName;

    @Column(name = "member_number", table = "members", unique = true)
    private Long              memberNumber;

    @Column(name = "nickname", table = "profiles", length = 50)
    private String            nickname;

    @Column(name = "number", table = "profiles", unique = true)
    private Long              number;

    @Column(name = "renew_membership", table = "members", nullable = false)
    private Boolean           renew;

    @Override
    public boolean equals(final Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof final PublicMemberEntity other)) {
            return false;
        }
        return Objects.equals(id, other.id);
    }

    public Boolean getActive() {
        return active;
    }

    public String getFirstName() {
        return firstName;
    }

    public Long getId() {
        return id;
    }

    public String getLastName() {
        return lastName;
    }

    public Long getMemberNumber() {
        return memberNumber;
    }

    public String getNickname() {
        return nickname;
    }

    public Long getNumber() {
        return number;
    }

    public Boolean getRenew() {
        return renew;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    public void setActive(final Boolean active) {
        this.active = active;
    }

    public void setFirstName(final String firstName) {
        this.firstName = firstName;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setLastName(final String lastName) {
        this.lastName = lastName;
    }

    public void setMemberNumber(final Long memberNumber) {
        this.memberNumber = memberNumber;
    }

    public void setNickname(final String nickname) {
        this.nickname = nickname;
    }

    public void setNumber(final Long number) {
        this.number = number;
    }

    public void setRenew(final Boolean renew) {
        this.renew = renew;
    }

    @Override
    public String toString() {
        return "PublicMemberEntity [id=" + id + ", memberNumber=" + memberNumber + "number, " + number + ", firstName="
                + firstName + ", lastName=" + lastName + ", nickname=" + nickname + ", active=" + active + ", renew="
                + renew + "]";
    }

}

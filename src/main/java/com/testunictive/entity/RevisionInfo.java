package com.testunictive.entity;

import com.testunictive.audit.SecurityRevisionListener;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.DefaultRevisionEntity;
import org.hibernate.envers.RevisionEntity;

@Getter
@Setter
@Entity
@Table(name = "revinfo")
@RevisionEntity(SecurityRevisionListener.class)
public class RevisionInfo extends DefaultRevisionEntity {

    @Column(name = "actor", length = 100)
    private String actor;
}

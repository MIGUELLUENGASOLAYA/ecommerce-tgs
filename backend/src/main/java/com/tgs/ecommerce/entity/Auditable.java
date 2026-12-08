package com.tgs.ecommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

// Campos de auditoría que heredan las entidades. No es una tabla por sí misma.
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)   // Spring llena los campos al guardar
@Getter @Setter
public abstract class Auditable {

    @CreatedBy
    @Column(updatable = false, length = 120)
    private String creadoPor;                    // email del usuario del token

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime fechaCreacion;

    @LastModifiedBy
    @Column(length = 120)
    private String modificadoPor;

    @LastModifiedDate
    private LocalDateTime fechaModificacion;
}
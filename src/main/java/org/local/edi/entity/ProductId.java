package org.local.edi.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

@Embeddable
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductId {
    @Column(length = 100)
    private String codePrd; // Code Prd

    @Column(length = 50)
    private String po1;

    @Column(length = 50)
    private String poli02;

    @Column(length = 50)
    private String cin;

    private Long numero;
}

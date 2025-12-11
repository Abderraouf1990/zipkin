package com.example.zipkin.domain;

import jakarta.persistence.*;
import lombok.*;

@Data
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "currency")
@Builder
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY, generator = "currency_generator")
    @SequenceGenerator(name = "currency_generator", sequenceName = "currency_seq", allocationSize = 1)
    private Long id;
    private String code;
    private String name;
    private String symbol;
}

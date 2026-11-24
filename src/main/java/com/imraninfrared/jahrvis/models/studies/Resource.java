package com.imraninfrared.jahrvis.models.studies;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Embeddable
@AllArgsConstructor
@NoArgsConstructor
public class Resource {
    private String label;

    @Column(length = 2048, nullable = false)
    private String url;
}

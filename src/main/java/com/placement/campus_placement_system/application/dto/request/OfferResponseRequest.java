package com.placement.campus_placement_system.application.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfferResponseRequest {

    @NotNull(message = "accept field is required (true to accept, false to decline)")
    private Boolean accept;
}

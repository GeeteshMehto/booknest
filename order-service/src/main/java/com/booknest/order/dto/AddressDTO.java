package com.booknest.order.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressDTO {
    private Long addressId;
    private Long customerId;
    @NotBlank(message = "Full name is required")
    private String fullName;
    @NotBlank(message = "Mobile number is required")
    private String mobileNumber;
    private String flatNumber;
    @NotBlank(message = "City is required")
    private String city;
    @NotBlank(message = "Pincode is required")
    private String pincode;
    @NotBlank(message = "State is required")
    private String state;
}

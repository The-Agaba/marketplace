package com.collincorp.marketplace.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContactInfoDto {

    private String phoneNumber;
    private String whatsappNumber;
}
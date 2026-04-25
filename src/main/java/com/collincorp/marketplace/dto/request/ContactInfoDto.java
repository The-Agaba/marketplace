package com.collincorp.marketplace.dto.request;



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

package com.collincorp.marketplace.dto.response;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PublicContactInfoDto {
    private String email;
    private String phoneNumber;
    private String whatsappNumber;
    private String facebookLink;
    private String instagramLink;
    private String twitterLink;
}

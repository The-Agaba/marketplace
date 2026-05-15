package com.collincorp.marketplace.dto.request;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateProfileDto {
    private String name;
    private String email;
    private String phoneNumber;
    private String whatsappNumber;
    private String facebookLink;
    private String instagramLink;
    private String twitterLink;
}

package com.example.ubersocketserver.Dto;


import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideResponseDto {
    public Boolean response;

    public Long bookingId;
}

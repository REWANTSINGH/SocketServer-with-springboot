package com.example.ubersocketserver.Dto;


import com.example.ubersocketserver.Models.ExactLocation;
import lombok.*;


import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RideRequestDto {
    private Long PassengerId;
//    private ExactLocation startLocation;
//    private ExactLocation endLocation;
    private List<Long> driverId;
}

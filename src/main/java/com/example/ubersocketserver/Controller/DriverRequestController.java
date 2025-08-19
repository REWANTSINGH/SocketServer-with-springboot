package com.example.ubersocketserver.Controller;

import com.example.ubersocketserver.Dto.RideRequestDto;
import com.example.ubersocketserver.Dto.RideResponseDto;
import com.example.ubersocketserver.Dto.UpdateBookingRequestDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Controller
@RequestMapping("/api/socket")
public class DriverRequestController {
    public final SimpMessagingTemplate simpMessagingTemplate;
    private final RestTemplate restTemplate;

    public DriverRequestController(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
        this.restTemplate = new RestTemplate();
    }

    @PostMapping("/newride")
    @CrossOrigin(originPatterns = "*")
    public ResponseEntity<Boolean> raiseRideRequest(@RequestBody RideRequestDto rideRequestDto) {
        System.out.println("request for rides received");
        sendDriversNewRideRequest(rideRequestDto);
        System.out.println("req completed");
        return new ResponseEntity<>(Boolean.TRUE, HttpStatus.OK);
    }

    public void sendDriversNewRideRequest(RideRequestDto rideRequestDto) {

        System.out.println("Executed Periodic function");
        //request will go to all drivers // need to be sent to nearby drivers only
        simpMessagingTemplate.convertAndSend("/topic/rideRequest",rideRequestDto);

    }

    @MessageMapping("/rideResponse/{userId}")
    public synchronized void rideResponseHandler(@DestinationVariable String userId , RideResponseDto responseDto) {
        System.out.println(responseDto.getResponse()+" "+userId);
        UpdateBookingRequestDto requestDto = UpdateBookingRequestDto.builder()
                .driverId(Optional.of(Long.parseLong(userId)))
                .status("SCHEDULED")
                .build();
        ResponseEntity<UpdateBookingRequestDto> result= this.restTemplate.postForEntity("http://localhost:8081/api/v1/booking/"+responseDto.bookingId, requestDto, UpdateBookingRequestDto.class);
        System.out.println(result.getStatusCode());
    }
}

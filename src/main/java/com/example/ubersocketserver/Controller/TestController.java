package com.example.ubersocketserver.Controller;

import com.example.ubersocketserver.Dto.ChatRequest;
import com.example.ubersocketserver.Dto.ChatResponse;
import com.example.ubersocketserver.Dto.TestRequest;
import com.example.ubersocketserver.Dto.TestResponse;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

@Controller
public class TestController {

    public final SimpMessagingTemplate simpMessagingTemplate;

    public TestController(SimpMessagingTemplate simpMessagingTemplate) {
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @MessageMapping("/ping")
    @SendTo("/topic/ping")
    public TestResponse pingCheck(TestRequest message) {
        System.out.println("Ping received: " + message.getData());
        TestResponse response=TestResponse.builder().data("received").build();

        return response;
    }


//    @Scheduled(fixedDelay = 2000)
//    public void sendPeriodicMessage() {
////        TestResponse response = TestResponse.builder().data("Periodic message").build();
////        return response.getData();
//        System.out.println("Periodic message");
//        simpMessagingTemplate.convertAndSend("/topic/scheduled","Periodic message from server at "+System.currentTimeMillis());
////
//    }

    @MessageMapping("/chat/{room}")
    @SendTo("/topic/message/{room}") // This will broadcast the message to all subscribers of the room
    public ChatResponse chatMessage(@DestinationVariable String room, ChatRequest message) {
        return ChatResponse.builder()
                .name(message.getName())
                .message(message.getMessage())
                .timestamp(""+System.currentTimeMillis())
                .build();

//        return chatResponse;
    }

    @MessageMapping("/privateChat/{room}/{userId}")
    @SendTo("/topic/privateMessage/{room}/{userId}") // This will broadcast the message to one to one chat
    public void privateChatMessage(@DestinationVariable String room,@DestinationVariable String userId ,ChatRequest message) {
        ChatResponse chatResponse= ChatResponse.builder()
                .name(message.getName())
                .message(message.getMessage())
                .timestamp(""+System.currentTimeMillis())
                .build();
        simpMessagingTemplate.convertAndSendToUser(userId,"/queue/privateChat/"+room, chatResponse);


    }

}

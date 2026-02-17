package com.candyfiles.in.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.candyfiles.in.utility.RoomManager;

import lombok.extern.slf4j.Slf4j;

@Controller
@Slf4j
public class SignalingController {


    private final RoomManager roomManager;
    private final SimpMessagingTemplate messagingTemplate;    
    private static Logger logger=LoggerFactory.getLogger(Slf4j.class);
    public SignalingController(RoomManager roomManager, SimpMessagingTemplate messagingTemplate){
        this.roomManager=roomManager;
        this.messagingTemplate=messagingTemplate;
    }


    @MessageMapping("/join")
    public void joinRoom(@Payload Map<String,String>payload, SimpMessageHeaderAccessor headerAccessor){
        String roomId=payload.get("roomId");
        String sessionId=headerAccessor.getSessionId();
        if (roomId==null || roomId.trim().isEmpty()) {
            return;
        }
        roomManager.joinRoom(roomId, sessionId);
     messagingTemplate.convertAndSend("/topic/room/" + roomId,(Object) Map.of(
            "type", "PEER_JOINED",
            "sender", sessionId,
            "roomSize", roomManager.getRoomSize(roomId)
        ));

        logger.info("User"+sessionId+"joined room :"+roomId);

        
    }

    public void handleSignal(@DestinationVariable String roomId,
        @Payload Map<String ,Object>payload,
        SimpMessageHeaderAccessor headerAccessor
    ){
        String senderSessionId=headerAccessor.getSessionId();
        payload.put("sender", senderSessionId);

        logger.info("Signal in"+roomId+": "+payload.get("type"));
        messagingTemplate.convertAndSend("/topic/room/"+roomId,(Object)payload);
    }



}

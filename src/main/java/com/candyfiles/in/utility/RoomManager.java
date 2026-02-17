package com.candyfiles.in.utility;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class RoomManager {

private final Map<String, Set<String>> rooms = new ConcurrentHashMap<>();
  public void joinRoom(String roomId, String sessionId) {
        rooms.computeIfAbsent(roomId, k -> ConcurrentHashMap.newKeySet()).add(sessionId);
    }

 public void leaveRoom(String roomId, String sessionId) {
        Set<String> sessions = rooms.get(roomId);
        if (sessions != null) {
            sessions.remove(sessionId);
            cleanupEmptyRoom(roomId);
        }
    }

    public String removeUser(String sessionId){
        for(Map.Entry<String,Set<String>>entry:rooms.entrySet()){
            Set<String>sessions=entry.getValue();
            if (sessions.contains(sessionId)) {
                sessions.remove(sessionId);
                String roomId=entry.getKey();
                cleanupEmptyRoom(roomId);
                return roomId;
            }
        }
        return null;
    }

    public int getRoomSize(String roomId){
        return rooms.getOrDefault(roomId, Collections.emptySet()).size();

    }

    private void cleanupEmptyRoom(String roomId){
        if (rooms.containsKey(roomId) && rooms.get(roomId).isEmpty()) {
            rooms.remove(roomId);
        }
    }

    
}

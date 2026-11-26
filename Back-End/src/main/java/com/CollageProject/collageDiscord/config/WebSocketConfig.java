package com.CollageProject.collageDiscord.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.*;


// WebSocket configuration class. It tells Spring how to handle WebSocket connections and STOMP messaging. 

@Configuration
// make this class Spring configuration class so that spring can scan it and ue it to configure beans automatically !! 
@EnableWebSocketMessageBroker
// it tells spring to on the websocket connection and stomp for real time communication 

// Enables WebSocket support in Spring.

// Enables STOMP messaging protocol over WebSocket.
// simple (streaming ) text orient message !!! 

public class WebSocketConfig  implements WebSocketMessageBrokerConfigurer {
 
    @Autowired
    private RoomGuardInterceptor roomGuardInterceptor;

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }
    // "Frontend walo, agar tum backend se WebSocket connection open karna chahte ho — to /ws pe connect karo!"
    // Main server ke /ws gate se entry le raha hoon. 


    // .withSocketjs() backup system (agar browser native WebSocket support nahi karta to SockJS handle karega). so it done by another method 
//         XHR streaming	Uses HTTP long-polling → keeps request open and streams messages
// XHR polling	Repeated HTTP GET requests every few seconds
// JSONP polling	Old browser trick for cross-domain requests


    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        registry.setApplicationDestinationPrefixes("/app");
      //   "Jitne bhi messages frontend se server ko bhejne hain, wo /app se start honge."
        registry.enableSimpleBroker("/topic");
       //  "Jitne bhi messages server se broadcast hone hain (to all connected users), wo /topic channel me jayenge."
       // /topic = Server → React ke liye broadcast channel 📡
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        // Register the RoomGuardInterceptor to protect room channels
        registration.interceptors(roomGuardInterceptor);
    }
}

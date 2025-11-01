package com.CollageProject.collageDiscord.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.CollageProject.collageDiscord.model.Message;
import com.CollageProject.collageDiscord.services.ChatService;

@RestController
@RequestMapping("/api/chat")   // for the rest api call !!! 
@CrossOrigin(origins = "*")
public class ChatController {

    @Autowired
    private ChatService chatService ;

    
    // when the the user join broadcast it and save the name and message and all the following things in the database !! 

    
// - @MessageMapping("/chat.join") → receives join event from frontend (studentName only).
// - @SendTo("/topic/public") → broadcasts the message to all connected users.
// - Server sets type = JOIN and content = "X joined the chat!".
// - Saves message to MongoDB via chatService.
// - Returns saved message for real-time display.
// */


    // when join save and broadcast it !!! 
    @MessageMapping("/chat.join")   // frontend  send the message to backend we cannt wrtie /app/chat.join beacuse spring knows its backend message when suffix is /app he ignore it !! 
    @SendTo("/topic/public")        // thsi this is the broadcaster who broadcasse the new user after addUser return the details 
    public Message addUser (Message message){

        message.setType(Message.MessageType.JOIN);
        message.setContent(message.getStudentName() + "Joined the chat ");

        // now function to save the data into the database 
        Message savedMessage = chatService.saveMessage(message);
        System.out.println("User joined and data stored in the databaaase");

        return savedMessage ;                // when  saveMessage return the details @SendTo broadcaste the details to all subscribed channel

    }
    // making a static api point to test mu url dude


    // joined user 
    // function for broadcasting and saving into the database brother !! 

    // here react send the message to to backend and the backend listen and the message is broadcaste to all subscribed user in the SendTo topic/public 
    
    @MessageMapping("/chat.send")
    @SendTo("/topic/public")
    public Message sendMessge(Message message){

        // for mapping MESSAGETYPE  = chat 
        message.setType(Message.MessageType.CHAT);


        // now save it to the data base 
        Message savedMessage = chatService.saveMessage(message);
        System.out.println("Messge saved to the database !! "+ savedMessage.getStudentName()+" - "+savedMessage.getContent());

        return savedMessage ;
    }

    
    // method to get all the message from the data base !!! 
    
    // compete url is   http://localhost:8080/api/chat/messages
    @GetMapping("/messages")
    public List<Message> getAllMessages() {
        return chatService.getAllMessages();
    }



    
}

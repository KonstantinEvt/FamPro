package ru.memman.controllers;

import ru.memman.dtos.AloneNewDto;
import ru.memman.enums.Localisation;
import ru.memman.service.MessageService;
import ru.memman.service.ReceiveAndFormService;
import ru.memman.service.TokenService;
import ru.memman.service.VotingService;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/notify/message")
@AllArgsConstructor
public class MessageController {
    private TokenService tokenService;
    private MessageService messageService;
    private VotingService votingService;
    private ReceiveAndFormService receiveAndFormService;

    @PostMapping("/send")
    public ResponseEntity<String> sendMessage(@RequestBody AloneNewDto aloneNewDto) {
        return ResponseEntity.status(200).body(messageService.sendMessage(aloneNewDto, true));
    }

    @PostMapping("/answer")
    public ResponseEntity<String> answerMessage(@RequestBody AloneNewDto aloneNewDto) {
        return ResponseEntity.status(200).body(messageService.answerMessage(aloneNewDto));
    }

    @GetMapping("/voting/{id}/{choice}")
    public ResponseEntity<String> acceptAnswerMessage(@PathVariable("id") String id, @PathVariable("choice") boolean choice) {
        return ResponseEntity.status(200).body(votingService.getVoting((String) tokenService.getTokenUser().getClaims().get("sub"), id, choice));
    }

    @GetMapping("/contact/request/{uuid}/{localisation}")
    public ResponseEntity<String> addRequestToAddContact(@PathVariable("uuid") String uuid,@PathVariable("localisation") Localisation localisation) {
        return ResponseEntity.status(200).body(receiveAndFormService.addRequestToDoContact((String) tokenService.getTokenUser().getClaims().get("sub"), uuid,localisation));
    }
    @GetMapping("/contact/vote/{id}/{choice}")
    public ResponseEntity<String> votingToAddContact(@PathVariable("id") String id, @PathVariable("choice") boolean choice) {
        return ResponseEntity.status(200).body(votingService.getContactChoice((String) tokenService.getTokenUser().getClaims().get("sub"), id, choice));
    }
}

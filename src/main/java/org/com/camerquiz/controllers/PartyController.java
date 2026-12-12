package org.com.camerquiz.controllers;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.com.camerquiz.dto.request.PartyRequestDTO;
import org.com.camerquiz.dto.response.PartyResponseDTO;
import org.com.camerquiz.dto.response.QuizResponseDTO;
import org.com.camerquiz.dto.response.UserResponseDTO;
import org.com.camerquiz.services.Interfaces.PartyServiceInt;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping({"/api/parties", "/api/party", "/api/v1/parties"})
@RequiredArgsConstructor
public class PartyController {

    private final PartyServiceInt partyService;

    @PostMapping
    public ResponseEntity<PartyResponseDTO> createParty(@Valid @RequestBody PartyRequestDTO partyRequestDTO) {

        return ResponseEntity.status(HttpStatus.CREATED)

                .body(partyService.createParty(partyRequestDTO));
    }

    @GetMapping
    public ResponseEntity<List<PartyResponseDTO>> getAllParties() {

        return ResponseEntity.ok(partyService.findAll());
    }

    @GetMapping("/{codeParty}")
    public ResponseEntity<PartyResponseDTO> getPartyById(@PathVariable String codeParty) {
        return ResponseEntity.ok(partyService.getPartyById(codeParty));
    }

    @PutMapping("/{codeParty}")
    public ResponseEntity<PartyResponseDTO> updateParty(
            @PathVariable String codeParty,
            @Valid @RequestBody PartyRequestDTO partyRequestDTO) {
        return ResponseEntity.ok(partyService.updateParty(codeParty, partyRequestDTO));
    }

    @DeleteMapping("/{codeParty}")
    public ResponseEntity<Void> deleteParty(@PathVariable String codeParty) {
        partyService.deleteParty(codeParty);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{codeParty}/quizzes")
    public ResponseEntity<List<QuizResponseDTO>> getQuizzesByParty(@PathVariable String codeParty) {
        return ResponseEntity.ok(partyService.getQuizzesByParty(codeParty));
    }

    @GetMapping("/{codeParty}/users")
    public ResponseEntity<List<UserResponseDTO>> getUsersByParty(@PathVariable String codeParty) {
        return ResponseEntity.ok(partyService.findAllUserParty(codeParty));
    }
}

package org.com.camerquiz.utils;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.repositories.PartyRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor



public class CodePartyGenerator {

    private final PartyRepository partyRepository;



    public String GeneratorCodeParty() {
        return generateCodeParty();
    }


    public String generateCodeParty() {



        int year = LocalDate.now().getYear();


        int random = ThreadLocalRandom.current().nextInt(1000, 10000);


        String codeParty = "CP" + year + random;


        if (partyRepository.existsById(codeParty)) {

            return generateCodeParty();
        }

        return codeParty;
    }
}

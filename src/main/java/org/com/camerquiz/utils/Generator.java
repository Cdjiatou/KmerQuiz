package org.com.camerquiz.utils;

import lombok.RequiredArgsConstructor;
import org.com.camerquiz.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;


@Service
@RequiredArgsConstructor

public class Generator {

    private final UserRepository userRepository;



    public String generateUserId(UserRole role )


    {

        int year = LocalDate.now().getYear();



        String type = "";


        if (role.name().equals("PLAYER")){


            type = "PYR";


        } else if (role.name().equals("ADMIN")){




            type = "ADM";
        }


        int randomNum = ThreadLocalRandom.current().nextInt(100000, 999999);

        String userID = type + year + randomNum;

        if (userRepository.existsById(userID)){

            return this.generateUserId(role);
        }

        return userID;
    }


}

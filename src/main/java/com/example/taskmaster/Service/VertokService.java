package com.example.taskmaster.Service;

import com.example.taskmaster.Entity.UserEntity;
import com.example.taskmaster.Entity.Vertok;
import com.example.taskmaster.repository.UserRepository;
import com.example.taskmaster.repository.Vertokrepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class VertokService {
    @Autowired
    private Vertokrepository vertokrepository;
    @Autowired
    private UserRepository userRepository;
    public  void savvertok(UserEntity userEntity, String token){
        System.out.println("reached to the vertok servive");
        Vertok vertok = new Vertok();
        vertok.setUser(userEntity);
        vertok.setToken(token);
        vertok.setDate(new Date(System.currentTimeMillis() +60 * 60 * 1000));
        vertokrepository.save(vertok);

    }

    public String ver(String token){
        Vertok vertok = vertokrepository.findByToken(token);
        if(vertok == null){
            return " token does not exists";
        }

        if(vertok.getDate().before(new Date())){
            return " token has expired";
        }
        UserEntity userEntity = vertok.getUser();
        userEntity.setIsActive(true);
        userRepository.save(userEntity);
        vertokrepository.delete(vertok);
        return "verification has been done";


    }
}

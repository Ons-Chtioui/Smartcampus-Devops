// ScolariteServiceApplication.java
package com.poly.scolariteservice;

import com.poly.scolariteservice.entities.Classe;
import com.poly.scolariteservice.entities.Etudiant;
import com.poly.scolariteservice.entities.Matiere;
import com.poly.scolariteservice.repository.ClasseRepository;
import com.poly.scolariteservice.repository.EtudiantRepository;
import com.poly.scolariteservice.repository.MatiereRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import java.util.ArrayList;
import java.util.List;

@SpringBootApplication
public class ScolariteServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ScolariteServiceApplication.class, args);
    }

}
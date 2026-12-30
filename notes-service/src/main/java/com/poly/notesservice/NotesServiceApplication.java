// NotesServiceApplication.java
package com.poly.notesservice;

import com.poly.notesservice.entities.Absence;
import com.poly.notesservice.entities.Note;
import com.poly.notesservice.entities.TypeNote;
import com.poly.notesservice.repository.AbsenceRepository;
import com.poly.notesservice.repository.NoteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;
import java.time.LocalDate;

@SpringBootApplication
@EnableFeignClients // active les proxys OpenFeign
public class NotesServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotesServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner initData(NoteRepository noteRepo, AbsenceRepository absenceRepo) {
        return args -> {
            if (noteRepo.count() > 0) return;

            // Étudiant 1 (Ali) : matières 1 (Java EE), 2 (Web), 3 (BD)
            noteRepo.save(note(1L, 1L, TypeNote.DS, 14));
            noteRepo.save(note(1L, 1L, TypeNote.EXAMEN, 12.5));
            noteRepo.save(note(1L, 2L, TypeNote.TP, 16));
            noteRepo.save(note(1L, 2L, TypeNote.EXAMEN, 13));
            noteRepo.save(note(1L, 3L, TypeNote.DS, 11));
            // Étudiant 2 (Mariem) : matières 1 et 4 (IA)
            noteRepo.save(note(2L, 1L, TypeNote.DS, 17));
            noteRepo.save(note(2L, 1L, TypeNote.EXAMEN, 15));
            noteRepo.save(note(2L, 4L, TypeNote.TP, 18));

            absenceRepo.save(absence(1L, 1L, false, null));
            absenceRepo.save(absence(1L, 3L, true, "Certificat médical"));
            absenceRepo.save(absence(2L, 2L, false, null));

            System.out.println(">>> [notes-service] Jeu d'essai initialisé !");
        };
    }

    private Note note(Long etu, Long mat, TypeNote type, double valeur) {
        return Note.builder().idEtudiant(etu).idMatiere(mat).type(type)
                .valeur(valeur).dateNote(LocalDate.now()).build();
    }

    private Absence absence(Long etu, Long mat, boolean justifiee, String motif) {
        return Absence.builder().idEtudiant(etu).idMatiere(mat).dateAbsence(LocalDate.now())
                .justifiee(justifiee).motif(motif).build();
    }
}
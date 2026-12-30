// feign/NotesRestClient.java
package com.poly.agentservice.feign;

import com.poly.agentservice.dto.NoteDTO;
import com.poly.agentservice.dto.ReleveDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import java.util.List;

@FeignClient(name = "notes-service")
public interface NotesRestClient {

    @GetMapping("/notes/etudiant/{id}")
    List<NoteDTO> getNotesByEtudiant(@PathVariable("id") Long id);

    @GetMapping("/releves/{id}")
    ReleveDTO getReleve(@PathVariable("id") Long id);
}
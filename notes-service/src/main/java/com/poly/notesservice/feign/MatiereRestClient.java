// feign/MatiereRestClient.java
package com.poly.notesservice.feign;

import com.poly.notesservice.model.Matiere;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "scolarite-service", contextId = "matiereClient")
public interface MatiereRestClient {

    @GetMapping("/matieres/{id}")
    @CircuitBreaker(name = "scolariteService", fallbackMethod = "getDefaultMatiere")
    Matiere findMatiereById(@PathVariable("id") Long id);

    default Matiere getDefaultMatiere(Long id, Exception exception) {
        FallbackUtils.rethrowIfClientError(exception);
        Matiere m = new Matiere();
        m.setId(id);
        m.setNom("Matière temporairement indisponible");
        m.setDegrade(true);
        return m;
    }
}
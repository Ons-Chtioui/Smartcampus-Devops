// feign/EtudiantRestClient.java
package com.poly.notesservice.feign;

import com.poly.notesservice.model.Etudiant;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "scolarite-service", contextId = "etudiantClient")
public interface EtudiantRestClient {

    @GetMapping("/etudiants/{id}")
    @CircuitBreaker(name = "scolariteService", fallbackMethod = "getDefaultEtudiant")
    Etudiant findEtudiantById(@PathVariable("id") Long id);

    // Plan B : appelé si scolarite-service est en panne
    default Etudiant getDefaultEtudiant(Long id, Exception exception) {
        FallbackUtils.rethrowIfClientError(exception);
        Etudiant e = new Etudiant();
        e.setId(id);
        e.setNom("Étudiant temporairement indisponible");
        e.setDegrade(true);
        return e;
    }
}
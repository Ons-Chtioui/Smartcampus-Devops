// feign/ScolariteRestClient.java
package com.poly.agentservice.feign;

import com.poly.agentservice.dto.EtudiantDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "scolarite-service")
public interface ScolariteRestClient {

    @GetMapping("/etudiants/{id}")
    EtudiantDTO getEtudiantById(@PathVariable("id") Long id);
}
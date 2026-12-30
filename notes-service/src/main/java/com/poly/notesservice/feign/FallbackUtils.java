// feign/FallbackUtils.java
package com.poly.notesservice.feign;

import feign.FeignException;

public class FallbackUtils {

    // Une erreur 4xx (404, 403...) est une réponse normale du service, pas une panne :
    // on la relance pour que le fallback ne la déguise pas en "service indisponible"
    public static void rethrowIfClientError(Exception ex) {
        if (ex instanceof FeignException fe && fe.status() >= 400 && fe.status() < 500) {
            throw fe;
        }
    }
}
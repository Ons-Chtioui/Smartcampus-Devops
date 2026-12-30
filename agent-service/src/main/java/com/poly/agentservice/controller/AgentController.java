// controller/AgentController.java
package com.poly.agentservice.controller;

import com.poly.agentservice.dto.ChatRequest;
import com.poly.agentservice.dto.ChatResponse;
import com.poly.agentservice.tools.CampusAgentTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/agent")
public class AgentController {

    private final ChatClient chatClient;
    private final ChatMemory chatMemory;

    public AgentController(ChatClient.Builder builder, ChatMemory chatMemory, CampusAgentTools tools) {
        this.chatMemory = chatMemory;
        this.chatClient = builder
                .defaultSystem(
                        "Tu es l'assistant de la scolarité de Smart Campus, à l'École Polytechnique de Sousse. "
                                + "Réponds en français, de façon claire et concise. Règles strictes : "
                                + "1) Pour toute information sur un étudiant, ses notes, ses absences ou sa moyenne, "
                                + "appelle toujours un outil : n'invente jamais une note, une moyenne, un nom ou un identifiant. "
                                + "2) Pour tout calcul ou toute simulation de moyenne pondérée, utilise l'outil de calcul : "
                                + "ne calcule jamais de tête. "
                                + "3) Si un outil renvoie une erreur, explique-la simplement sans inventer de données. "
                                + "4) Un étudiant ne peut consulter que ses propres données : si l'accès est refusé, "
                                + "n'essaie pas de le contourner. "
                                + "5) Si une information n'existe dans aucun outil (téléphone, emploi du temps, etc.), "
                                + "dis-le clairement. "
                                + "6) Si le relevé est en mode dégradé, signale que certaines données sont indisponibles.")
                // Mémoire : l'historique est rechargé puis réinjecté dans chaque prompt
                .defaultAdvisors(advisors -> advisors
                        .advisors(MessageChatMemoryAdvisor.builder(chatMemory).build()))
                // Les méthodes @Tool deviennent des outils appelables par Gemini
                .defaultTools(tools)
                .build();
    }

    @PostMapping("/chat")
    public ResponseEntity<?> chat(@RequestBody ChatRequest request, Authentication authentication) {
        if (request.getMessage() == null || request.getMessage().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le message est obligatoire"));
        }
        // Une conversation distincte par utilisateur : le nom vient du JWT
        String conversationId = authentication.getName();

        String reponse = chatClient.prompt()
                .user(request.getMessage())
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                .call()
                .content();

        return ResponseEntity.ok(new ChatResponse(reponse));
    }

    // Efface l'historique de l'utilisateur connecté (utile pour la démo)
    @DeleteMapping("/memoire")
    public ResponseEntity<Void> reinitialiser(Authentication authentication) {
        chatMemory.clear(authentication.getName());
        return ResponseEntity.noContent().build();
    }
}
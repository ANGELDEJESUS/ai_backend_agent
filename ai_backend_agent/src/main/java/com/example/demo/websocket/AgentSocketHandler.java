package com.example.demo.websocket;

import com.example.demo.nlp.AiAction;
import com.example.demo.nlp.AiDecisionService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

@Component
public class AgentSocketHandler extends TextWebSocketHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final AiDecisionService aiDecisionService; // <-- Inyectamos el servicio

    public AgentSocketHandler(AiDecisionService aiDecisionService) {
        this.aiDecisionService = aiDecisionService;
    }

    // ... (afterConnectionEstablished se queda igual) ...

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String tenantId = (String) session.getAttributes().get("tenantId");

        try {
            JsonNode jsonNode = objectMapper.readTree(message.getPayload());
            String eventType = jsonNode.get("event").asText();
            
            if ("user_command".equals(eventType)) {
                JsonNode data = jsonNode.get("payload");
                String voz = data.get("voice_text").asText();
                String domJson = data.get("dom_state").toString(); // Extraemos todo el DOM como String
                
                System.out.println("🤖 Analizando intención: '" + voz + "'...");

                // 1. EL CEREBRO PIENSA: Mandamos los datos a OpenAI
                AiAction decision = aiDecisionService.decideAction(voz, domJson);
                System.out.println("✅ Decisión tomada: Acción=" + decision.action() + 
                                   " | Target=" + decision.targetId() + 
                                   " | Motivo: " + decision.reason());

                // 2. Preparamos la respuesta final para el frontend
                String jsonResponse = "{\n" +
                    "  \"event\": \"execute_action\",\n" +
                    "  \"payload\": {\n" +
                    "    \"action\": \"" + decision.action() + "\",\n" +
                    "    \"target_id\": " + decision.targetId() + ",\n" +
                    "    \"value\": " + (decision.value() == null ? "null" : "\"" + decision.value() + "\"") + "\n" +
                    "  }\n" +
                    "}";
                
                session.sendMessage(new TextMessage(jsonResponse));
            }
        } catch (Exception e) {
            System.err.println("Error en el ciclo del IA: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
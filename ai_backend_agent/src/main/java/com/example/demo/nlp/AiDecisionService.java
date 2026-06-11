package com.example.demo.nlp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.stereotype.Service;

@Service
public class AiDecisionService {

    private final ChatClient chatClient;

    public AiDecisionService(ChatClient.Builder builder) {
        // Inicializamos el cliente moderno de Spring AI
        this.chatClient = builder.build();
    }

    public AiAction decideAction(String voiceCommand, String domJson) {
        
        // Le enseñamos al LLM exactamente cómo queremos que estructure el JSON
        var outputConverter = new BeanOutputConverter<>(AiAction.class);
        String formatInstructions = outputConverter.getFormat();

        String systemPrompt = """
            Eres un agente de automatización web. Tu objetivo es analizar una instrucción de voz 
            y un estado de pantalla (elementos DOM en formato JSON) para decidir qué elemento manipular.
            
            Reglas:
            1. Analiza qué quiere hacer el usuario basado en su voz.
            2. Busca en el JSON del DOM el elemento interactivo que mejor corresponda a esa intención.
            3. Si la intención es escribir un dato (ej. registrar un nombre), la acción será 'input' y en 'value' pondrás el texto a escribir.
            4. Si la intención es un botón o enlace, la acción será 'click' y 'value' será nulo.
            
            {format_instructions}
            """;

        String userPrompt = String.format("""
            INSTRUCCIÓN DE VOZ: "%s"
            
            ESTADO DEL DOM:
            %s
            """, voiceCommand, domJson);

        // Llamada al LLM
        String rawResponse = chatClient.prompt()
                .system(sys -> sys.text(systemPrompt).param("format_instructions", formatInstructions))
                .user(userPrompt)
                .call()
                .content();

        // Convertimos la respuesta JSON del LLM de vuelta a nuestro Record de Java
        return outputConverter.convert(rawResponse);
    }
}
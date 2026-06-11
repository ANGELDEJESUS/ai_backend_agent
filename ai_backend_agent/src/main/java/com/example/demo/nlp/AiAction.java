package com.example.demo.nlp;

public record AiAction(
    String action,   // Puede ser "click", "input", o "error" si la IA no entendió
    int targetId,    // El data-ai-target numérico del elemento
    String value,    // Si la acción es "input", aquí irá el texto a escribir (ej. "Juan Pérez")
    String reason    // Un breve razonamiento de por qué tomó esa decisión
) {}
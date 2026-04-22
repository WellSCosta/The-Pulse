package com.thepulse.producer.controller;

import com.thepulse.common.dto.NotificationEvent;
import com.thepulse.producer.service.NotificationPublisher;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.UUID;

@RestController
@RequestMapping("/v1/notifications")
@Tag(name = "Notificações", description = "Endpoints para o envio e gerenciamento de notificações (The Pulse)")
public class NotificationController {

    private final NotificationPublisher notificationPublisher;

    public NotificationController(NotificationPublisher notificationPublisher) {
        this.notificationPublisher = notificationPublisher;
    }

    @Operation(summary = "Envia uma notificação", description = "Recebe o payload de uma notificação e a publica no tópico do Kafka para consumo assíncrono.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "202", description = "Notificação aceita e enviada para processamento",
                    content = @Content),
            @ApiResponse(responseCode = "400", description = "Payload inválido",
                    content = @Content)
    })
    @PostMapping
    public ResponseEntity<Void> sendNotification(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Dados da notificação", required = true)
            @Valid @RequestBody NotificationRequest request) {
        
        // Map request to event
        NotificationEvent event = new NotificationEvent(
                UUID.randomUUID().toString(),
                request.correlationId() != null ? request.correlationId() : UUID.randomUUID().toString(),
                request.type(),
                request.recipient(),
                request.message(),
                Instant.now(),
                request.metadata()
        );

        notificationPublisher.publish(event);
        return ResponseEntity.accepted().build();
    }

    @Schema(description = "Objeto de requisição para o envio de notificação")
    public record NotificationRequest(
            @Schema(description = "ID de correlação para rastreabilidade (opcional)", example = "b1a13431-7e8c-4f7f-8d91-3816fa8a892b")
            String correlationId,
            
            @NotBlank(message = "O tipo de notificação é obrigatório")
            @Schema(description = "Tipo de notificação", example = "EMAIL", requiredMode = Schema.RequiredMode.REQUIRED)
            String type,
            
            @NotBlank(message = "O destinatário é obrigatório")
            @Schema(description = "Destinatário da notificação", example = "user@exemplo.com.br", requiredMode = Schema.RequiredMode.REQUIRED)
            String recipient,
            
            @NotBlank(message = "A mensagem é obrigatória")
            @Schema(description = "Mensagem a ser enviada", example = "Bem-vindo ao The Pulse!")
            String message,
            
            @Schema(description = "Dados adicionais de contexto", example = "{\"templateId\": \"welcome_template_01\"}")
            java.util.Map<String, String> metadata
    ) {}
}

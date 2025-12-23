package com.techsolution.gestion_app.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.techsolution.gestion_app.controller.dto.PaymentConfigRequest;
import com.techsolution.gestion_app.domain.entities.PaymentConfig;
import com.techsolution.gestion_app.service.PaymentConfigService;

import lombok.RequiredArgsConstructor;

/**
 * Panel para que el admin configure el sistema
 */
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final PaymentConfigService paymentConfigService;

    /**
     * Ve la configuración actual de pagos
     * @return configuración actual
     */
    @GetMapping("/payment-config")
    public ResponseEntity<PaymentConfig> getPaymentConfiguration() {
        PaymentConfig config = paymentConfigService.getConfig();
        return ResponseEntity.ok(config);
    }

    /**
     * Cambia qué pasarelas de pago están activas
     * RF2: Panel para activar/desactivar las pasarelas
     * @param request nueva configuración
     * @return configuración actualizada
     */
    @PostMapping("/payment-config")
    public ResponseEntity<PaymentConfig> updatePaymentConfiguration(@RequestBody PaymentConfigRequest request) {
        PaymentConfig updatedConfig = paymentConfigService.updateConfig(
            request.isPaypalActivo(),
            request.isYapeActivo(),
            request.isPlinActivo()
        );
        return ResponseEntity.ok(updatedConfig);
    }
}

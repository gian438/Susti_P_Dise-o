package com.techsolution.gestion_app.controller.dto;

import lombok.Data;

/**
 * Para cambiar la configuración de pagos desde el panel de admin
 */
@Data
public class PaymentConfigRequest {
    
    private boolean paypalActivo;
    private boolean yapeActivo;
    private boolean plinActivo;
    
}
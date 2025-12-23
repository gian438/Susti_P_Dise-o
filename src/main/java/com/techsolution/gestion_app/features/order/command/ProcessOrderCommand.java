package com.techsolution.gestion_app.features.order.command;

import org.springframework.lang.NonNull;

import com.techsolution.gestion_app.service.OrderService;

public class ProcessOrderCommand implements Command {

    private final OrderService orderService;
    @NonNull
    private final Long orderId;

    public ProcessOrderCommand(OrderService orderService, @NonNull Long orderId) {
        this.orderService = orderService;
        this.orderId = orderId;
    }

    @Override
    public void execute() {
        orderService.processOrder(orderId);
    }
}

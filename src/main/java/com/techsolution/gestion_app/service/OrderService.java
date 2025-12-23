package com.techsolution.gestion_app.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.lang.NonNull;   
import org.springframework.stereotype.Service;

import com.techsolution.gestion_app.common.exception.InsufficientStockException;
import com.techsolution.gestion_app.common.exception.OrderNotFoundException;
import com.techsolution.gestion_app.common.exception.ProductNotFoundException;
import com.techsolution.gestion_app.domain.entities.Customer;
import com.techsolution.gestion_app.domain.entities.Order;
import com.techsolution.gestion_app.domain.entities.OrderItem;
import com.techsolution.gestion_app.domain.entities.Payment;
import com.techsolution.gestion_app.domain.entities.Product;
import com.techsolution.gestion_app.domain.enums.OrderStatus;
import com.techsolution.gestion_app.domain.enums.PaymentStatus;
import com.techsolution.gestion_app.features.order.command.Command;
import com.techsolution.gestion_app.features.order.command.CommandInvoker;
import com.techsolution.gestion_app.features.order.memento.Caretaker;
import com.techsolution.gestion_app.features.order.memento.OrderMemento;
import com.techsolution.gestion_app.features.order.memento.OrderOriginator;
import com.techsolution.gestion_app.features.order.strategy.PricingContext;
import com.techsolution.gestion_app.features.order.strategy.StandardPrice;
import com.techsolution.gestion_app.features.payment.adapter.PaymentService;
import com.techsolution.gestion_app.repository.OrderRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final CustomerService customerService;
    private final StockObserverService stockObserverService; 
    private final PricingContext pricingContext;
    private final PaymentService paymentService; // para los pagos
    private final CommandInvoker commandInvoker; // para guardar historial de lo que se hace

    // Para el patrón Memento
    private final OrderOriginator originator = new OrderOriginator();
    private final Caretaker caretaker = new Caretaker();

    // buscar una orden por su ID
    public Optional<Order> getOrderById(@NonNull Long id) {   
        return orderRepository.findById(id);
    }

    // hacer un pedido nuevo
    @Transactional
    public Order createOrder(@NonNull Order order) {   
        // guardamos como está antes de cambiar nada
        originator.setOrder(order);
        caretaker.addMemento(originator.saveState());

        order.setStatus(OrderStatus.PENDIENTE);
        order.setOrderDate(LocalDateTime.now());
        Customer customer = customerService.getCustomerById(order.getCustomer().getId());
        order.setCustomer(customer);

        pricingContext.setStrategy(new StandardPrice());
        double total = 0.0;

        for (OrderItem item : order.getOrderItems()) {
            Product product = productService.getProductById(item.getProduct().getId())
                    .orElseThrow(() -> new ProductNotFoundException(
                            "Producto no existe: " + item.getProduct().getId()));
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto: " + product.getProducto());
            }
            double priceForProduct = pricingContext.calculate(product);
            total += priceForProduct * item.getQuantity();
            item.setUnitPrice(priceForProduct);
            item.setProduct(product);
            item.setOrder(order);

            // Observer: checamos el stock y avisamos si queda poco
            stockObserverService.checkStock(product);
        }
        order.setTotalAmount(total);
        descontarStock(order);

        // hacemos el Payment automático
        Payment payment = new Payment();
        payment.setAmount(total);
        payment.setStatus(PaymentStatus.PENDIENTE);
        payment.setOrder(order);
        order.setPayment(payment);
        paymentService.savePayment(payment);

        // guardamos cómo quedó después de crearlo
        originator.setOrder(order);
        caretaker.addMemento(originator.saveState());

        return orderRepository.save(order);
    }

    // cambiar el estado del pago
    @Transactional
    public void updatePaymentStatus(@NonNull Long paymentId, @NonNull PaymentStatus status) {
        paymentService.updatePaymentStatus(paymentId, status);
    }

    // Volver al último estado que guardé (Memento)
    public void restoreLastState(@NonNull Order order) {
        OrderMemento memento = caretaker.undo();
        if (memento != null) {
            originator.setOrder(order);
            originator.restoreState(memento);
            orderRepository.save(order);
        }
    }

    // cambiar el estado de la orden
    @Transactional
    public Order updateOrderStatus(@NonNull Long orderId, @NonNull OrderStatus status) { 
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Pedido no encontrado: " + orderId));
        if (status == OrderStatus.ENTREGADO && !order.isStockDescontado()) {
            descontarStock(order);
        }
        if (status == OrderStatus.CANCELADO && order.isStockDescontado()) {
            restaurarStock(order);
        }
        order.setStatus(status);
        return orderRepository.save(order);
    }

    // quitar del stock
    private void descontarStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            if (product.getStock() < item.getQuantity()) {
                throw new InsufficientStockException(
                        "Stock insuficiente para el producto: " + product.getProducto());
            }
            product.setStock(product.getStock() - item.getQuantity());
            productService.saveProduct(product);

            // Observer: le decimos que cambió el stock
            stockObserverService.checkStock(product);
        }
        order.setStockDescontado(true);
    }

    // devolver al stock (cuando cancelas)
    private void restaurarStock(Order order) {
        for (OrderItem item : order.getOrderItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productService.saveProduct(product);

            // Observer: le decimos que cambió el stock
            stockObserverService.checkStock(product);
        }
        order.setStockDescontado(false);
    }

    // poner descuento a un pedido
    public void applyDiscount(@NonNull Long orderId, double percentage) { 
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Pedido no encontrado: " + orderId));
        if (percentage < 0 || percentage > 100) {
            throw new IllegalArgumentException("Porcentaje de descuento inválido");
        }
        double discountAmount = order.getTotalAmount() * (percentage / 100);
        order.setTotalAmount(order.getTotalAmount() - discountAmount);
        orderRepository.save(order);
    }

    // cancelar un pedido
    @Transactional
    public Order cancelOrder(@NonNull Long orderId) {  
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Pedido no encontrado: " + orderId));
        if (order.isStockDescontado()) {
            restaurarStock(order);
        }
        order.setStatus(OrderStatus.CANCELADO);
        return orderRepository.save(order);
    }

    // procesar orden
    @Transactional
    public Order processOrder(@NonNull Long orderId) {  
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Pedido no encontrado: " + orderId));
        order.setStatus(OrderStatus.PROCESANDO);
        return orderRepository.save(order);
    }
    // traer todas las órdenes
    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }
    // listar órdenes de un cliente
    public List<Order> getOrdersByCustomerId(Long customerId) {
        return orderRepository.findByCustomerId(customerId);
    }

    // Ver qué comandos se han ejecutado (RF7)
    public List<Command> getCommandHistory() {
        return commandInvoker.getHistory();
    }
}

package com.techsolution.gestion_app.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.techsolution.gestion_app.domain.entities.Product;
import com.techsolution.gestion_app.features.product.observer.InventoryObserver;
import com.techsolution.gestion_app.features.product.observer.ManagerObserver;
import com.techsolution.gestion_app.features.product.observer.PurchaseObserver;

// este servicio checa el stock y le avisa al gerente y compras cuando se acaba
@Service
public class StockObserverService {

    // checa el stock y manda alertas si hace falta
    public void checkStock(Product product) {
        // creamos la lista de observadores acá
        List<InventoryObserver> observers = new ArrayList<>();
        observers.add(new ManagerObserver());
        observers.add(new PurchaseObserver());

        // si el stock está bajo, le decimos a todos
        if (product.getStock() < product.getStockMinimo()) {
            for (InventoryObserver obs : observers) {
                obs.update(product);
            }
        }
    }

    // método para actualizar el stock y que salte la alerta automático
    public void updateStock(Product product, int nuevoStock) {
        product.setStock(nuevoStock); // actualizamos
        checkStock(product);          // checamos y notificamos
    }
}

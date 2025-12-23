package com.techsolution.gestion_app.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.techsolution.gestion_app.domain.entities.Product;
import com.techsolution.gestion_app.features.product.iterator.ProductCollection;
import com.techsolution.gestion_app.features.product.iterator.ProductIterator;
import com.techsolution.gestion_app.features.product.observer.ProductSubject;
import com.techsolution.gestion_app.repository.ProductRepository;

import lombok.NonNull;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductSubject productSubject;

    // constructor con Subject para el patrón Observer
    public ProductService(
            @NonNull ProductRepository productRepository,
            @NonNull ProductSubject productSubject) {
        this.productRepository = productRepository;
        this.productSubject = productSubject;
    }

    // traer todos los productos
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // iterator para navegar por el catálogo (para los RF11 y RF12)
    public ProductIterator getProductIterator() {
        List<Product> products = productRepository.findAll();
        ProductCollection collection = new ProductCollection(products);
        return collection.createIterator();
    }

    // buscar producto por su ID
    public Optional<Product> getProductById(@NonNull Long id) {
        return productRepository.findById(id);
    }

    // crear producto nuevo + activar Observer si hace falta
    public Product saveProduct(@NonNull Product product) {
        Product saved = productRepository.save(product);

        // si hay poco stock, avisar (le pasamos el producto)
        if (saved.getStock() < saved.getStockMinimo()) {
            productSubject.notifyObservers(saved);  // le avisa con el producto
        }

        return saved;
    }

    // borrar un producto
    public void deleteProduct(@NonNull Long id) {
        productRepository.deleteById(id);
    }

    // actualizar producto que ya existe + checar Observer
    public Product updateProduct(@NonNull Long id, @NonNull Product data) {
        Optional<Product> original = productRepository.findById(id);
        if (original.isEmpty()) {
            return null;
        }

        Product product = original.get();
        product.setProducto(data.getProducto());
        product.setDescripción(data.getDescripción());
        product.setPrecio(data.getPrecio());
        product.setStock(data.getStock());
        product.setCategoria(data.getCategoria());
        product.setStockMinimo(data.getStockMinimo()); // para el RF6

        Product updated = productRepository.save(product);

        // si stock < mínimo → avisar
        if (updated.getStock() < updated.getStockMinimo()) {
            productSubject.notifyObservers(updated);  // le avisa con el producto
        }

        return updated;
    }
}

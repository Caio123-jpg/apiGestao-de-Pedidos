package com.api.apigestorpedidos.Services;

import com.api.apigestorpedidos.Domain.Product.Product;
import com.api.apigestorpedidos.Domain.Product.ProductRequestDTO;
import com.api.apigestorpedidos.Domain.Product.ProductResponseDTO;
import com.api.apigestorpedidos.Repositories.OrderRepository;
import com.api.apigestorpedidos.Repositories.ProductRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    @Transactional
    public ProductResponseDTO buscarPorId(Long id){
        Product product = buscarProdutoPorId(id);

        return new ProductResponseDTO(product);
    }

    @Transactional
    public ProductResponseDTO cadastrarProduto(ProductRequestDTO dto){
        Product product = new Product(
                dto.name(),
                dto.preco(),
                dto.dataDeRegistro(),
                dto.estoque()
        );

        Product salvo = productRepository.save(product);

        return new ProductResponseDTO(product);
    }

    @Transactional
    public List<ProductResponseDTO> listarProdutos(){

        return productRepository.findAll()
                .stream()
                .map(ProductResponseDTO::new)
                .toList();
    }

    @Transactional
    public ProductResponseDTO atualizarProduto(Long id, ProductRequestDTO dto){
        Product product = buscarProdutoPorId(id);

        product.atualizarDados(dto.name(), dto.preco(), dto.estoque());

        return new ProductResponseDTO(product);
    }

    @Transactional
    public void excluirProduto(Long id){
        Product product = buscarProdutoPorId(id);

        if (orderRepository.existsById(id)){
            throw new IllegalStateException("Não é possível excluir um produto que possui um pedido registrado!");
        }

        productRepository.delete(product);
    }


    private Product buscarProdutoPorId(Long id){
        return productRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Cliente não encontrado")
                );
    }
}

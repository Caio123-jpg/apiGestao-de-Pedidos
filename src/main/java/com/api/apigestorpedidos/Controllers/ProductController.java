package com.api.apigestorpedidos.Controllers;

import com.api.apigestorpedidos.Domain.Product.ProductRequestDTO;
import com.api.apigestorpedidos.Domain.Product.ProductResponseDTO;
import com.api.apigestorpedidos.Services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponseDTO registrarProduto(@RequestBody @Valid ProductRequestDTO dto){
        return productService.cadastrarProduto(dto);
    }

    @GetMapping
    public List<ProductResponseDTO> listarProdutos() {
        return productService.listarProdutos();
    }

    @PutMapping("/{id}")
    public ProductResponseDTO atualizarProduto(@PathVariable Long id, @RequestBody @Valid ProductRequestDTO dto){
        return productService.atualizarProduto(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletarProduto(@PathVariable Long id){
        productService.excluirProduto(id);
    }
}

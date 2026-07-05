package com.aurevilux.backend.controller;

import com.aurevilux.backend.constant.CommonResponse;
import com.aurevilux.backend.constant.ResponseCode;
import com.aurevilux.backend.constant.ResponseMessage;
import com.aurevilux.backend.dto.ProductDTO;
import com.aurevilux.backend.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public ResponseEntity<CommonResponse> createProduct(@RequestBody ProductDTO productDTO) {
        try {
            ProductDTO createdProduct = productService.createProduct(productDTO);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new CommonResponse(ResponseCode.OPERATION_SUCCESS, createdProduct, "Product created successfully"));
        } catch (IllegalArgumentException exception) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<CommonResponse> getAllProducts() {
        List<ProductDTO> products = productService.getAllProducts();
        return ResponseEntity.ok(
                new CommonResponse(ResponseCode.OPERATION_SUCCESS, products, ResponseMessage.SUCCESS_MESSAGE)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<CommonResponse> getProductById(@PathVariable Long id) {
        try {
            ProductDTO product = productService.getProductById(id);
            return ResponseEntity.ok(
                    new CommonResponse(ResponseCode.OPERATION_SUCCESS, product, ResponseMessage.SUCCESS_MESSAGE)
            );
        } catch (IllegalArgumentException exception) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<CommonResponse> updateProduct(@PathVariable Long id, @RequestBody ProductDTO productDTO) {
        try {
            ProductDTO updatedProduct = productService.updateProduct(id, productDTO);
            return ResponseEntity.ok(
                    new CommonResponse(ResponseCode.OPERATION_SUCCESS, updatedProduct, "Product updated successfully")
            );
        } catch (IllegalArgumentException exception) {
            return buildErrorResponse(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<CommonResponse> deleteProduct(@PathVariable Long id) {
        try {
            productService.deleteProduct(id);
            return ResponseEntity.ok(
                    new CommonResponse(ResponseCode.OPERATION_SUCCESS, null, "Product deleted successfully")
            );
        } catch (IllegalArgumentException exception) {
            return buildErrorResponse(HttpStatus.NOT_FOUND, exception.getMessage());
        }
    }

    private ResponseEntity<CommonResponse> buildErrorResponse(HttpStatus httpStatus, String message) {
        return ResponseEntity.status(httpStatus)
                .body(new CommonResponse(ResponseCode.OPERATION_FAILED, message));
    }
}


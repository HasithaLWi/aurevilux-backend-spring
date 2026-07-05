package com.aurevilux.backend.service;

import com.aurevilux.backend.dto.ProductDTO;

import java.util.List;

public interface ProductService {

	ProductDTO createProduct(ProductDTO productDTO);

	ProductDTO updateProduct(Long id, ProductDTO productDTO);

	ProductDTO getProductById(Long id);

	List<ProductDTO> getAllProducts();

	void deleteProduct(Long id);
}

package com.aurevilux.backend.service.impl;

import com.aurevilux.backend.dto.ProductDTO;
import com.aurevilux.backend.entity.Product;
import com.aurevilux.backend.entity.Product.ProductColor;
import com.aurevilux.backend.entity.Product.ProductReview;
import com.aurevilux.backend.entity.Product.ProductSpecification;
import com.aurevilux.backend.enumaration.ProductCategory;
import com.aurevilux.backend.repository.ProductRepository;
import com.aurevilux.backend.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

	private final ProductRepository productRepository;

	@Override
	@Transactional
	public ProductDTO createProduct(ProductDTO productDTO) {
		validateRequiredFields(productDTO);
		if (productRepository.existsBySlug(productDTO.getSlug())) {
			throw new IllegalArgumentException("Product slug already exists");
		}

		Product savedProduct = productRepository.save(toEntity(productDTO));
		return toDTO(savedProduct);
	}

	@Override
	@Transactional
	public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
		Product existingProduct = productRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));

		validateUpdateFields(productDTO);
		if (productDTO.getSlug() != null && productRepository.existsBySlugAndIdNot(productDTO.getSlug(), id)) {
			throw new IllegalArgumentException("Product slug already exists");
		}

		mergeIntoEntity(existingProduct, productDTO);
		return toDTO(productRepository.save(existingProduct));
	}

	@Override
	@Transactional(readOnly = true)
	public ProductDTO getProductById(Long id) {
		return productRepository.findById(id)
				.map(this::toDTO)
				.orElseThrow(() -> new IllegalArgumentException("Product not found with id: " + id));
	}

	@Override
	@Transactional(readOnly = true)
	public List<ProductDTO> getAllProducts() {
		return productRepository.findAll().stream()
				.map(this::toDTO)
				.toList();
	}

	@Override
	@Transactional
	public void deleteProduct(Long id) {
		if (!productRepository.existsById(id)) {
			throw new IllegalArgumentException("Product not found with id: " + id);
		}

		productRepository.deleteById(id);
	}

	private void validateRequiredFields(ProductDTO productDTO) {
		if (productDTO == null) {
			throw new IllegalArgumentException("Product payload is required");
		}
		requireText(productDTO.getName(), "name");
		requireText(productDTO.getSlug(), "slug");
		if (productDTO.getPrice() == null) {
			throw new IllegalArgumentException("price is required");
		}
		requireText(productDTO.getCategory(), "category");
	}

	private void validateUpdateFields(ProductDTO productDTO) {
		if (productDTO == null) {
			throw new IllegalArgumentException("Product payload is required");
		}
		if (productDTO.getName() != null) {
			requireText(productDTO.getName(), "name");
		}
		if (productDTO.getSlug() != null) {
			requireText(productDTO.getSlug(), "slug");
		}
		if (productDTO.getCategory() != null) {
			requireText(productDTO.getCategory(), "category");
		}
	}

	private Product toEntity(ProductDTO productDTO) {
		ProductCategory category = parseCategory(productDTO.getCategory());

		return Product.builder()
				.name(productDTO.getName().trim())
				.slug(productDTO.getSlug().trim())
				.price(productDTO.getPrice())
				.rating(productDTO.getRating() != null ? productDTO.getRating() : 0.0)
				.reviewsCount(productDTO.getReviewsCount() != null ? productDTO.getReviewsCount() : 0)
				.category(category)
				.categoryLabel(productDTO.getCategoryLabel() != null ? productDTO.getCategoryLabel().trim() : defaultCategoryLabel(category))
				.description(productDTO.getDescription())
				.longDescription(productDTO.getLongDescription())
				.brand(productDTO.getBrand())
				.inStock(productDTO.getInStock() != null ? productDTO.getInStock() : Boolean.FALSE)
				.isBestSeller(productDTO.getIsBestSeller() != null ? productDTO.getIsBestSeller() : Boolean.FALSE)
				.isNewArrival(productDTO.getIsNewArrival() != null ? productDTO.getIsNewArrival() : Boolean.FALSE)
				.images(copyStrings(productDTO.getImages()))
				.sizes(copyStrings(productDTO.getSizes()))
				.colors(copyColors(productDTO.getColors()))
				.specifications(copySpecifications(productDTO.getSpecifications()))
				.reviews(copyReviews(productDTO.getReviews()))
				.build();
	}

	private void mergeIntoEntity(Product product, ProductDTO productDTO) {
		if (productDTO.getName() != null) {
			product.setName(productDTO.getName().trim());
		}
		if (productDTO.getSlug() != null) {
			product.setSlug(productDTO.getSlug().trim());
		}
		if (productDTO.getPrice() != null) {
			product.setPrice(productDTO.getPrice());
		}
		if (productDTO.getRating() != null) {
			product.setRating(productDTO.getRating());
		}
		if (productDTO.getReviewsCount() != null) {
			product.setReviewsCount(productDTO.getReviewsCount());
		}
		if (productDTO.getCategory() != null) {
			ProductCategory category = parseCategory(productDTO.getCategory());
			product.setCategory(category);
			if (productDTO.getCategoryLabel() == null) {
				product.setCategoryLabel(defaultCategoryLabel(category));
			}
		}
		if (productDTO.getCategoryLabel() != null) {
			product.setCategoryLabel(productDTO.getCategoryLabel().trim());
		}
		if (productDTO.getDescription() != null) {
			product.setDescription(productDTO.getDescription());
		}
		if (productDTO.getLongDescription() != null) {
			product.setLongDescription(productDTO.getLongDescription());
		}
		if (productDTO.getBrand() != null) {
			product.setBrand(productDTO.getBrand());
		}
		if (productDTO.getInStock() != null) {
			product.setInStock(productDTO.getInStock());
		}
		if (productDTO.getIsBestSeller() != null) {
			product.setIsBestSeller(productDTO.getIsBestSeller());
		}
		if (productDTO.getIsNewArrival() != null) {
			product.setIsNewArrival(productDTO.getIsNewArrival());
		}
		if (productDTO.getImages() != null) {
			product.setImages(copyStrings(productDTO.getImages()));
		}
		if (productDTO.getSizes() != null) {
			product.setSizes(copyStrings(productDTO.getSizes()));
		}
		if (productDTO.getColors() != null) {
			product.setColors(copyColors(productDTO.getColors()));
		}
		if (productDTO.getSpecifications() != null) {
			product.setSpecifications(copySpecifications(productDTO.getSpecifications()));
		}
		if (productDTO.getReviews() != null) {
			product.setReviews(copyReviews(productDTO.getReviews()));
		}
	}

	private ProductDTO toDTO(Product product) {
		return ProductDTO.builder()
				.id(String.valueOf(product.getId()))
				.name(product.getName())
				.slug(product.getSlug())
				.price(product.getPrice())
				.rating(product.getRating())
				.reviewsCount(product.getReviewsCount())
				.category(product.getCategory() != null ? product.getCategory().name() : null)
				.categoryLabel(product.getCategoryLabel())
				.description(product.getDescription())
				.longDescription(product.getLongDescription())
				.images(copyStrings(product.getImages()))
				.colors(copyColorsToDTO(product.getColors()))
				.sizes(copyStrings(product.getSizes()))
				.brand(product.getBrand())
				.inStock(product.getInStock())
				.isBestSeller(product.getIsBestSeller())
				.isNewArrival(product.getIsNewArrival())
				.specifications(copySpecificationsToDTO(product.getSpecifications()))
				.reviews(copyReviewsToDTO(product.getReviews()))
				.build();
	}

	private List<String> copyStrings(List<String> values) {
		return values == null ? new ArrayList<>() : new ArrayList<>(values);
	}

	private List<ProductColor> copyColors(List<ProductDTO.ProductColorDTO> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductColor> colors = new ArrayList<>();
		for (ProductDTO.ProductColorDTO colorDTO : values) {
			if (colorDTO == null) {
				continue;
			}
			colors.add(new ProductColor(colorDTO.getName(), colorDTO.getValue()));
		}
		return colors;
	}

	private List<ProductDTO.ProductColorDTO> copyColorsToDTO(List<ProductColor> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductDTO.ProductColorDTO> colors = new ArrayList<>();
		for (ProductColor color : values) {
			if (color == null) {
				continue;
			}
			colors.add(ProductDTO.ProductColorDTO.builder()
					.name(color.getName())
					.value(color.getValue())
					.build());
		}
		return colors;
	}

	private List<ProductSpecification> copySpecifications(List<ProductDTO.ProductSpecificationDTO> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductSpecification> specifications = new ArrayList<>();
		for (ProductDTO.ProductSpecificationDTO specificationDTO : values) {
			if (specificationDTO == null) {
				continue;
			}
			specifications.add(new ProductSpecification(specificationDTO.getLabel(), specificationDTO.getValue()));
		}
		return specifications;
	}

	private List<ProductDTO.ProductSpecificationDTO> copySpecificationsToDTO(List<ProductSpecification> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductDTO.ProductSpecificationDTO> specifications = new ArrayList<>();
		for (ProductSpecification specification : values) {
			if (specification == null) {
				continue;
			}
			specifications.add(ProductDTO.ProductSpecificationDTO.builder()
					.label(specification.getLabel())
					.value(specification.getValue())
					.build());
		}
		return specifications;
	}

	private List<ProductReview> copyReviews(List<ProductDTO.ProductReviewDTO> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductReview> reviews = new ArrayList<>();
		for (ProductDTO.ProductReviewDTO reviewDTO : values) {
			if (reviewDTO == null) {
				continue;
			}
			reviews.add(new ProductReview(
					reviewDTO.getId(),
					reviewDTO.getName(),
					reviewDTO.getRating(),
					parseDate(reviewDTO.getDate()),
					reviewDTO.getComment()
			));
		}
		return reviews;
	}

	private List<ProductDTO.ProductReviewDTO> copyReviewsToDTO(List<ProductReview> values) {
		if (values == null) {
			return new ArrayList<>();
		}

		List<ProductDTO.ProductReviewDTO> reviews = new ArrayList<>();
		for (ProductReview review : values) {
			if (review == null) {
				continue;
			}
			reviews.add(ProductDTO.ProductReviewDTO.builder()
					.id(review.getId())
					.name(review.getName())
					.rating(review.getRating())
					.date(review.getDate() != null ? review.getDate().toString() : null)
					.comment(review.getComment())
					.build());
		}
		return reviews;
	}

	private LocalDateTime parseDate(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		try {
			return LocalDateTime.parse(value);
		} catch (DateTimeParseException exception) {
			throw new IllegalArgumentException("Invalid review date format. Use ISO-8601 date-time format.");
		}
	}

	private ProductCategory parseCategory(String category) {
		try {
			return ProductCategory.valueOf(category.trim().toUpperCase(Locale.ROOT));
		} catch (IllegalArgumentException exception) {
			throw new IllegalArgumentException("Invalid category value: " + category);
		}
	}

	private String defaultCategoryLabel(ProductCategory category) {
		return switch (category) {
			case WOMEN -> "Women";
			case MEN -> "Men";
			case ACCESSORIES -> "Accessories";
			case NEW_ARRIVALS -> "New Arrivals";
		};
	}

	private void requireText(String value, String fieldName) {
		if (value == null || value.trim().isEmpty()) {
			throw new IllegalArgumentException(fieldName + " is required");
		}
	}
}

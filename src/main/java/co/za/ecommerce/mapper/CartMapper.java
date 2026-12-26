package co.za.ecommerce.mapper;

import co.za.ecommerce.dto.cart.CartDTO;
import co.za.ecommerce.dto.cart.CartItemsDTO;
import co.za.ecommerce.dto.product.ProductDTO;
import co.za.ecommerce.model.Cart;
import co.za.ecommerce.model.CartItems;
import co.za.ecommerce.model.Product;
import co.za.ecommerce.utils.ValueUtil;

import java.util.List;
import java.util.stream.Collectors;

import static java.time.LocalDateTime.now;

public class CartMapper {

    public static CartDTO toDTO(Cart cart) {
        if (cart == null) return null;
        CartDTO dto = new CartDTO();

        List<CartItems> items = cart.getCartItems() != null ? cart.getCartItems() : List.of();
        dto.setCartItems(items.stream().map(CartMapper::toCartItemsDTO).collect(Collectors.toList()));

        // Cart-level money breakdown so the frontend reads it directly (no client-side derivation).
        double subtotal = items.stream().mapToDouble(CartItems::getProductPrice).sum();
        double discount = items.stream().mapToDouble(CartItems::getDiscount).sum();
        double tax = items.stream().mapToDouble(CartItems::getTax).sum();
        double total = (subtotal - discount) + tax;

        dto.setSubtotal(ValueUtil.round(subtotal, 2));
        dto.setTax(ValueUtil.round(tax, 2));
        dto.setTotal(ValueUtil.round(total, 2));
        // Deprecated alias — equals subtotal, kept for backwards compatibility.
        dto.setTotalPrice(ValueUtil.round(subtotal, 2));
        return dto;
    }

    static CartItemsDTO toCartItemsDTO(CartItems item) {
        if (item == null) return null;
        CartItemsDTO dto = new CartItemsDTO();
        dto.setQuantity(item.getQuantity());
        dto.setDiscount(item.getDiscount());
        dto.setTax(item.getTax());
        dto.setProductPrice(item.getProductPrice());
        dto.setProductDTO(toProductDTO(item.getProduct()));
        return dto;
    }

    static ProductDTO toProductDTO(Product product) {
        if (product == null) return null;

        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId() != null ? product.getId().toHexString() : null);
        dto.setCreatedAt(product.getCreatedAt());
        dto.setUpdatedAt(product.getUpdatedAt());
        dto.setTitle(product.getTitle());
        dto.setDescription(product.getDescription());
        dto.setCategory(product.getCategory());
        dto.setPrice(product.getPrice());
        dto.setRate(product.getRate());
        dto.setQuantity(product.getQuantity());
        dto.setImageUrls(product.getImageUrls());

        return dto;
    }

    public static Cart fromDTO(CartDTO dto) {
        if (dto == null) return null;
        Cart cart = new Cart();
        cart.setUpdatedAt(now());
        if (dto.getCartItems() != null) {
            cart.setCartItems(dto.getCartItems().stream()
                    .map(CartMapper::fromCartItemsDTO)
                    .collect(Collectors.toList()));
        }
        return cart;
    }

    private static CartItems fromCartItemsDTO(CartItemsDTO dto) {
        if (dto == null) return null;
        CartItems item = new CartItems();
        item.setQuantity(dto.getQuantity());
        item.setDiscount(dto.getDiscount());
        item.setTax(dto.getTax());
        item.setProductPrice(dto.getProductPrice());
        item.setProduct(fromProductDTO(dto.getProductDTO()));
        return item;
    }

    private static Product fromProductDTO(ProductDTO dto) {
        if (dto == null) return null;
        Product product = new Product();
        if (dto.getId() != null) {
            product.setId(new org.bson.types.ObjectId(dto.getId()));
        }
        product.setCreatedAt(dto.getCreatedAt());
        product.setUpdatedAt(now());
        product.setTitle(dto.getTitle());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory());
        product.setImageUrls(dto.getImageUrls());
        product.setPrice(dto.getPrice());
        product.setRate(dto.getRate());
        product.setQuantity(dto.getQuantity());
        return product;
    }
}

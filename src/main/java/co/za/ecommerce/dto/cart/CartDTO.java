package co.za.ecommerce.dto.cart;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.util.List;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private List<CartItemsDTO> cartItems;

    /** Pre-tax goods total (sum of each item's price × quantity). */
    private double subtotal;

    /** Total VAT across all items. */
    private double tax;

    /** Amount payable: subtotal − discount + tax. */
    private double total;

    /**
     * @deprecated Misnamed — holds the pre-tax {@link #subtotal}, not the payable total.
     * Retained for backwards compatibility; use {@link #subtotal}/{@link #tax}/{@link #total}.
     */
    @Deprecated
    private double totalPrice;
}

package in.Bhagya.foodiesapi.service;

import in.Bhagya.foodiesapi.io.CartRequest;
import in.Bhagya.foodiesapi.io.CartResponse;

public interface CartService {

    CartResponse addToCart(CartRequest request);
    CartResponse getCart();

    void clearCart();

    CartResponse removeFromCart(CartRequest cartRequest);

    CartResponse deleteItemFromCart(String foodId);

}

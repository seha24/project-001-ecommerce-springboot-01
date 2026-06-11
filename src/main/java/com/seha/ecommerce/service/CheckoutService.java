package com.seha.ecommerce.service;

import com.seha.ecommerce.dto.Purchase;
import com.seha.ecommerce.dto.PurchaseResponse;

public interface CheckoutService {

    PurchaseResponse placeOrder(Purchase purchase);

}

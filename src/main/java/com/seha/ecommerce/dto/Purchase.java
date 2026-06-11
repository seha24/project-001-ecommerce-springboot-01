package com.seha.ecommerce.dto;


import com.seha.ecommerce.entity.Address;
import com.seha.ecommerce.entity.Customer;
import com.seha.ecommerce.entity.Order;
import com.seha.ecommerce.entity.OrderItem;
import lombok.Data;

import java.util.Set;

@Data
public class Purchase {

    private Customer customer;
    private Address shippingAddress;
    private Address billingAddress;
    private Order order;
    private Set<OrderItem> orderItems;

}

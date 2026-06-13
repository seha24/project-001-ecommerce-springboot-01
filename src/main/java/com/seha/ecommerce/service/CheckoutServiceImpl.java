package com.seha.ecommerce.service;

import com.seha.ecommerce.dao.CustomerRepository;
import com.seha.ecommerce.dto.Purchase;
import com.seha.ecommerce.dto.PurchaseResponse;
import com.seha.ecommerce.entity.Customer;
import com.seha.ecommerce.entity.Order;
import com.seha.ecommerce.entity.OrderItem;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.UUID;

@Service
public class CheckoutServiceImpl implements  CheckoutService{

    private CustomerRepository customerRepository;

    @Autowired
    public CheckoutServiceImpl(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    @Override
    @Transactional
    public PurchaseResponse placeOrder(Purchase purchase) {
        //retrieve the order info from DTO
        Order order = purchase.getOrder();

        //generate tracking number
        String orderTrackingNumber = generateOrderTrackingNumber();
        order.setOrderTrackingNumber(orderTrackingNumber);

        //populate order with orderItems
        Set<OrderItem> orderItems = purchase.getOrderItems();
        orderItems.forEach(item -> order.add(item));

        //populate order with billingAddress and shippingAddress
        order.setBillingAddress(purchase.getBillingAddress());
        order.setShippingAddress(purchase.getShippingAddress());

        //populate customer with order
        Customer customer = purchase.getCustomer();

        // --- refactor: check if the customer email already exist in database
        String emailToCheck = customer.getEmail();

        // --- return the customer or null if the email is new
        Customer customerFromDB = customerRepository.findByEmail(emailToCheck);

        if (customerFromDB != null){
            //customer with email to check already exist in db
            customer = customerFromDB;
        }
        

        customer.add(order);

        //save to the database
        customerRepository.save(customer);


        //return a purchaseResponse
        return new PurchaseResponse(orderTrackingNumber);
    }

    private String generateOrderTrackingNumber() {
        //generate random UUID number (UUID-version4)
        return UUID.randomUUID().toString();
    }
}

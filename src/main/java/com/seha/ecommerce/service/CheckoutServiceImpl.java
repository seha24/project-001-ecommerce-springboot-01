package com.seha.ecommerce.service;

import com.seha.ecommerce.dao.CustomerRepository;
import com.seha.ecommerce.dto.PaymentInfo;
import com.seha.ecommerce.dto.Purchase;
import com.seha.ecommerce.dto.PurchaseResponse;
import com.seha.ecommerce.entity.Customer;
import com.seha.ecommerce.entity.Order;
import com.seha.ecommerce.entity.OrderItem;
import com.stripe.model.PaymentIntent;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;

import java.util.*;

@Service
public class CheckoutServiceImpl implements  CheckoutService{

    private CustomerRepository customerRepository;

    @Autowired
    public CheckoutServiceImpl(CustomerRepository customerRepository,
                               @Value("${stripe.key.secret}" )String secretKey)
    {
        this.customerRepository = customerRepository;

        //
        Stripe.apiKey = secretKey;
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


    @Override
    public PaymentIntent createPaymentIntent(PaymentInfo paymentInfo) throws StripeException {

        List<String> paymentMethodTypes = new ArrayList<>();
        paymentMethodTypes.add("card");

        Map<String,Object> params = new HashMap<>();
        params.put("amount", paymentInfo.getAmount());
        params.put("currency", paymentInfo.getCurrency());
        params.put("payment_method_types", paymentMethodTypes);
	    params.put("description", "purchase from seha ecommerce");
	    params.put("receipt_email", paymentInfo.getReceiptEmail());


        //communication with stripe backend server happens, and return a PaymentIntent object
        //the PaymentIntent object contains the client secret, that the angular client need
        return PaymentIntent.create(params);
    }

    private String generateOrderTrackingNumber() {
        //generate random UUID number (UUID-version4)
        return UUID.randomUUID().toString();
    }
}

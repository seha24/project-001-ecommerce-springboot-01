package com.seha.ecommerce.dao;

import com.seha.ecommerce.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;


//---  http://localhost:8080/api/orders/search/findByCustomerEmail?email=seha@seha.com
@RepositoryRestResource
public interface OrderRepository extends JpaRepository<Order,Long> {



    //--- query created by spring data rest: SELECT * FROM orders LEFT OUTER JOIN ON orders.customer_id=customer.id WHERE customer.email=:email
    //Page<Order> findByCustomerEmail(@Param("email") String email, Pageable pageable);

    //--- query created by spring data rest:
    // SELECT * FROM orders LEFT OUTER JOIN ON orders.customer_id=customer.id WHERE customer.email=:email ORDER BY orders.date_creadted DESC
    Page<Order> findByCustomerEmailOrderByDateCreatedDesc(@Param("email") String email, Pageable pageable);
}

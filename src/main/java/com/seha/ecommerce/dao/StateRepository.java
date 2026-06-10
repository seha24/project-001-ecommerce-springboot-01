package com.seha.ecommerce.dao;

import com.seha.ecommerce.entity.State;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.web.bind.annotation.CrossOrigin;

import java.util.List;


//--- http://localhost:8080/api/states/search/findByCountryCode?code=TN
//--- http://localhost:8080/api/states
@CrossOrigin("http://localhost:4200")
public interface StateRepository extends JpaRepository<State, Integer> {

    List<State> findByCountryCode(@Param("code") String code);


}

package com.seha.ecommerce.dao;

import com.seha.ecommerce.entity.Country;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
//import org.springframework.web.bind.annotation.CrossOrigin;


//--- http://localhost:8080/api/countries
//@CrossOrigin("http://localhost:4200") // can be removed because cors is now configured in DataRestConfig
@RepositoryRestResource(collectionResourceRel = "countries", path = "countries")
public interface CountryRepository extends JpaRepository<Country,Integer> {
}

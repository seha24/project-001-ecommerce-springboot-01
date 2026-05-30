package com.seha.ecommerce.config;

import com.seha.ecommerce.entity.Product;
import com.seha.ecommerce.entity.ProductCategory;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;


@Configuration
public class DataRestConfig implements RepositoryRestConfigurer {

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        RepositoryRestConfigurer.super.configureRepositoryRestConfiguration(config, cors);

        HttpMethod[] unsupportedActions1 = {HttpMethod.PUT,
                                            HttpMethod.POST,
                                            HttpMethod.DELETE};

        //disable http methods for Product (put,post,delete) [for a simple item or a collection], which make it read only
        config.getExposureConfiguration()
                .forDomainType(Product.class)
                .withItemExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1))
                .withCollectionExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1));


        //disable http methods for ProductCategory (put,post,delete) [for a simple item or a collection], which make it read only
        config.getExposureConfiguration()
                .forDomainType(ProductCategory.class)
                .withItemExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1))
                .withCollectionExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1));


    }
}

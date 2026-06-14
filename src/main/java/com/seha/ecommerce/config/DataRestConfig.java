package com.seha.ecommerce.config;

import com.seha.ecommerce.entity.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.metamodel.EntityType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.rest.core.config.RepositoryRestConfiguration;
import org.springframework.data.rest.webmvc.config.RepositoryRestConfigurer;
import org.springframework.http.HttpMethod;
import org.springframework.web.servlet.config.annotation.CorsRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


@Configuration
public class DataRestConfig implements RepositoryRestConfigurer {

    @Value("${allowed.origins}")
    private String[] allowedOrigins;


    private EntityManager entityManager;

    @Autowired
    public DataRestConfig(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public void configureRepositoryRestConfiguration(RepositoryRestConfiguration config, CorsRegistry cors) {
        RepositoryRestConfigurer.super.configureRepositoryRestConfiguration(config, cors);

        HttpMethod[] unsupportedActions1 = {HttpMethod.PUT,
                                            HttpMethod.POST,
                                            HttpMethod.DELETE,
                                            HttpMethod.PATCH};

        //disable http methods for Product (put,post,delete,patch) [for a simple item or a collection], which make it read only
        disableHttpMethods(Product.class, config, unsupportedActions1);

        //disable http methods for ProductCategory (put,post,delete,patch) [for a simple item or a collection], which make it read only
        disableHttpMethods(ProductCategory.class, config, unsupportedActions1);

        //disable http methods for Country (put,post,delete,patch) [for a simple item or a collection], which make it read only
        disableHttpMethods(Country.class, config, unsupportedActions1);

        //disable http methods for State (put,post,delete,patch) [for a simple item or a collection], which make it read only
        disableHttpMethods(State.class, config, unsupportedActions1);

        //disable http methods for Order (put,post,delete,patch) [for a simple item or a collection], which make it read only
        disableHttpMethods(Order.class, config, unsupportedActions1);



        //method to expose the ids
        exposeId(config);

        //configure the CORS mapping for Spring Data Rest
        cors.addMapping(config.getBasePath() + "/**").allowedOrigins(allowedOrigins);

    }

    private static void disableHttpMethods(Class aClass, RepositoryRestConfiguration config, HttpMethod[] unsupportedActions1) {
        config.getExposureConfiguration()
                .forDomainType(aClass)
                .withItemExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1))
                .withCollectionExposure((metdata, httpMethods)
                        -> httpMethods.disable(unsupportedActions1));
    }

    private void exposeId(RepositoryRestConfiguration config) {
        // ---1 get a list of all entity classes from the entityManager
        Set<EntityType<?>> entities = entityManager.getMetamodel().getEntities();

        //---2 create an array of the entities type
        List<Class> entityClasses = new ArrayList<>();

        // ---3 fill the array with the entities type
        for (var entity : entities){
            entityClasses.add(entity.getJavaType());
        }

        // ---4 expose the entity ids for the array of entity/domain types
        Class[] domainTypes = entityClasses.toArray(new Class[0]);
        config.exposeIdsFor(domainTypes); //array of classes to expose the ids for

    }
}

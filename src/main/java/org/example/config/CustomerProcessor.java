package org.example.config;

import org.example.entity.Customer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemProcessor;

public class CustomerProcessor implements ItemProcessor<Customer, Customer> {

    private static final Logger log = LoggerFactory.getLogger(CustomerProcessor.class);

    @Override
    public Customer process(Customer customer) throws Exception {
        log.info("Processing id={} on thread={}", customer.getId(), Thread.currentThread().getName());
        if (customer.getCountry().equals("United States")) {
            return customer; //will go to writer
        } else {
            return null; //will not go to writer
        }
    }
}
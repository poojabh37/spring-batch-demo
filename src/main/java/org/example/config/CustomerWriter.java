package org.example.config;

import org.example.entity.Customer;
import org.example.repository.CustomerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.item.ItemWriter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CustomerWriter implements ItemWriter<Customer> {

    private static final Logger log = LoggerFactory.getLogger(CustomerWriter.class);

    @Autowired
    private CustomerRepository customerRepository;

    @Override
    public void write(List<? extends Customer> items) throws Exception {
        log.info("Writing {} items on thread={}", items.size(), Thread.currentThread().getName());
        for (Customer c : items) {
            log.info("Writing id={} on thread={}", c.getId(), Thread.currentThread().getName());
            customerRepository.save(c);
        }
    }
}
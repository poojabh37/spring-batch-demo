package org.example.config;

import org.example.constants.Constants;
import org.example.entity.Customer;
import org.example.repository.CustomerRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.batch.core.configuration.annotation.JobBuilderFactory;
import org.springframework.batch.core.configuration.annotation.StepBuilderFactory;
import org.springframework.batch.item.data.RepositoryItemWriter;
import org.springframework.batch.item.file.FlatFileItemReader;
import org.springframework.batch.item.file.LineMapper;
import org.springframework.batch.item.file.mapping.BeanWrapperFieldSetMapper;
import org.springframework.batch.item.file.mapping.DefaultLineMapper;
import org.springframework.batch.item.file.mapping.FieldSetMapper;
import org.springframework.batch.item.file.transform.DelimitedLineTokenizer;
import org.springframework.batch.item.file.transform.LineTokenizer;
import org.springframework.batch.item.support.SynchronizedItemStreamReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.task.SimpleAsyncTaskExecutor;
import org.springframework.core.task.TaskExecutor;

@Configuration
@EnableBatchProcessing
public class SpringBatchConfig {

    @Autowired
    private JobBuilderFactory jobBuilderFactory;

    @Autowired
    private StepBuilderFactory stepBuilderFactory;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private CustomerWriter customerWriter;

    //Job

    @Bean
    public Job importCustomersFromCSVJob() {
        return jobBuilderFactory.get("importCustomersFromCSVJob")
                .flow(csvStep())
                //.next(step2())
                .end()
                .build();
    }

    // Step

    @Bean
    public Step csvStep() {
        return stepBuilderFactory.get("csv-step")
                .<Customer, Customer>chunk(10)  // Input - Customer, Output - Customer
                .reader(reader())
                .processor(processor())
                .writer(customerWriter)
                .taskExecutor(taskExecutor())
                .listener(loggingStepListener()) // register listener
                .build();
    }


    // Wrap non-thread-safe FlatFileItemReader for multi-threaded step execution
    // @Bean
    public SynchronizedItemStreamReader<Customer> synchronizedReader() {
        SynchronizedItemStreamReader<Customer> sync = new SynchronizedItemStreamReader<>();
        sync.setDelegate(reader()); // delegate is your existing FlatFileItemReader<Customer> bean
        return sync;
    }

    //Item Reader

    @Bean
    public FlatFileItemReader<Customer> reader() {
        FlatFileItemReader<Customer> itemReader = new FlatFileItemReader<>();
        itemReader.setResource(new ClassPathResource("customers.csv"));
        itemReader.setName("csvReader");
        itemReader.setLinesToSkip(1); //skip header
        itemReader.setLineMapper(lineMapper());
        return itemReader;
    }

    private LineMapper<Customer> lineMapper() {
        DefaultLineMapper<Customer> lineMapper = new DefaultLineMapper<>();
        lineMapper.setLineTokenizer(delimitedLineTokenizer());
        lineMapper.setFieldSetMapper(fieldSetMapper());
        return lineMapper;
    }

    private LineTokenizer delimitedLineTokenizer() {
        //splits the  line as per delimiter
        DelimitedLineTokenizer lineTokenizer = new DelimitedLineTokenizer();
        lineTokenizer.setDelimiter(Constants.COMMA_DELIMITER);
        lineTokenizer.setStrict(false);
        lineTokenizer.setNames("id", "firstName", "lastName", "email", "gender", "contactNo", "country", "dob");
        return lineTokenizer;
    }

    private FieldSetMapper<Customer> fieldSetMapper() {
        BeanWrapperFieldSetMapper<Customer> fieldSetMapper = new BeanWrapperFieldSetMapper<>();
        fieldSetMapper.setTargetType(Customer.class);
        return fieldSetMapper;
    }


    // Item Processor

    @Bean
    public CustomerProcessor processor() {
        return new CustomerProcessor();
    }

    // Item Writer

    @Bean
    public RepositoryItemWriter<Customer> writer() {
        RepositoryItemWriter<Customer> writer = new RepositoryItemWriter<>();
        writer.setRepository(customerRepository);
        writer.setMethodName("save");
        return writer;
    }

    @Bean
    public LoggingStepListener loggingStepListener() {
        return new LoggingStepListener();
    }


    // for async execution
    @Bean
    public TaskExecutor taskExecutor() {
        SimpleAsyncTaskExecutor asyncTaskExecutor = new SimpleAsyncTaskExecutor("spring_batch");
        asyncTaskExecutor.setConcurrencyLimit(10);
        return asyncTaskExecutor;
    }

}

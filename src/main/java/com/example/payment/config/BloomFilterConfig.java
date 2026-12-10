
package com.example.payment.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.payment.bloomfilter.BloomFilter;

@Configuration
public class BloomFilterConfig {

    @Bean
    public BloomFilter bloomFilter() {

        // Expected capacity: 1 million transactions
        // False-positive probability: 1%

        int bitArraySize = 9585059;
        int numberOfHashFunctions = 7;

        return new BloomFilter(
                bitArraySize,
                numberOfHashFunctions
        );
    }
}

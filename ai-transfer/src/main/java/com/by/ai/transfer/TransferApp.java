package com.by.ai.transfer;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Hello world!
 *
 */
@SpringBootApplication
@MapperScan({"com.by.ai.transfer.mapper","com.by.ai.transfer.dao"})
public class TransferApp
{
    public static void main( String[] args )
    {
        SpringApplication.run(TransferApp.class, args);
    }
}

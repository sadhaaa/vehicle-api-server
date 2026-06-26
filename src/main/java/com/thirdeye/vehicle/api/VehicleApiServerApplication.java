/**
 * 
 * Copyright (c) 2020. 3rd Eye. All Rights Reserved.
 */
package com.thirdeye.vehicle.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Import;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import com.thirdeye.api.common.util.DateMapper;


@Import(   DateMapper.class )
@SpringBootApplication
@EnableAsync
@EnableCaching
@EnableScheduling
public class VehicleApiServerApplication {

  public static void main(String[] args) {
    SpringApplication.run(VehicleApiServerApplication.class, args);
  }
  
}

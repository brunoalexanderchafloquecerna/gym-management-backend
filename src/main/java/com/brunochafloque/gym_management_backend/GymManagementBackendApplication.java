package com.brunochafloque.gym_management_backend;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.modulith.Modulith;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@Modulith(sharedModules = "shared")
@OpenAPIDefinition(info = @Info(title = "Gym Management API", version = "v1.0.0", description = "REST API for gym management."))
public class GymManagementBackendApplication {

  static void main(String[] args) {
    SpringApplication.run(GymManagementBackendApplication.class, args);
  }

}

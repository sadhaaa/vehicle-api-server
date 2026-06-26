package com.thirdeye.vehicle.api.config;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import springfox.documentation.builders.AuthorizationScopeBuilder;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.AuthorizationScope;
import springfox.documentation.service.OAuth2Scheme;
import springfox.documentation.service.SecurityReference;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spi.service.contexts.SecurityContext;
import springfox.documentation.spring.web.plugins.Docket;


@Configuration
public class SpringFoxConfig implements WebMvcConfigurer {

  @Value("${info.app.artifact:api-server}")
  private String appName;

  @Value("${info.app.version:0.0.0}")
  private String version;

  @Value("${info.app.description:app}")
  private String desc;

  @Autowired(required = false)
  private BuildProperties buildProperties;

  @Value("${keycloak.auth-server-url:https://auth.dev.3rdeyecam.com/auth}/realms/TEST-RM/protocol/openid-connect/auth")
  private String authLink;

  @Value("${keycloak.auth-server-url:https://auth.dev.3rdeyecam.com/auth}/realms/TEST-RM/protocol/openid-connect/token")
  private String tokenLink;


  @Bean
  public Docket api() {

    // adding build info so we can tell if this was official build or nightly/local
    if (buildProperties != null) {
      version = String.format("%s %s", buildProperties.getVersion(), buildProperties.getTime().toString());
    }

    ApiInfo apiInfo = new ApiInfo(appName, null, version, null, null, null, null, new ArrayList<>());

    AuthorizationScope[] scopes = new AuthorizationScope[] {
        new AuthorizationScopeBuilder().scope("full").description("full scope allowed").build()};

    SecurityContext securityContext = SecurityContext.builder()
        .securityReferences(Collections.singletonList(new SecurityReference("Authorization", scopes)))
        .build();

    // create swagger docket, assume consistent naming convention to the api controllers
    Docket docket = new Docket(DocumentationType.OAS_30)
        .select()
        .apis(RequestHandlerSelectors.basePackage(this.getClass().getPackageName().replaceAll("[^\\.]+$", "controller.impl")))
        .build()
        .apiInfo(apiInfo)
        .securityContexts(Collections.singletonList(securityContext))
        .securitySchemes(Arrays.asList(
            OAuth2Scheme.OAUTH2_AUTHORIZATION_CODE_FLOW_BUILDER
                .name("Authorization")
                .authorizationUrl(authLink)
                .tokenUrl(tokenLink)
                .refreshUrl(tokenLink)
                .scopes(Arrays.asList(scopes))
                .build()));

    return docket;
  }

  
  @Override
  public void addViewControllers(final ViewControllerRegistry registry) {
    registry.addRedirectViewController("/", "/swagger-ui/");
  }
  
}

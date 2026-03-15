package guru.qa.rangiffler.config;

import guru.qa.rangiffler.service.utils.GqlVoidScalar;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.graphql.execution.RuntimeWiringConfigurer;
import org.springframework.oxm.jaxb.Jaxb2Marshaller;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Configuration
public class RangifflerGatewayServiceConfig {

    public static final int ONE_MB = 1024 * 1024;
    public static final String OPEN_API_AUTH_SCHEME = "bearer";

    private final String rangifflerUserdataBaseUri;
    private final String rangifflerGatewayBaseUri;
    private final String userdataClient;

    @Autowired
    public RangifflerGatewayServiceConfig(@Value("${rangiffler-userdata.base-uri}") String rangifflerUserdataBaseUri,
                                          @Value("${rangiffler-gateway.base-uri}") String rangifflerGatewayBaseUri,
                                          @Value("${rangiffler-userdata.client}") String userdataClient) {
        this.rangifflerUserdataBaseUri = rangifflerUserdataBaseUri;
        this.rangifflerGatewayBaseUri = rangifflerGatewayBaseUri;
        this.userdataClient = userdataClient;
    }

    @Bean
    public Jaxb2Marshaller marshaller() {
        Jaxb2Marshaller marshaller = new Jaxb2Marshaller();
        marshaller.setContextPath("jaxb.userdata");
        return marshaller;
    }

    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder.build();
    }

    @Bean
    public OpenAPI openAPI() {
        Server server = new Server();
        server.setUrl(rangifflerGatewayBaseUri);
        return new OpenAPI()
                .servers(List.of(server))
                .info(new Info()
                        .title("Rangiffler Gateway API Documentation")
                        .version("1.0")
                        .description("API documentation with Swagger and SpringDoc"))
                .addSecurityItem(new SecurityRequirement().addList(OPEN_API_AUTH_SCHEME))
                .components(new Components()
                        .addSecuritySchemes(OPEN_API_AUTH_SCHEME, new SecurityScheme()
                                .name(OPEN_API_AUTH_SCHEME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")));
    }

    @Bean
    public RuntimeWiringConfigurer runtimeWiringConfigurer() {
        return wiringBuilder -> wiringBuilder.scalar(GqlVoidScalar.Void);
    }
}

package lat.luisdias.stock_app_main_service.stock.infra.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

@Configuration
public class StaticResourceConfig implements WebMvcConfigurer {

    @Value("${app.storage.root-dir}")
    private String rootDir;

    @Value("${app.storage.public-base-path:/files}")
    private String publicBasePath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path storagePath = Paths.get(rootDir).toAbsolutePath().normalize();
        String resourceLocation = storagePath.toUri().toString();

        String handlerPattern = publicBasePath.endsWith("/**")
                ? publicBasePath
                : (publicBasePath.endsWith("/") ? publicBasePath + "**" : publicBasePath + "/**");

        registry.addResourceHandler(handlerPattern)
                .addResourceLocations(resourceLocation);
    }
}

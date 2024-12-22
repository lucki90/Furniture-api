package pl.lucki.furniture_api.infrastructure.service.translation;

import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

@Configuration
public class MessageConfig {

    private static final String UTF_8 = "UTF-8";
    private static final String MSG_CLASSPATH = "classpath:translation/messages";

    @Bean
    public MessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasename(MSG_CLASSPATH);
        messageSource.setDefaultEncoding(UTF_8);
        return messageSource;
    }
}
package patmal.workshops.student.impl.logic;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

@Configuration
@ComponentScan("patmal.workshops.student.impl.logic")
@PropertySource("classpath:application.properties")
public class SpringConfig {
}
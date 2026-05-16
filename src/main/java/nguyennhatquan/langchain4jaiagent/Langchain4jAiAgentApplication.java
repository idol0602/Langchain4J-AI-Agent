package nguyennhatquan.langchain4jaiagent;

import nguyennhatquan.langchain4jaiagent.config.DotenvPropertySourceFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;

@SpringBootApplication
@PropertySource(value = "file:.env", factory = DotenvPropertySourceFactory.class, ignoreResourceNotFound = true)
public class Langchain4jAiAgentApplication {

    public static void main(String[] args) {
        SpringApplication.run(Langchain4jAiAgentApplication.class, args);
    }

}

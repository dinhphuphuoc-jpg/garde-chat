package edu.utah.uauthorbot.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import edu.utah.uauthorbot.adapters.LocalDateAdapter;
import edu.utah.uauthorbot.adapters.ZonedDateTimeAdapter;
import org.apache.commons.jexl3.JexlBuilder;
import org.apache.commons.jexl3.JexlEngine;
import org.apache.commons.jexl3.introspection.JexlSandbox;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.regex.Pattern;

@EnableJpaRepositories
@Configuration
public class BeanConfiguration {

    @Value("${maxThreadsPoolSize}")
    private int maxThreadsPoolSize;

    @Bean (name="taskExecutorCallbacks")
    TaskExecutor taskExecutorCallbacks () {
        ThreadPoolTaskExecutor t = new ThreadPoolTaskExecutor();
        t.setCorePoolSize(1);
        t.setMaxPoolSize(this.maxThreadsPoolSize);
        t.setQueueCapacity(50);
        t.setAllowCoreThreadTimeOut(true);
        t.setKeepAliveSeconds(30);
        return t;
    }

    @Bean (name="taskExecutorSms")
    TaskExecutor taskExecutorSms () {
        ThreadPoolTaskExecutor t = new ThreadPoolTaskExecutor();
        t.setCorePoolSize(1);
        t.setMaxPoolSize(this.maxThreadsPoolSize);
        t.setQueueCapacity(50);
        t.setAllowCoreThreadTimeOut(true);
        t.setKeepAliveSeconds(30);
        return t;
    }

    @Bean (name="twilioDateFormat")
    SimpleDateFormat twilioSimpleDateFormat(){
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMddHHmm");
        return sdf;
    }

    @Bean (name="jexlEngine")
    JexlEngine jexlEngine() {
        // Sandbox: deny everything by default
        JexlSandbox sandbox = new JexlSandbox(false);
        // Optionally allow Math only (comment out if you don’t need)
        sandbox.white("java.lang.Math");

        return new JexlBuilder()
                .strict(true)     // undefined vars => error
                .silent(false)    // bubble errors
                .safe(true)       // NPE-safe operators, etc.
                .sandbox(sandbox)
                .create();
    }


    @Bean
    RestTemplate restTemplate() {
        return new RestTemplate();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public Gson getGson() {
        Gson gson = new GsonBuilder()
//                    .setPrettyPrinting()
                    .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                    .registerTypeAdapter(ZonedDateTime.class, new ZonedDateTimeAdapter())
                    .serializeNulls()
                    .create();
        return gson;
    }

    @Bean
    public Pattern getSlotPattern() {
        return Pattern.compile("\\{([^}]+)}");
    }

    //   {"build":{"artifact":"uauthorbot","name":"uauthorbot","time":"2024-02-13T21:32:43.161Z","version":"1.0-SNAPSHOT","group":"edu.utah"}}
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return mapper;
    }

}

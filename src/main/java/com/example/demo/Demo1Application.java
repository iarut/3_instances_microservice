package com.example.demo;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.discovery.DiscoveryClient;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.event.EventListener;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class Demo1Application {

    public static void main(String[] args) {
        SpringApplication.run(Demo1Application.class, args);
    }

}

@RestController
@RefreshScope
class ClientController {
    @Autowired
    private DiscoveryClient eurekaConsumer;

    @Value("${server.port}")
    private String serverPort;

    @Value("${spring.profiles.active:default}")
    private String activeProfile;

    @Value("${eureka.instance.instance-id}")
    private String instanceId;

    // Уникальные данные для каждого профиля
    private Map<String, String> profileData = Map.of(
            "united-states", "🇺🇸 US Client - New York",
            "france", "🇫🇷 French Client - Paris",
            "vietnam", "🇻🇳 Vietnam Client - Hanoi"
    );

    private Map<String, String> profileColors = Map.of(
            "united-states", "#1E90FF", // Blue
            "france", "#FF6B6B",        // Red
            "vietnam", "#32CD32"        // Green
    );

    @EventListener
    public void onApplicationEvent(WebServerInitializedEvent event) {
        System.out.println("=== Client started ===");
        System.out.println("Profile: " + activeProfile);
        System.out.println("Port: " + serverPort);
        System.out.println("Service: " + profileData.get(activeProfile));
    }

    @GetMapping("/eureka-client-service-instances")
    public String eurekaClientServiceInstances() {
        return "eureka_client_service_instances";
    }

    @GetMapping(path = "/hello", produces = "application/json")
    public List<ServiceInstance> hello() {
        return eurekaConsumer.getInstances("eureka-client-service");
    }

    @GetMapping("/info")
    public String info() {
        return String.format("""
            <div style="border: 2px solid %s; padding: 20px; margin: 10px; border-radius: 10px; background-color: #f8f9fa;">
                <h2 style="color: %s;">%s</h2>
                <p><strong>Port:</strong> %s</p>
                <p><strong>Profile:</strong> %s</p>
                <p><strong>Instance ID:</strong> %s</p>
                <p><strong>Timestamp:</strong> %s</p>
            </div>
            """,
                profileColors.getOrDefault(activeProfile, "#000000"),
                profileColors.getOrDefault(activeProfile, "#000000"),
                profileData.getOrDefault(activeProfile, "Default Client"),
                serverPort,
                activeProfile,
                instanceId,
                LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
        );
    }

    @GetMapping("/api/info")
    public Map<String, Object> apiInfo() {
        return Map.of(
                "service", profileData.getOrDefault(activeProfile, "Default Client"),
                "port", serverPort,
                "profile", activeProfile,
                "instanceId", instanceId,
                "timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                "color", profileColors.getOrDefault(activeProfile, "#000000")
        );
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of(
                "status", "UP",
                "service", profileData.getOrDefault(activeProfile, "Default Client"),
                "port", serverPort
        );
    }

    @GetMapping("/")
    public String home() {
        return String.format("""
            <html>
            <head>
                <title>%s</title>
                <style>
                    body { font-family: Arial, sans-serif; margin: 40px; }
                    .info-box { border: 2px solid %s; padding: 20px; margin: 10px; border-radius: 10px; }
                </style>
            </head>
            <body>
                <h1>%s</h1>
                <div class="info-box">
                    <h3>Service Information</h3>
                    <p><strong>Port:</strong> %s</p>
                    <p><strong>Profile:</strong> %s</p>
                    <p><strong>Instance ID:</strong> %s</p>
                </div>
                <div>
                    <h3>Endpoints:</h3>
                    <ul>
                        <li><a href="/info">HTML Info</a></li>
                        <li><a href="/api/info">JSON Info</a></li>
                        <li><a href="/health">Health Check</a></li>
                        <li><a href="/hello">Service Instances</a></li>
                    </ul>
                </div>
            </body>
            </html>
            """,
                profileData.getOrDefault(activeProfile, "Default Client"),
                profileColors.getOrDefault(activeProfile, "#000000"),
                profileData.getOrDefault(activeProfile, "Default Client"),
                serverPort,
                activeProfile,
                instanceId
        );
    }
}

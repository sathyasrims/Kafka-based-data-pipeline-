package com.example.assignment.consumer;

import com.example.assignment.model.CustomerAccountProfile;
import com.example.assignment.repository.CustomerRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomerAccountConsumerService {

    private final CustomerRepository repository = null;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${archive.file:archive/customer-account-raw-messages.txt}")
    private String archiveFilePath;

    @PostConstruct
    public void ensureArchiveFolder() throws IOException {
        Path p = Path.of(archiveFilePath).getParent();
        if (p != null && !Files.exists(p)) {
            Files.createDirectories(p);
        }
        if (!Files.exists(Path.of(archiveFilePath))) {
            Files.createFile(Path.of(archiveFilePath));
        }
    }

    @KafkaListener(topics = "${kafka.topic.name}", groupId = "customer-account-consumer-group")
    public void consume(String message) {
        log.info("Consumed message: {}", message);

        // archive raw message (append)
        try (FileWriter fw = new FileWriter(archiveFilePath, true)) {
            fw.write(message.replaceAll("\\r?\\n", "") + System.lineSeparator());
        } catch (IOException e) {
            log.error("Failed to archive message", e);
        }

        // parse JSON and validate basic required fields
        try {
            JsonNode node = objectMapper.readTree(message);
            if (!node.hasNonNull("customerId") || !node.hasNonNull("accountId")
                    || !node.hasNonNull("name") || !node.hasNonNull("dateOfBirth")) {
                log.warn("Message missing required fields, skipping: {}", message);
                return;
            }

            String customerId = node.get("customerId").asText();
            String accountId = node.get("accountId").asText();
            String name = node.get("name").asText();
            String dateOfBirth = node.get("dateOfBirth").asText();
            // optional employeeId
            String employeeId = node.has("employeeId") && !node.get("employeeId").isNull()
                    ? node.get("employeeId").asText() : null;

            // compute minor flag: true if DOB is less than 18 years from today
            LocalDate dob = LocalDate.parse(dateOfBirth, DateTimeFormatter.ISO_LOCAL_DATE);
            boolean isMinor = dob.isAfter(LocalDate.now().minusYears(18));
            String minorFlag = isMinor ? "Y" : "N";

            // compute employee flag: Y if employeeId present and not empty
            String employeeFlag = (employeeId != null && !employeeId.isBlank()) ? "Y" : "N";

            CustomerAccountProfile profile = CustomerAccountProfile.builder()
                    .customerId(customerId)
                    .accountId(accountId)
                    .name(name)
                    .minorFlag(minorFlag)
                    .employeeFlag(employeeFlag)
                    .ingestTs(OffsetDateTime.now())
                    .build();

            repository.save(profile);
            log.info("Saved customer profile: {} / {}", customerId, accountId);

        } catch (Exception e) {
            log.error("Failed to process message", e);
        }
    }
}

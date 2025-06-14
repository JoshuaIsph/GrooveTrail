package at.qe.skeleton.services;

import at.qe.skeleton.model.Cluster;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Service
public class NotificationService {

    private final RestTemplate restTemplate;

    @Autowired
    public NotificationService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    /**
     * Post to Raspberry API
     *
     * @param method
     * @param endpoint the raspberry API endpoint
     * @param body     the body of the POST request
     */
    // todo: public or private? (usage in playbakcService)
    // added try catch statement to prevent other methods from throwing errors.
    // Logging should be added as soon as available.
    public void callRaspberry(HttpMethod method, String endpoint, Object body) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Object> requestEntity = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.exchange(
                    endpoint,
                    HttpMethod.POST,
                    requestEntity,
                    String.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                // log.warn("POST to Raspberry failed: status={}, endpoint={}",
                // response.getStatusCode(), endpoint);
            } else {
                // log.info("POST to Raspberry succeeded: {}", endpoint);
            }

        } catch (ResourceAccessException e) {
            // log.warn("Raspberry not reachable at {}: {}", endpoint, e.getMessage());
        } catch (HttpClientErrorException e) {
            // log.warn("Raspberry responded with error {}: {}", e.getStatusCode(),
            // endpoint);
        } catch (Exception e) {
            // log.error("Unexpected error during POST to Raspberry {}: {}", endpoint,
            // e.getMessage(), e);
        }
    }

    /**
     * Notify Raspberries that are affected by playlist changes
     *
     * @param playlistId the playlist ID
     * @param endpoint   the endpoint of the raspberry API to post to
     * @param clusters
     */
    public void notifyPlaylistChange(Long playlistId, String endpoint, List<Cluster> clusters) {

        if (clusters == null || clusters.isEmpty()) {
            return;
        }
        clusters.stream()
                .flatMap(cluster -> cluster.getRaspberries().stream())
                .distinct()
                .forEach(raspberry -> {
                    String targetUrl = String.format("http://%s/playlist/%d%s",
                            raspberry.getAddress() + ":8000", playlistId, endpoint);
                    callRaspberry(HttpMethod.POST, targetUrl, null);
                });
    }

    public void notifyCluster(List<Cluster> clusters) {
        if (clusters == null || clusters.isEmpty()) {
            return;
        }
        clusters.stream()
                .flatMap(cluster -> cluster.getRaspberries().stream())
                .distinct()
                .forEach(raspberry -> {
                    String targetUrl = "http://" + raspberry.getAddress() + ":8000/update-cluster";
                    callRaspberry(HttpMethod.POST, targetUrl, null);
                });
    }
}
